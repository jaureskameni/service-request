package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.common.base.domain.CreatedAt;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.user.UserId;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApproveServiceProviderUseCaseTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;

  @InjectMocks private ApproveServiceProviderUseCase useCase;

  @Test
  void shouldApproveExistingServiceProvider() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId serviceProviderId = new ServiceProviderId(UUID.randomUUID());
    CreatedAt approvedAt = CreatedAt.from(LocalDateTime.now());
    var command =
        new ApproveServiceProviderUseCase.ApproveServiceProviderCommand(
            userId, serviceProviderId, approvedAt, Set.of());

    ServiceProvider serviceProvider =
        ServiceProvider.reconstitute(
            serviceProviderId, userId, ServiceProviderStatus.PENDING, null);
    when(serviceProviderRepository.existsById(serviceProviderId)).thenReturn(true);
    when(serviceProviderRepository.load(serviceProviderId)).thenReturn(serviceProvider);

    useCase.execute(command);

    ArgumentCaptor<ServiceProvider> captor = ArgumentCaptor.forClass(ServiceProvider.class);
    verify(serviceProviderRepository).update(captor.capture());
    assertThat(captor.getValue())
        .satisfies(
            sp -> {
              assertThat(sp.getId()).isEqualTo(serviceProviderId);
              assertThat(sp.getUserId()).isEqualTo(userId);
              assertThat(sp.getStatus()).isEqualTo(ServiceProviderStatus.APPROVED);
              assertThat(sp.getApprovedAt()).isEqualTo(approvedAt);
            });
  }

  @Test
  void shouldCreateApprovedServiceProviderWhenItDoesNotExist() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId serviceProviderId = new ServiceProviderId(UUID.randomUUID());
    CreatedAt approvedAt = CreatedAt.from(LocalDateTime.now());
    var command =
        new ApproveServiceProviderUseCase.ApproveServiceProviderCommand(
            userId, serviceProviderId, approvedAt, Set.of());

    when(serviceProviderRepository.existsById(serviceProviderId)).thenReturn(false);

    useCase.execute(command);

    ArgumentCaptor<ServiceProvider> captor = ArgumentCaptor.forClass(ServiceProvider.class);
    verify(serviceProviderRepository).insertIfAbsent(captor.capture());
    assertThat(captor.getValue())
        .satisfies(
            serviceProvider -> {
              assertThat(serviceProvider.getId()).isEqualTo(serviceProviderId);
              assertThat(serviceProvider.getUserId()).isEqualTo(userId);
              assertThat(serviceProvider.getStatus()).isEqualTo(ServiceProviderStatus.APPROVED);
              assertThat(serviceProvider.getApprovedAt()).isEqualTo(approvedAt);
            });
  }
}
