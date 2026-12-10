package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UnbanServiceProviderUseCase {
  private final ServiceProviderRepository serviceProviderRepository;

  public void execute(Command command) {
    if (!serviceProviderRepository.existsById(command.serviceProviderId())) {
      return;
    }
    var provider = serviceProviderRepository.load(command.serviceProviderId());
    if (provider.getStatus() != ServiceProviderStatus.BANNED) {
      return;
    }
    provider.unban();
    serviceProviderRepository.update(provider);
  }

  public record Command(ServiceProviderId serviceProviderId) {}
}
