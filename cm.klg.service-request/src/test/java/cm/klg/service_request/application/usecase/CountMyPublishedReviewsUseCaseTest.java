package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProvider;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_request.domain.service_provider.ServiceProviderStatus;
import cm.klg.service_request.domain.user.UserId;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountMyPublishedReviewsUseCaseTest {

  @Mock private ReviewRepository reviewRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @InjectMocks private CountMyPublishedReviewsUseCase useCase;

  @Test
  void shouldCountAllPublishedReviewsWhenRatingIsAbsent() {
    var userId = UserId.from(UUID.randomUUID());
    var providerId = ServiceProviderId.generate();
    var provider = provider(providerId, userId);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(reviewRepository.countPublishedByProvider(providerId, null)).thenReturn(8L);

    long count = useCase.execute(userId, null);

    assertThat(count).isEqualTo(8L);
    verify(reviewRepository).countPublishedByProvider(providerId, null);
  }

  @Test
  void shouldCountPublishedReviewsForRequestedRating() {
    var userId = UserId.from(UUID.randomUUID());
    var providerId = ServiceProviderId.generate();
    var provider = provider(providerId, userId);
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.of(provider));
    when(reviewRepository.countPublishedByProvider(providerId, 4)).thenReturn(3L);

    long count = useCase.execute(userId, 4);

    assertThat(count).isEqualTo(3L);
    verify(reviewRepository).countPublishedByProvider(providerId, 4);
  }

  @Test
  void shouldRejectWhenUserHasNoApprovedProvider() {
    var userId = UserId.from(UUID.randomUUID());
    when(serviceProviderRepository.loadApprovedByUserId(userId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> useCase.execute(userId, null))
        .isInstanceOf(ServiceProviderNotFoundException.class);

    verifyNoInteractions(reviewRepository);
  }

  private ServiceProvider provider(ServiceProviderId providerId, UserId userId) {
    return ServiceProvider.reconstitute(providerId, userId, ServiceProviderStatus.APPROVED, null);
  }
}
