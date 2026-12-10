package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.DomainEventPublisher;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.event.ServiceRequestRejectedEvent;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.service_request.ServiceRequestReason;
import cm.klg.service_request.domain.user.UserId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RejectServiceRequestUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private DomainEventPublisher domainEventPublisher;

  @InjectMocks private RejectServiceRequestUseCase objectUnderTest;

  @Test
  void shouldRejectServiceRequestWhenExistsAndProviderMatches() {
    // Given
    var userId = UserId.from(UUID.randomUUID());
    var providerId = ServiceProviderId.generate();
    var provider = mock(ServiceProvider.class);
    var serviceRequest = mock(ServiceRequest.class);
    var event = mock(ServiceRequestRejectedEvent.class);
    ServiceRequestId requestId = ServiceRequestId.generate();
    ServiceRequestReason reason = ServiceRequestReason.from("Not available");

    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(serviceRequestRepository.load(requestId)).thenReturn(serviceRequest);
    when(provider.getId()).thenReturn(providerId);
    when(serviceRequest.reject(providerId, reason)).thenReturn(event);

    // When
    objectUnderTest.execute(new RejectServiceRequestUseCase.Command(userId, requestId, reason));

    // Then
    verify(serviceRequest).reject(providerId, reason);
    verify(serviceRequestRepository).update(serviceRequest);
    verify(domainEventPublisher).publishServiceRequestRejectedEvent(event);
  }

  @Test
  void shouldRejectRequestWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var reason = ServiceRequestReason.from("Not available");
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                objectUnderTest.execute(
                    new RejectServiceRequestUseCase.Command(userId, requestId, reason)))
        .isInstanceOf(UnauthorizedProviderException.class);

    verify(serviceRequestRepository, never()).load(requestId);
    verify(domainEventPublisher, never()).publishServiceRequestRejectedEvent(any());
  }
}
