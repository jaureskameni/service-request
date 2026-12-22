package cm.klg.service_request.adapter.rest.inbound;

import cm.klg.common.base.exception.BadRequestException;
import cm.klg.common.base.exception.ConflictException;
import cm.klg.common.base.exception.ForbiddenException;
import cm.klg.common.base.exception.HttpErrorException;
import cm.klg.common.base.exception.InternalException;
import cm.klg.common.base.exception.ResourceNotFoundException;
import cm.klg.common.base.transaction.DomainToHttpExceptionTranslator;
import cm.klg.service_request.domain.common.InvalidPaginationDataException;
import cm.klg.service_request.domain.review.InvalidReviewException;
import cm.klg.service_request.domain.review.InvalidReviewModerationException;
import cm.klg.service_request.domain.review.ReviewAlreadyExistsException;
import cm.klg.service_request.domain.review.ReviewNotEligibleException;
import cm.klg.service_request.domain.review.ReviewNotFoundException;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestOwnServiceException;
import cm.klg.service_request.domain.service_provider.ServiceProviderCannotRequestServiceItOffersException;
import cm.klg.service_request.domain.service_provider.ServiceProviderNotFoundException;
import cm.klg.service_request.domain.service_provider.UnauthorizedProviderException;
import cm.klg.service_request.domain.service_request.ActiveServiceRequestAlreadyExistsException;
import cm.klg.service_request.domain.service_request.CompletionNotYetAvailableException;
import cm.klg.service_request.domain.service_request.InvalidFollowUpTransitionException;
import cm.klg.service_request.domain.service_request.InvalidServiceRequestStatusException;
import cm.klg.service_request.domain.service_request.ProviderIsNotInvolvedException;
import cm.klg.service_request.domain.service_request.RequestDoesNotBelongToProviderException;
import cm.klg.service_request.domain.service_request.RequestDoesNotBelongToUserException;
import cm.klg.service_request.domain.service_request.ServiceRequestFollowUpNotFoundException;
import cm.klg.service_request.domain.service_request.ServiceRequestNotFoundException;
import cm.klg.service_request.domain.service_request.ServiceRequestPhoneNumberRequiredException;
import cm.klg.service_request.domain.service_request.UserIsNotInvolvedException;
import cm.klg.service_request.domain.user.UserNotFoundException;
import java.util.Optional;

public record DefaultDomainToHttpExceptionTranslator() implements DomainToHttpExceptionTranslator {
  @Override
  public HttpErrorException translate(RuntimeException ex) {
    var message = Optional.ofNullable(ex.getMessage()).orElse("missing error code");
    return switch (ex) {
      case InvalidPaginationDataException _,
          InvalidReviewException _,
          InvalidReviewModerationException _,
          ServiceRequestPhoneNumberRequiredException _ ->
          new BadRequestException(message);
      case RequestDoesNotBelongToProviderException _,
          RequestDoesNotBelongToUserException _,
          ProviderIsNotInvolvedException _,
          UserIsNotInvolvedException _,
          UnauthorizedProviderException _,
          ServiceProviderCannotRequestOwnServiceException _,
          ServiceProviderCannotRequestServiceItOffersException _ ->
          new ForbiddenException(message);
      case UserNotFoundException _,
          ServiceProviderNotFoundException _,
          ServiceRequestFollowUpNotFoundException _,
          ReviewNotFoundException _,
          ServiceRequestNotFoundException _ ->
          new ResourceNotFoundException(message);
      case InvalidServiceRequestStatusException _,
          InvalidFollowUpTransitionException _,
          CompletionNotYetAvailableException _,
          ReviewAlreadyExistsException _,
          ReviewNotEligibleException _,
          ActiveServiceRequestAlreadyExistsException _ ->
          new ConflictException(message);
      case IllegalArgumentException _ -> new BadRequestException(message);
      default -> new InternalException(message, ex);
    };
  }
}
