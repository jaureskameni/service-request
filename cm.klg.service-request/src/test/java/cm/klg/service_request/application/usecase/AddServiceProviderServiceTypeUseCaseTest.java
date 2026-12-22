package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddServiceProviderServiceTypeUseCaseTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;
  @InjectMocks private AddServiceProviderServiceTypeUseCase useCase;

  @Test
  void shouldAddActiveServiceTypeAndPersistProvider() {
    var providerId = ServiceProviderId.generate();
    var serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var provider = approvedProvider(providerId, Set.of());
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    useCase.execute(
        new AddServiceProviderServiceTypeUseCase.Command(providerId, serviceTypeId, true));

    assertThat(provider.offersServiceType(serviceTypeId)).isTrue();
    verify(serviceProviderRepository).update(provider);
  }

  @Test
  void shouldRemoveInactiveServiceTypeAndPersistProvider() {
    var providerId = ServiceProviderId.generate();
    var serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var provider = approvedProvider(providerId, Set.of(serviceTypeId));
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    useCase.execute(
        new AddServiceProviderServiceTypeUseCase.Command(providerId, serviceTypeId, false));

    assertThat(provider.offersServiceType(serviceTypeId)).isFalse();
    verify(serviceProviderRepository).update(provider);
  }

  private ServiceProvider approvedProvider(ServiceProviderId id, Set<ServiceTypeId> serviceTypes) {
    return ServiceProvider.reconstitute(
        id, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null, serviceTypes);
  }
}
