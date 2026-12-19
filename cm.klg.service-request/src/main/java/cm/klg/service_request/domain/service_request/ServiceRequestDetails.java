package cm.klg.service_request.domain.service_request;

import org.jspecify.annotations.Nullable;

public record ServiceRequestDetails(
    ServiceRequestTitle title,
    ServiceRequestDescription description,
    ServiceRequestLocation location,
    @Nullable PhoneNumber phoneNumber) {
  public ServiceRequestDetails(
      ServiceRequestTitle title,
      ServiceRequestDescription description,
      ServiceRequestLocation location) {
    this(title, description, location, null);
  }
}
