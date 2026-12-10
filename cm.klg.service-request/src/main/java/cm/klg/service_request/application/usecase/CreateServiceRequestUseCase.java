package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.DomainEventPublisher;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ActiveServiceRequestAlreadyExistsException;
import cm.klg.service_request.domain.service_request.PhoneNumber;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestDescription;
import cm.klg.service_request.domain.service_request.ServiceRequestDetails;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.service_request.ServiceRequestLocation;
import cm.klg.service_request.domain.service_request.ServiceRequestParties;
import cm.klg.service_request.domain.service_request.ServiceRequestPhoneNumberRequiredException;
import cm.klg.service_request.domain.service_request.ServiceRequestTitle;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CreateServiceRequestUseCase {
  private final ServiceProviderRepository serviceProviderRepository;
  private final ServiceRequestRepository serviceRequestRepository;
  private final DomainEventPublisher domainEventPublisher;

  public ServiceRequestId execute(Command command) {
    PhoneNumber phoneNumber = command.phoneNumber();
    if (phoneNumber == null || phoneNumber.isBlank()) {
      throw new ServiceRequestPhoneNumberRequiredException();
    }
    ServiceProviderId serviceProviderId = command.serviceProviderId();
    ensureProviderIsApproved(serviceProviderId);
    if (serviceRequestRepository.existsActiveRequest(command.userId(), command.serviceTypeId())) {
      throw new ActiveServiceRequestAlreadyExistsException();
    }
    ServiceRequest serviceRequest =
        ServiceRequest.of(
            new ServiceRequestParties(command.userId(), serviceProviderId, command.serviceTypeId()),
            new ServiceRequestDetails(
                command.title(), command.description(), command.location(), phoneNumber));
    serviceRequestRepository.insert(serviceRequest);
    domainEventPublisher.publishServiceRequestCreatedEvent(
        serviceRequest.toServiceRequestCreatedEvent());
    return serviceRequest.getId();
  }

  private void ensureProviderIsApproved(ServiceProviderId serviceProviderId) {
    if (!serviceProviderRepository.existsById(serviceProviderId)) {
      throw new ServiceProviderNotFoundException();
    }
    if (!serviceProviderRepository.isApprovedById(serviceProviderId)) {
      throw new UnauthorizedProviderException();
    }
  }

  public record Command(
      UserId userId,
      ServiceProviderId serviceProviderId,
      ServiceTypeId serviceTypeId,
      ServiceRequestTitle title,
      ServiceRequestDescription description,
      ServiceRequestLocation location,
      @Nullable PhoneNumber phoneNumber) {}
}
