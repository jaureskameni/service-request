package cm.klg.service_request.adapter.messaging.inbound;

import cm.klg.service_request.application.usecase.UnbanServiceProviderUseCase;
import com.emb.application.handler.InboundEventHandler;
import com.emb.domain.inboxevent.InboxEventCommand;
import org.openapitools.model.ServiceProviderDomainEventType;
import org.openapitools.model.ServiceProviderServiceProviderUnbannedEventDTO;

public record UnbanServiceProviderInboundEventHandler(
    UnbanServiceProviderUseCase unbanServiceProviderUseCase, MessagingInboundMapper mapper)
    implements InboundEventHandler<ServiceProviderServiceProviderUnbannedEventDTO> {
  @Override
  public String handledEventType() {
    return ServiceProviderDomainEventType.SERVICE_PROVIDER_UNBANNED.getValue();
  }

  @Override
  public Class<ServiceProviderServiceProviderUnbannedEventDTO> payloadType() {
    return ServiceProviderServiceProviderUnbannedEventDTO.class;
  }

  @Override
  public void handle(InboxEventCommand<ServiceProviderServiceProviderUnbannedEventDTO> command) {
    unbanServiceProviderUseCase.execute(mapper.toUnbanServiceProviderCommand(command.data()));
  }
}
