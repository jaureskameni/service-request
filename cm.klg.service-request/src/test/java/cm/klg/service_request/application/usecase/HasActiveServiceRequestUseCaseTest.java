package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HasActiveServiceRequestUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;

  @InjectMocks private HasActiveServiceRequestUseCase objectUnderTest;

  @Test
  void shouldReturnTrueWhenAnActiveRequestExistsForProviderAndServiceType() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    ServiceTypeId serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var query = new HasActiveServiceRequestUseCase.Query(userId, providerId, serviceTypeId);
    when(serviceRequestRepository.hasActiveRequestForProviderAndServiceType(
            userId, providerId, serviceTypeId))
        .thenReturn(true);

    boolean result = objectUnderTest.execute(query);

    assertThat(result).isTrue();
    verify(serviceRequestRepository)
        .hasActiveRequestForProviderAndServiceType(userId, providerId, serviceTypeId);
  }

  @Test
  void shouldReturnFalseWhenNoActiveRequestExistsForProviderAndServiceType() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    ServiceTypeId serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var query = new HasActiveServiceRequestUseCase.Query(userId, providerId, serviceTypeId);
    when(serviceRequestRepository.hasActiveRequestForProviderAndServiceType(
            userId, providerId, serviceTypeId))
        .thenReturn(false);

    boolean result = objectUnderTest.execute(query);

    assertThat(result).isFalse();
    verify(serviceRequestRepository)
        .hasActiveRequestForProviderAndServiceType(userId, providerId, serviceTypeId);
  }
}
