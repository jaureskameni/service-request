package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.application.outbound.ServiceRequestRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestOwnServiceException;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestDetails;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.service_request.ServiceRequestParties;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PublishServiceRequestReviewUseCaseTest {

  @Mock private ServiceRequestRepository serviceRequestRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @Mock private ReviewRepository reviewRepository;

  @Test
  void shouldRejectReviewForAnExistingRequestOwnedByItsClient() {
    UserId userId = UserId.from(UUID.randomUUID());
    ServiceProviderId providerId = ServiceProviderId.generate();
    ServiceRequestId requestId = ServiceRequestId.generate();
    ServiceRequest request =
        ServiceRequest.of(
            new ServiceRequestParties(userId, providerId, ServiceTypeId.from(UUID.randomUUID())),
            new ServiceRequestDetails(null, null, null));
    ServiceProvider provider =
        ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.BANNED, null);
    when(serviceRequestRepository.load(requestId)).thenReturn(request);
    when(serviceProviderRepository.load(providerId)).thenReturn(provider);

    var useCase =
        new PublishServiceRequestReviewUseCase(
            serviceRequestRepository, serviceProviderRepository, reviewRepository);

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new PublishServiceRequestReviewUseCase.Command(
                        requestId,
                        userId,
                        cm.klg.service_request.domain.review.ReviewRating.from(5),
                        cm.klg.service_request.domain.review.ReviewComment.NULL)))
        .isInstanceOf(ServiceProviderCannotRequestOwnServiceException.class);

    verify(reviewRepository, never()).existsByServiceRequestId(requestId);
    verify(reviewRepository, never()).insert(org.mockito.ArgumentMatchers.any());
  }
}
