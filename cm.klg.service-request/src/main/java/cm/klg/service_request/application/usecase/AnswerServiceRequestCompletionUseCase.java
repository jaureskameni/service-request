package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.config.Configurations;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.FollowUpAnswer;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AnswerServiceRequestCompletionUseCase {
  private final ServiceRequestRepository serviceRequestRepository;
  private final ServiceProviderRepository serviceProviderRepository;
  private final Configurations configurations;

  public void execute(Command command) {
    var serviceRequest = serviceRequestRepository.load(command.serviceRequestId());
    serviceRequest.answerCompletion(
        command.userId(),
        providerIdFor(serviceRequest, command.userId()),
        command.completionAnswer(),
        configurations.getFollowUpDelay());
    serviceRequestRepository.update(serviceRequest);
  }

  private ServiceProviderId providerIdFor(ServiceRequest serviceRequest, UserId userId) {
    ServiceProvider provider =
        serviceProviderRepository.load(serviceRequest.getServiceProviderId());
    serviceRequest.ensureProviderOwnerIsNotClient(provider.getUserId());
    return provider.isApproved() && provider.isOwnedBy(userId)
        ? provider.getId()
        : ServiceProviderId.NULL;
  }

  public record Command(
      ServiceRequestId serviceRequestId, UserId userId, FollowUpAnswer completionAnswer) {}
}
