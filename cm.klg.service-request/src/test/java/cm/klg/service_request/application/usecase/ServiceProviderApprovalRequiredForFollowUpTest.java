package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.config.Configurations;
import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestOwnServiceException;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_request.FollowUpAnswer;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestDetails;
import cm.klg.service_request.domain.service_request.ServiceRequestFollowUpActions;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.service_request.ServiceRequestParties;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServiceProviderApprovalRequiredForFollowUpTest {

  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private ServiceRequestRepository serviceRequestRepository;
  @Test
  void agreementAnswerUsesNoProviderIdentityWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var providerId = ServiceProviderId.generate();
    var serviceTypeId = ServiceTypeId.from(UUID.randomUUID());
    var request =
        ServiceRequest.of(
            new ServiceRequestParties(userId, providerId, serviceTypeId),
            new ServiceRequestDetails(null, null, null));
    request.accept(providerId);
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.PENDING, null);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);
    new AnswerServiceRequestAgreementUseCase(
            serviceRequestRepository, serviceProviderRepository)
        .execute(
            new AnswerServiceRequestAgreementUseCase.Command(
                requestId, userId, FollowUpAnswer.YES));

    assertThat(request.getFollowUp().getClientAgreement()).isEqualTo(FollowUpAnswer.YES);
    assertThat(request.getFollowUp().getProviderAgreement()).isEqualTo(FollowUpAnswer.NULL);
  }

  @Test
  void completionAnswerUsesNoProviderIdentityWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var providerId = ServiceProviderId.generate();
    var request = mock(ServiceRequest.class);
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.PENDING, null);
    var configurations = mock(Configurations.class);
    var delay = Duration.ofDays(1);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(request.getServiceProviderId()).thenReturn(providerId);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);
    when(configurations.getFollowUpDelay()).thenReturn(delay);

    new AnswerServiceRequestCompletionUseCase(
            serviceRequestRepository, serviceProviderRepository, configurations)
        .execute(
            new AnswerServiceRequestCompletionUseCase.Command(
                requestId, userId, FollowUpAnswer.YES));

    verify(request).answerCompletion(userId, ServiceProviderId.NULL, FollowUpAnswer.YES, delay);
  }

  @Test
  void followUpActionsUseNoProviderIdentityWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var providerId = ServiceProviderId.generate();
    var request = mock(ServiceRequest.class);
    var provider =
        ServiceProvider.reconstitute(
            providerId, UserId.from(UUID.randomUUID()), ServiceProviderStatus.PENDING, null);
    var reviews = mock(ReviewRepository.class);
    var configurations = mock(Configurations.class);
    var delay = Duration.ofDays(1);
    var actions = ServiceRequestFollowUpActions.none();
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(request.getServiceProviderId()).thenReturn(providerId);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);
    when(reviews.existsByServiceRequestId(requestId)).thenReturn(false);
    when(configurations.getFollowUpDelay()).thenReturn(delay);
    when(request.availableActionsFor(userId, ServiceProviderId.NULL, delay, false))
        .thenReturn(actions);

    new GetServiceRequestFollowUpUseCase(
            serviceRequestRepository, serviceProviderRepository, reviews, configurations)
        .execute(new GetServiceRequestFollowUpUseCase.Command(requestId, userId));

    verify(request).availableActionsFor(userId, ServiceProviderId.NULL, delay, false);
  }

  @Test
  void agreementAnswerRejectsAnExistingRequestOwnedByItsClient() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var providerId = ServiceProviderId.generate();
    var request =
        cm.klg.service_request.domain.service_request.ServiceRequest.of(
            new ServiceRequestParties(userId, providerId, ServiceTypeId.from(UUID.randomUUID())),
            new ServiceRequestDetails(null, null, null));
    var provider =
        ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.BANNED, null);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);
    assertThatThrownBy(
            () ->
                new AnswerServiceRequestAgreementUseCase(
                        serviceRequestRepository, serviceProviderRepository)
                    .execute(
                        new AnswerServiceRequestAgreementUseCase.Command(
                            requestId, userId, FollowUpAnswer.YES)))
        .isInstanceOf(ServiceProviderCannotRequestOwnServiceException.class);

    verify(serviceRequestRepository, org.mockito.Mockito.never()).update(request);
  }
}
