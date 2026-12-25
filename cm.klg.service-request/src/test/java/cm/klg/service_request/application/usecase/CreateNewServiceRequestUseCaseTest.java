package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestOwnServiceException;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestServiceItOffersException;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ActiveServiceRequestAlreadyExistsException;
import cm.klg.service_request.domain.service_request.PhoneNumber;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestDescription;
import cm.klg.service_request.domain.service_request.ServiceRequestLocation;
import cm.klg.service_request.domain.service_request.ServiceRequestPhoneNumberRequiredException;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.service_request.ServiceRequestTitle;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateServiceRequestUseCaseTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private ServiceRequestRepository serviceRequestRepository;

  @Mock
  private cm.klg.service_request.application.outbound.DomainEventPublisher domainEventPublisher;

  @InjectMocks private CreateServiceRequestUseCase useCase;

  @Test
  void shouldCreateServiceRequestWithProvidedOptionalFieldsWhenProviderExists() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = new ServiceProviderId(UUID.randomUUID());
    ServiceTypeId serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var command =
        new CreateServiceRequestUseCase.Command(
            userId,
            providerId,
            serviceTypeId,
            ServiceRequestTitle.from("title"),
            ServiceRequestDescription.from("description"),
            ServiceRequestLocation.from("location"),
            PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenReturn(
            ServiceProvider.reconstitute(
                providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null));

    var result = useCase.execute(command);

    ArgumentCaptor<ServiceRequest> captor = ArgumentCaptor.forClass(ServiceRequest.class);
    verify(serviceRequestRepository).insert(captor.capture());
    assertThat(result).isEqualTo(captor.getValue().getId());
    assertThat(captor.getValue())
        .satisfies(
            serviceRequest -> {
              assertThat(serviceRequest.getClientId()).isEqualTo(userId);
              assertThat(serviceRequest.getServiceProviderId()).isEqualTo(providerId);
              assertThat(serviceRequest.getServiceTypeId()).isEqualTo(serviceTypeId);
              assertThat(serviceRequest.getTitle()).isNotNull();
              assertThat(serviceRequest.getTitle().value()).isEqualTo("title");
              assertThat(serviceRequest.getDescription()).isNotNull();
              assertThat(serviceRequest.getDescription().value()).isEqualTo("description");
              assertThat(serviceRequest.getLocation()).isNotNull();
              assertThat(serviceRequest.getLocation().value()).isEqualTo("location");
              assertThat(serviceRequest.getPhoneNumber()).isEqualTo(PhoneNumber.from("699999999"));
              assertThat(serviceRequest.getStatus()).isEqualTo(ServiceRequestStatus.PENDING);
            });

    // verify event published
    verify(domainEventPublisher).publishServiceRequestCreatedEvent(any());
  }

  @Test
  void shouldCreateServiceRequestWithAbsentOptionalFieldsWhenProviderExists() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = new ServiceProviderId(UUID.randomUUID());
    ServiceTypeId serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var command =
        new CreateServiceRequestUseCase.Command(
            userId, providerId, serviceTypeId, null, null, null, PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenReturn(
            ServiceProvider.reconstitute(
                providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null));

    useCase.execute(command);

    ArgumentCaptor<ServiceRequest> captor = ArgumentCaptor.forClass(ServiceRequest.class);
    verify(serviceRequestRepository).insert(captor.capture());
    assertThat(captor.getValue().getTitle()).isNull();
    assertThat(captor.getValue().getDescription()).isNull();
    assertThat(captor.getValue().getLocation()).isNull();
  }

  @Test
  void shouldThrowWhenServiceProviderDoesNotExist() {
    ServiceProviderId providerId = new ServiceProviderId(UUID.randomUUID());
    var command =
        new CreateServiceRequestUseCase.Command(
            UserId.from(UUID.randomUUID()),
            providerId,
            ServiceTypeId.from(UUID.randomUUID()),
            ServiceRequestTitle.from("title"),
            ServiceRequestDescription.from("description"),
            ServiceRequestLocation.from("location"),
            PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenThrow(new ServiceProviderNotFoundException());

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(ServiceProviderNotFoundException.class);
    verifyNoInteractions(serviceRequestRepository);
  }

  @Test
  void shouldRejectMissingOrBlankPhoneNumberBeforeCheckingProvider() {
    var command =
        new CreateServiceRequestUseCase.Command(
            UserId.from(UUID.randomUUID()),
            ServiceProviderId.generate(),
            ServiceTypeId.from(UUID.randomUUID()),
            null,
            null,
            null,
            PhoneNumber.from("   "));

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(ServiceRequestPhoneNumberRequiredException.class)
        .hasMessage("SERVICE_REQUEST_400_004");
    verifyNoInteractions(serviceProviderRepository, serviceRequestRepository);
  }

  @Test
  void shouldRejectCreationWhenAnActiveRequestAlreadyExistsForTheProviderAndServiceType() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    ServiceTypeId serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var command =
        new CreateServiceRequestUseCase.Command(
            userId, providerId, serviceTypeId, null, null, null, PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenReturn(
            ServiceProvider.reconstitute(
                providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.APPROVED, null));
    when(serviceRequestRepository.existsActiveRequestForProviderAndServiceType(
            userId, providerId, serviceTypeId))
        .thenReturn(true);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(ActiveServiceRequestAlreadyExistsException.class);
    verify(serviceRequestRepository, never()).insert(any());
  }

  @Test
  void shouldRejectServiceProviderRequestingTheirOwnService() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    var command =
        new CreateServiceRequestUseCase.Command(
            userId,
            providerId,
            ServiceTypeId.from(UUID.randomUUID()),
            null,
            null,
            null,
            PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenReturn(
            ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.APPROVED, null));

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(ServiceProviderCannotRequestOwnServiceException.class)
        .hasMessage("SERVICE_REQUEST_403_006");

    verify(serviceRequestRepository, never()).insert(any());
    verifyNoInteractions(domainEventPublisher);
  }

  @Test
  void shouldRejectProviderRequestingAServiceTypeTheyOfferFromAnotherProvider() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId recipientProviderId = ServiceProviderId.generate();
    ServiceProviderId requesterProviderId = ServiceProviderId.generate();
    ServiceTypeId offeredServiceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var command =
        new CreateServiceRequestUseCase.Command(
            userId,
            recipientProviderId,
            offeredServiceTypeId,
            null,
            null,
            null,
            PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(recipientProviderId))
        .thenReturn(
            ServiceProvider.reconstitute(
                recipientProviderId,
                UserId.from(UUID.randomUUID()),
                ServiceProviderStatus.APPROVED,
                null));
    when(serviceProviderRepository.loadApprovedByUserId(userId))
        .thenReturn(
            java.util.Optional.of(
                ServiceProvider.reconstitute(
                    requesterProviderId,
                    userId,
                    ServiceProviderStatus.APPROVED,
                    null,
                    Set.of(offeredServiceTypeId))));

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(ServiceProviderCannotRequestServiceItOffersException.class)
        .hasMessage("SERVICE_REQUEST_403_007");

    verify(serviceRequestRepository, never()).insert(any());
    verifyNoInteractions(domainEventPublisher);
  }

  @Test
  void shouldRejectRequestWhenProviderIsNotApproved() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    var command =
        new CreateServiceRequestUseCase.Command(
            userId,
            providerId,
            ServiceTypeId.from(UUID.randomUUID()),
            null,
            null,
            null,
            PhoneNumber.from("699999999"));
    when(serviceProviderRepository.load(providerId))
        .thenReturn(
            ServiceProvider.reconstitute(
                providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.PENDING, null));

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(UnauthorizedProviderException.class);

    verify(serviceRequestRepository, never()).insert(any());
  }
}
