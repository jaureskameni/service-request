package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HasActiveServiceRequestUseCase {
  private final ServiceRequestRepository serviceRequestRepository;

  public boolean execute(Query query) {
    return serviceRequestRepository.hasActiveRequestForProviderAndServiceType(
        query.userId(), query.serviceProviderId(), query.serviceTypeId());
  }

  public record Query(
      UserId userId, ServiceProviderId serviceProviderId, ServiceTypeId serviceTypeId) {}
}
