package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProviderStatusEventUseCasesTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;

  @Test
  void banEventChangesOnlyAnApprovedProviderToBanned() {
    var providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null);
    when(serviceProviderRepository.existsById(providerId)).thenReturn(true);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    new BanServiceProviderUseCase(serviceProviderRepository)
        .execute(new BanServiceProviderUseCase.Command(providerId));

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.BANNED);
    verify(serviceProviderRepository).update(provider);
  }

  @Test
  void banEventDoesNotChangeProviderThatIsNotApproved() {
    var providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.PENDING, null);
    when(serviceProviderRepository.existsById(providerId)).thenReturn(true);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    new BanServiceProviderUseCase(serviceProviderRepository)
        .execute(new BanServiceProviderUseCase.Command(providerId));

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.PENDING);
    verify(serviceProviderRepository, never()).update(provider);
  }

  @Test
  void unbanEventChangesOnlyABannedProviderToApproved() {
    var providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.BANNED, null);
    when(serviceProviderRepository.existsById(providerId)).thenReturn(true);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    new UnbanServiceProviderUseCase(serviceProviderRepository)
        .execute(new UnbanServiceProviderUseCase.Command(providerId));

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.APPROVED);
    verify(serviceProviderRepository).update(provider);
  }

  @Test
  void unbanEventDoesNotChangeProviderThatIsNotBanned() {
    var providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null);
    when(serviceProviderRepository.existsById(providerId)).thenReturn(true);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    new UnbanServiceProviderUseCase(serviceProviderRepository)
        .execute(new UnbanServiceProviderUseCase.Command(providerId));

    assertThat(provider.getStatus()).isEqualTo(ServiceProviderStatus.APPROVED);
    verify(serviceProviderRepository, never()).update(provider);
  }
}
