package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.application.outbound.UserRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_request.PhoneNumber;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.User;
import cm.klg.service_request.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetServiceRequestByIdUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private UserRepository userRepository;

  @InjectMocks private GetServiceRequestByIdUseCase objectUnderTest;

  @Test
  void shouldReturnServiceRequestWhenExists() {
    ServiceRequestId id = new ServiceRequestId(UUID.randomUUID());
    UserId userId = UserId.from(UUID.randomUUID());
    var serviceRequest = mock(ServiceRequest.class);
    GetServiceRequestByIdUseCase.Command command = mock(GetServiceRequestByIdUseCase.Command.class);

    when(command.id()).thenReturn(id);
    when(command.userId()).thenReturn(userId);
    when(serviceRequest.isClient(userId)).thenReturn(true);
    when(serviceRequestRepository.load(id)).thenReturn(serviceRequest);

    GetServiceRequestByIdUseCase.Response resultUnderTest = objectUnderTest.execute(command);

    assertThat(resultUnderTest.serviceRequest()).isEqualTo(serviceRequest);
    verify(serviceRequestRepository).load(id);
  }

  @Test
  void shouldUseTheRequestPhoneNumberForProviderWhenPresent() {
    UserId providerUserId = UserId.from(UUID.randomUUID());
    ServiceRequestId id = new ServiceRequestId(UUID.randomUUID());
    var serviceRequest = mock(ServiceRequest.class);
    var provider = mock(ServiceProvider.class);
    var requestPhone = PhoneNumber.from("699000001");
    var command = new GetServiceRequestByIdUseCase.Command(id, providerUserId);
    when(serviceRequestRepository.load(id)).thenReturn(serviceRequest);
    when(serviceRequest.isClient(providerUserId)).thenReturn(false);
    when(serviceProviderRepository.loadApprovedByUserId(providerUserId))
        .thenReturn(java.util.Optional.of(provider));
    when(serviceRequest.canProviderAccessPhoneNumber(provider.getId())).thenReturn(true);
    when(serviceRequest.getPhoneNumber()).thenReturn(requestPhone);

    var result = objectUnderTest.execute(command);

    assertThat(result.phoneNumber()).isEqualTo(requestPhone);
    verify(userRepository, org.mockito.Mockito.never()).load(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void shouldUseClientPhoneNumberForProviderWhenRequestPhoneIsAbsent() {
    UserId providerUserId = UserId.from(UUID.randomUUID());
    UserId clientId = UserId.from(UUID.randomUUID());
    ServiceRequestId id = new ServiceRequestId(UUID.randomUUID());
    var serviceRequest = mock(ServiceRequest.class);
    var provider = mock(ServiceProvider.class);
    var client = mock(User.class);
    var command = new GetServiceRequestByIdUseCase.Command(id, providerUserId);
    when(serviceRequestRepository.load(id)).thenReturn(serviceRequest);
    when(serviceRequest.isClient(providerUserId)).thenReturn(false);
    when(serviceProviderRepository.loadApprovedByUserId(providerUserId))
        .thenReturn(java.util.Optional.of(provider));
    when(serviceRequest.canProviderAccessPhoneNumber(provider.getId())).thenReturn(true);
    when(serviceRequest.getPhoneNumber()).thenReturn(null);
    when(serviceRequest.getClientId()).thenReturn(clientId);
    when(userRepository.load(clientId)).thenReturn(client);
    when(client.getPhoneNumber())
        .thenReturn(cm.klg.service_request.domain.user.PhoneNumber.from("+237", "699000002"));

    var result = objectUnderTest.execute(command);

    assertThat(result.phoneNumber().value()).isEqualTo("+237699000002");
  }

  @Test
  void shouldNotReturnPhoneNumberToClient() {
    UserId clientId = UserId.from(UUID.randomUUID());
    ServiceRequestId id = new ServiceRequestId(UUID.randomUUID());
    var serviceRequest = mock(ServiceRequest.class);
    var command = new GetServiceRequestByIdUseCase.Command(id, clientId);
    when(serviceRequestRepository.load(id)).thenReturn(serviceRequest);
    when(serviceRequest.isClient(clientId)).thenReturn(true);

    var result = objectUnderTest.execute(command);

    assertThat(result.phoneNumber()).isNull();
  }

  @Test
  void shouldNotReturnPhoneNumberToProviderBeforeRequestIsAccepted() {
    UserId providerUserId = UserId.from(UUID.randomUUID());
    ServiceRequestId id = new ServiceRequestId(UUID.randomUUID());
    var serviceRequest = mock(ServiceRequest.class);
    var provider = mock(ServiceProvider.class);
    var command = new GetServiceRequestByIdUseCase.Command(id, providerUserId);
    when(serviceRequestRepository.load(id)).thenReturn(serviceRequest);
    when(serviceRequest.isClient(providerUserId)).thenReturn(false);
    when(serviceProviderRepository.loadApprovedByUserId(providerUserId))
        .thenReturn(java.util.Optional.of(provider));
    when(serviceRequest.canProviderAccessPhoneNumber(provider.getId())).thenReturn(false);

    var result = objectUnderTest.execute(command);

    assertThat(result.phoneNumber()).isNull();
    verify(userRepository, org.mockito.Mockito.never()).load(org.mockito.ArgumentMatchers.any());
  }
}
