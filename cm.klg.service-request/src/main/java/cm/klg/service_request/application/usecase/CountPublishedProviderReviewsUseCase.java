package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountPublishedProviderReviewsUseCase {
  private final ReviewRepository reviewRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public long execute(ServiceProviderId providerId, @Nullable Integer rating) {
    if (!serviceProviderRepository.isApprovedById(providerId)) {
      throw new ServiceProviderNotFoundException();
    }
    return reviewRepository.countPublishedByProvider(providerId, rating);
  }
}
