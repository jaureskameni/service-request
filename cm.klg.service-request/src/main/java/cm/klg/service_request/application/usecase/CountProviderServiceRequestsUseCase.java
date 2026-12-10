package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountProviderServiceRequestsUseCase {
  private final ServiceProviderRepository serviceProviderRepository;
  private final ServiceRequestRepository serviceRequestRepository;

  public long execute(Command command) {
    var provider =
        serviceProviderRepository
            .loadApprovedByUserId(command.userId())
            .orElseThrow(UnauthorizedProviderException::new);
    return serviceRequestRepository.countRequestsByProvider(provider.getId(), command.status());
  }

  public record Command(UserId userId, @Nullable ServiceRequestStatus status) {}
}
