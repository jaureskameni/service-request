package cm.klg.service_request.application.usecase;

import cm.klg.service_request.application.outbound.ReviewRepository;
import cm.klg.service_request.application.outbound.ServiceProviderRepository;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_request.domain.user.UserId;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

@RequiredArgsConstructor
public class CountMyPublishedReviewsUseCase {
  private final ReviewRepository reviewRepository;
  private final ServiceProviderRepository serviceProviderRepository;

  public long execute(UserId userId, @Nullable Integer rating) {
    var provider =
        serviceProviderRepository
            .loadApprovedByUserId(userId)
            .orElseThrow(ServiceProviderNotFoundException::new);
    return reviewRepository.countPublishedByProvider(provider.getId(), rating);
  }
}
