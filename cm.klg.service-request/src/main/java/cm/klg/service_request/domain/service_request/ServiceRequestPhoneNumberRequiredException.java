package cm.klg.service_request.domain.service_request;

import static cm.klg.service_request.domain.exception.ServiceRequestErrorCode.SERVICE_REQUEST_400_004;

import cm.klg.common.base.exception.DomainException;

public class ServiceRequestPhoneNumberRequiredException extends DomainException {
  public ServiceRequestPhoneNumberRequiredException() {
    super(SERVICE_REQUEST_400_004);
  }
}
