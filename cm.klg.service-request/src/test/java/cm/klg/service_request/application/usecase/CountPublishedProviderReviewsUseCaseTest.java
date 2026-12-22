package cm.klg.service_request.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountPublishedProviderReviewsUseCaseTest {

  @Mock private ReviewRepository reviewRepository;
  @Mock private ServiceProviderRepository serviceProviderRepository;
  @InjectMocks private CountPublishedProviderReviewsUseCase useCase;

  @Test
  void shouldCountPublishedReviewsForApprovedProviderAndRating() {
    var providerId = ServiceProviderId.generate();
    when(serviceProviderRepository.isApprovedById(providerId)).thenReturn(true);
    when(reviewRepository.countPublishedByProvider(providerId, 5)).thenReturn(2L);

    long count = useCase.execute(providerId, 5);

    assertThat(count).isEqualTo(2L);
    verify(reviewRepository).countPublishedByProvider(providerId, 5);
  }

  @Test
  void shouldCountAllPublishedReviewsWhenRatingIsAbsent() {
    var providerId = ServiceProviderId.generate();
    when(serviceProviderRepository.isApprovedById(providerId)).thenReturn(true);
    when(reviewRepository.countPublishedByProvider(providerId, null)).thenReturn(6L);

    long count = useCase.execute(providerId, null);

    assertThat(count).isEqualTo(6L);
    verify(reviewRepository).countPublishedByProvider(providerId, null);
  }

  @Test
  void shouldRejectUnknownOrUnapprovedProvider() {
    var providerId = ServiceProviderId.generate();
    when(serviceProviderRepository.isApprovedById(providerId)).thenReturn(false);

    assertThatThrownBy(() -> useCase.execute(providerId, null))
        .isInstanceOf(ServiceProviderNotFoundException.class);

    verify(reviewRepository, never()).countPublishedByProvider(providerId, null);
  }
}
