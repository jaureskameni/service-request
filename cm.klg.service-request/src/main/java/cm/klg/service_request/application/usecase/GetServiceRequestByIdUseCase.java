package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.application.outbound.UserRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_request.PhoneNumber;
import cm.klg.service_request.domain.service_request.ProviderIsNotInvolvedException;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class GetServiceRequestByIdUseCase {
  private final ServiceRequestRepository serviceRequestRepository;
  private final ServiceProviderRepository serviceProviderRepository;
  private final UserRepository userRepository;

  public Response execute(Command command) {
    ServiceRequest serviceRequest = serviceRequestRepository.load(command.id());
    return new Response(serviceRequest, phoneNumberFor(serviceRequest, command.userId()));
  }

  private @Nullable PhoneNumber phoneNumberFor(ServiceRequest serviceRequest, UserId userId) {
    if (serviceRequest.isClient(userId)) {
      if (!serviceRequest.canClientAccessPhoneNumber(userId)) {
        return null;
      }
      ServiceProvider serviceProvider =
          serviceProviderRepository.load(serviceRequest.getServiceProviderId());
      return phoneNumberFromUserProfile(serviceProvider.getUserId());
    }
    ServiceProvider serviceProvider =
        serviceProviderRepository
            .loadApprovedByUserId(userId)
            .orElseThrow(ProviderIsNotInvolvedException::new);
    if (!serviceRequest.canProviderAccessPhoneNumber(serviceProvider.getId())) {
      return null;
    }
    return serviceRequest.getPhoneNumber();
  }

  private @Nullable PhoneNumber phoneNumberFromUserProfile(UserId userId) {
    return PhoneNumber.from(userRepository.load(userId).getPhoneNumber().value());
  }

  public record Command(ServiceRequestId id, UserId userId) {}

  public record Response(ServiceRequest serviceRequest, @Nullable PhoneNumber phoneNumber) {}
}
