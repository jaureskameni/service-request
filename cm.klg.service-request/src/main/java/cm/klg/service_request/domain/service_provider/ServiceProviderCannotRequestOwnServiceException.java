package cm.klg.service_request.domain.service_provider;

import static cm.klg.service_request.domain.exception.ServiceRequestErrorCode.SERVICE_REQUEST_403_006;

import cm.klg.common.base.exception.DomainException;

public class ServiceProviderCannotRequestOwnServiceException extends DomainException {
  public ServiceProviderCannotRequestOwnServiceException() {
    super(SERVICE_REQUEST_403_006);
  }
}
