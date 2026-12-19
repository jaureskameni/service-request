package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountMyServiceRequestsUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;
  @InjectMocks private CountMyServiceRequestsUseCase useCase;

  @Test
  void shouldCountAllRequestsWhenStatusIsAbsent() {
    UserId userId = UserId.from(UUID.randomUUID());
    when(serviceRequestRepository.countMyRequests(userId, null)).thenReturn(7L);

    long result = useCase.execute(new CountMyServiceRequestsUseCase.Command(userId, null));

    assertThat(result).isEqualTo(7L);
    verify(serviceRequestRepository).countMyRequests(userId, null);
  }

  @Test
  void shouldCountRequestsByStatusWhenStatusIsProvided() {
    UserId userId = UserId.from(UUID.randomUUID());
    when(serviceRequestRepository.countMyRequests(userId, ServiceRequestStatus.ACCEPTED))
        .thenReturn(2L);

    long result =
        useCase.execute(
            new CountMyServiceRequestsUseCase.Command(userId, ServiceRequestStatus.ACCEPTED));

    assertThat(result).isEqualTo(2L);
    verify(serviceRequestRepository).countMyRequests(userId, ServiceRequestStatus.ACCEPTED);
  }
}
