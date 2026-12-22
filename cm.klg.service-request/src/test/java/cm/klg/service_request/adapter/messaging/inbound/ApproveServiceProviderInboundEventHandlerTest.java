package cm.klg.service_request.adapter.messaging.inbound;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.common.base.domain.CreatedAt;
import cm.klg.service_request.application.usecase.ApproveServiceProviderUseCase;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.user.UserId;
import com.emb.domain.inboxevent.InboxEventCommand;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.ServiceProviderDomainEventType;
import org.openapitools.model.ServiceProviderServiceProviderApprovedEventDTO;

@ExtendWith(MockitoExtension.class)
class ApproveServiceProviderInboundEventHandlerTest {

  @Mock private ApproveServiceProviderUseCase approveServiceProviderUseCase;
  @Mock private MessagingInboundMapper messagingInboundMapper;

  @InjectMocks private ApproveServiceProviderInboundEventHandler handler;

  @Test
  void shouldReturnCorrectEventType() {
    assertThat(handler.handledEventType())
        .isEqualTo(ServiceProviderDomainEventType.SERVICE_PROVIDER_APPROVED.getValue());
  }

  @Test
  void shouldReturnCorrectDataType() {
    assertThat(handler.payloadType())
        .isEqualTo(ServiceProviderServiceProviderApprovedEventDTO.class);
  }

  @Test
  void shouldHandleServiceProviderApprovedEvent() {
    ServiceProviderServiceProviderApprovedEventDTO event =
        new ServiceProviderServiceProviderApprovedEventDTO();
    InboxEventCommand<ServiceProviderServiceProviderApprovedEventDTO> inboxEventCommand =
        mock(InboxEventCommand.class);
    ApproveServiceProviderUseCase.ApproveServiceProviderCommand command =
        new ApproveServiceProviderUseCase.ApproveServiceProviderCommand(
            UserId.from(UUID.randomUUID()),
            new ServiceProviderId(UUID.randomUUID()),
            CreatedAt.from(LocalDateTime.now()),
            java.util.Set.of());

    when(messagingInboundMapper.toApproveServiceProviderCommand(event)).thenReturn(command);
    when(inboxEventCommand.data()).thenReturn(event);

    handler.handle(inboxEventCommand);

    verify(approveServiceProviderUseCase).execute(command);
  }
}
