package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AddServiceProviderServiceTypeUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public void execute(Command command) {
    var provider = serviceProviderRepository.load(command.serviceProviderId());
    provider.setServiceTypeActive(command.serviceTypeId(), command.active());
    serviceProviderRepository.update(provider);
  }

  public record Command(
      ServiceProviderId serviceProviderId, ServiceTypeId serviceTypeId, boolean active) {}
}
