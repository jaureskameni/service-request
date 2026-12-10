package cm.klg.service_request.application.usecase;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.config.Configurations;
import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.FollowUpAnswer;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestFollowUpActions;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.user.UserId;
import java.time.Duration;
import java.util.Optional;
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
    var request = mock(ServiceRequest.class);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());

    new AnswerServiceRequestAgreementUseCase(serviceRequestRepository, serviceProviderRepository)
        .execute(
            new AnswerServiceRequestAgreementUseCase.Command(
                requestId, userId, FollowUpAnswer.YES));

    verify(request).answerAgreement(userId, ServiceProviderId.NULL, FollowUpAnswer.YES);
  }

  @Test
  void completionAnswerUsesNoProviderIdentityWhenProviderIsNotApproved() {
    var userId = UserId.from(UUID.randomUUID());
    var requestId = ServiceRequestId.generate();
    var request = mock(ServiceRequest.class);
    var configurations = mock(Configurations.class);
    var delay = Duration.ofDays(1);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());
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
    var request = mock(ServiceRequest.class);
    var reviews = mock(ReviewRepository.class);
    var configurations = mock(Configurations.class);
    var delay = Duration.ofDays(1);
    var actions = ServiceRequestFollowUpActions.none();
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());
    when(reviews.existsByServiceRequestId(requestId)).thenReturn(false);
    when(configurations.getFollowUpDelay()).thenReturn(delay);
    when(request.availableActionsFor(userId, ServiceProviderId.NULL, delay, false))
        .thenReturn(actions);

    new GetServiceRequestFollowUpUseCase(
            serviceRequestRepository, serviceProviderRepository, reviews, configurations)
        .execute(new GetServiceRequestFollowUpUseCase.Command(requestId, userId));

    verify(request).availableActionsFor(userId, ServiceProviderId.NULL, delay, false);
  }
}
