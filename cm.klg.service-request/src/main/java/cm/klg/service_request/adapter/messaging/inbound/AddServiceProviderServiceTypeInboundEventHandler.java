package cm.klg.service_request.adapter.messaging.inbound;

import cm.klg.service_request.application.usecase.AddServiceProviderServiceTypeUseCase;
import com.emb.application.handler.InboundEventHandler;
import com.emb.domain.inboxevent.InboxEventCommand;
import org.openapitools.model.ServiceProviderDomainEventType;
import org.openapitools.model.ServiceProviderServiceProviderServiceAddedEventDTO;

public record AddServiceProviderServiceTypeInboundEventHandler(
    AddServiceProviderServiceTypeUseCase useCase, MessagingInboundMapper mapper)
    implements InboundEventHandler<ServiceProviderServiceProviderServiceAddedEventDTO> {
  @Override
  public String handledEventType() {
    return ServiceProviderDomainEventType.SERVICE_PROVIDER_SERVICE_ADDED.getValue();
  }

  @Override
  public Class<ServiceProviderServiceProviderServiceAddedEventDTO> payloadType() {
    return ServiceProviderServiceProviderServiceAddedEventDTO.class;
  }

  @Override
  public void handle(
      InboxEventCommand<ServiceProviderServiceProviderServiceAddedEventDTO> command) {
    useCase.execute(mapper.toAddServiceProviderServiceTypeCommand(command.data()));
  }
}
