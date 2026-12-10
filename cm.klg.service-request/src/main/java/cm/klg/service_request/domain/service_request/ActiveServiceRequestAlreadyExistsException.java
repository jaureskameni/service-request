package cm.klg.service_request.domain.service_request;

import static cm.klg.service_request.domain.exception.ServiceRequestErrorCode.SERVICE_REQUEST_409_006;

import cm.klg.common.base.exception.DomainException;

public class ActiveServiceRequestAlreadyExistsException extends DomainException {
  public ActiveServiceRequestAlreadyExistsException() {
    super(SERVICE_REQUEST_409_006);
  }
}
