package cm.klg.service_request.application.usecase;

import cm.klg.common.base.domain.CreatedAt;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.UserRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.Set;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ApproveServiceProviderUseCase {
  private final UserRepository userRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public void execute(ApproveServiceProviderCommand command) {
    if (!serviceProviderRepository.existsById(command.serviceProviderId())) {
      serviceProviderRepository.insertIfAbsent(
          ServiceProvider.reconstitute(
              command.serviceProviderId(),
              command.userId(),
              ServiceProviderStatus.APPROVED,
              command.approvedAt(),
              command.activeServiceTypeIds()));
      return;
    }

    ServiceProvider serviceProvider = serviceProviderRepository.load(command.serviceProviderId());
    serviceProvider.approve(command.approvedAt());
    serviceProvider.replaceActiveServiceTypes(command.activeServiceTypeIds());
    serviceProviderRepository.update(serviceProvider);
  }

  public record ApproveServiceProviderCommand(
      UserId userId,
      ServiceProviderId serviceProviderId,
      CreatedAt approvedAt,
      Set<ServiceTypeId> activeServiceTypeIds) {}
}
