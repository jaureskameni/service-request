package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.user.UserId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountProviderServiceRequestsUseCaseTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private ServiceRequestRepository serviceRequestRepository;
  @InjectMocks private CountProviderServiceRequestsUseCase useCase;

  @Test
  void shouldCountAllRequestsForApprovedProviderWhenStatusIsAbsent() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.APPROVED, null);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(serviceRequestRepository.countRequestsByProvider(providerId, null)).thenReturn(4L);

    long result = useCase.execute(new CountProviderServiceRequestsUseCase.Command(userId, null));

    assertThat(result).isEqualTo(4L);
    verify(serviceRequestRepository).countRequestsByProvider(providerId, null);
  }

  @Test
  void shouldCountRequestsByStatusForApprovedProvider() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.APPROVED, null);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(serviceRequestRepository.countRequestsByProvider(
            providerId, ServiceRequestStatus.ACCEPTED))
        .thenReturn(3L);

    long result =
        useCase.execute(
            new CountProviderServiceRequestsUseCase.Command(userId, ServiceRequestStatus.ACCEPTED));

    assertThat(result).isEqualTo(3L);
    verify(serviceRequestRepository)
        .countRequestsByProvider(providerId, ServiceRequestStatus.ACCEPTED);
  }

  @Test
  void shouldRejectCountingWhenUserHasNoApprovedProvider() {
    UserId userId = UserId.from(UUID.randomUUID());
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> useCase.execute(new CountProviderServiceRequestsUseCase.Command(userId, null)))
        .isInstanceOf(UnauthorizedProviderException.class);

    verifyNoInteractions(serviceRequestRepository);
  }
}
