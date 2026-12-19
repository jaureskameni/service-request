package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountMyServiceRequestsUseCase {
  private final ServiceRequestRepository serviceRequestRepository;

  public long execute(Command command) {
    return serviceRequestRepository.countMyRequests(command.userId(), command.status());
  }

  public record Command(UserId userId, @Nullable ServiceRequestStatus status) {}
}
