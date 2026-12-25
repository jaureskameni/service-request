package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_request.FollowUpAnswer;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AnswerServiceRequestAgreementUseCase {
  private final ServiceRequestRepository serviceRequestRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public void execute(Command command) {
    ServiceRequest serviceRequest = serviceRequestRepository.load(command.serviceRequestId());
    var serviceProvider =
        serviceProviderRepository.load(serviceRequest.getServiceProviderId());
    serviceRequest.answerAgreement(command.userId(), serviceProvider, command.answer());
    serviceRequestRepository.update(serviceRequest);
  }

  public record Command(ServiceRequestId serviceRequestId, UserId userId, FollowUpAnswer answer) {}
}
