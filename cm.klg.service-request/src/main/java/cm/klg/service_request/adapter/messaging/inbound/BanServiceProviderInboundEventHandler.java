package cm.klg.service_request.adapter.messaging.inbound;

import cm.klg.service_request.application.usecase.BanServiceProviderUseCase;
import com.emb.application.handler.InboundEventHandler;
import com.emb.domain.inboxevent.InboxEventCommand;
import org.openapitools.model.ServiceProviderDomainEventType;
import org.openapitools.model.ServiceProviderServiceProviderBannedEventDTO;

public record BanServiceProviderInboundEventHandler(
    BanServiceProviderUseCase banServiceProviderUseCase, MessagingInboundMapper mapper)
    implements InboundEventHandler<ServiceProviderServiceProviderBannedEventDTO> {
  @Override
  public String handledEventType() {
    return ServiceProviderDomainEventType.SERVICE_PROVIDER_BANNED.getValue();
  }

  @Override
  public Class<ServiceProviderServiceProviderBannedEventDTO> payloadType() {
    return ServiceProviderServiceProviderBannedEventDTO.class;
  }

  @Override
  public void handle(InboxEventCommand<ServiceProviderServiceProviderBannedEventDTO> command) {
    banServiceProviderUseCase.execute(mapper.toBanServiceProviderCommand(command.data()));
  }
}
