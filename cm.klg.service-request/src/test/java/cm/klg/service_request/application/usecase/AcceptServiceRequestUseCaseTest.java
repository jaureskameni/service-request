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
import cm.klg.service_request.domain.event.ServiceRequestAcceptedEvent;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestOwnServiceException;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.UserId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AcceptServiceRequestUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private DomainEventPublisher domainEventPublisher;

  @InjectMocks private AcceptServiceRequestUseCase objectUnderTest;

  @Test
  void shouldAcceptServiceRequestWhenExistsAndProviderMatches() {
    // Given
    var userId = UserId.from(UUID.randomUUID());
    var providerId = ServiceProviderId.generate();
    var provider = mock(ServiceProvider.class);
    var serviceRequest = mock(ServiceRequest.class);
    var event = mock(ServiceRequestAcceptedEvent.class);
    ServiceRequestId requestId = ServiceRequestId.generate();

    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(serviceRequestRepository.load(requestId)).thenReturn(serviceRequest);
    when(provider.getId()).thenReturn(providerId);
    when(serviceRequest.accept(providerId)).thenReturn(event);

    // When
    objectUnderTest.execute(new AcceptServiceRequestUseCase.Command(userId, requestId));

    // Then
    verify(serviceRequest).accept(providerId);
    verify(serviceRequestRepository).update(serviceRequest);
    verify(domainEventPublisher).publishServiceRequestAcceptedEvent(event);
  }

  @Test
  void shouldRejectRequestWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                objectUnderTest.execute(new AcceptServiceRequestUseCase.Command(userId, requestId)))
        .isInstanceOf(UnauthorizedProviderException.class);

    verify(serviceRequestRepository, never()).load(requestId);
    verify(domainEventPublisher, never()).publishServiceRequestAcceptedEvent(any());
  }

  @Test
  void shouldRejectAcceptingAnExistingSelfRequest() {
    var userId = UserId.from(UUID.randomUUID());
    var providerId = ServiceProviderId.generate();
    var provider =
        ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.APPROVED, null);
    var requestId = ServiceRequestId.generate();
    var serviceRequest =
        cm.klg.service_request.domain.service_request.ServiceRequest.of(
            new cm.klg.service_request.domain.service_request.ServiceRequestParties(
                userId,
                providerId,
                cm.klg.service_request.domain.service_request.ServiceTypeId.from(
                    UUID.randomUUID())),
            new cm.klg.service_request.domain.service_request.ServiceRequestDetails(
                null, null, null));
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(serviceRequestRepository.load(requestId)).thenReturn(serviceRequest);

    assertThatThrownBy(
            () ->
                objectUnderTest.execute(new AcceptServiceRequestUseCase.Command(userId, requestId)))
        .isInstanceOf(ServiceProviderCannotRequestOwnServiceException.class);

    verify(serviceRequestRepository, never()).update(serviceRequest);
    verify(domainEventPublisher, never()).publishServiceRequestAcceptedEvent(any());
  }
}
