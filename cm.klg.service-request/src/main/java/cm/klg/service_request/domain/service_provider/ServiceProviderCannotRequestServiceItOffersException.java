package cm.klg.service_request.domain.service_provider;

import static cm.klg.service_request.domain.exception.ServiceRequestErrorCode.SERVICE_REQUEST_403_007;

import cm.klg.common.base.exception.DomainException;

public class ServiceProviderCannotRequestServiceItOffersException extends DomainException {
  public ServiceProviderCannotRequestServiceItOffersException() {
    super(SERVICE_REQUEST_403_007);
  }
}
