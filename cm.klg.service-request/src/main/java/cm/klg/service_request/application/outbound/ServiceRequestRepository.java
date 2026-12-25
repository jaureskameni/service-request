package cm.klg.service_request.application.outbound;

import cm.klg.service_request.application.views.ServiceRequestViews.ServiceRequestView1;
import cm.klg.service_request.domain.service_provider.ServiceProviderId;
import cm.klg.service_request.domain.service_request.ServiceRequest;
import cm.klg.service_request.domain.service_request.ServiceRequestId;
import cm.klg.service_request.domain.service_request.ServiceRequestNotFoundException;
import cm.klg.service_request.domain.service_request.ServiceRequestStatus;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import cm.klg.service_request.utils.PageData;
import cm.klg.service_request.utils.PaginationFetchRequest;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface ServiceRequestRepository {
  void insert(ServiceRequest serviceRequest);

  void update(ServiceRequest serviceRequest);

  boolean existsActiveRequestForProviderAndServiceType(
      UserId userId, ServiceProviderId serviceProviderId, ServiceTypeId serviceTypeId);

  boolean hasActiveRequestForProviderAndServiceType(
      UserId userId, ServiceProviderId serviceProviderId, ServiceTypeId serviceTypeId);

  long countMyRequests(UserId userId, @Nullable ServiceRequestStatus status);

  long countRequestsByProvider(ServiceProviderId providerId, @Nullable ServiceRequestStatus status);

  PageData<ServiceRequestView1> loadAllMyRequestsAsView1(
      UserId userId, PaginationFetchRequest pagination);

  PageData<ServiceRequestView1> loadAllMyRequestByStatusAsView1(
      UserId userId, ServiceRequestStatus status, PaginationFetchRequest pagination);

  PageData<ServiceRequestView1> loadAllRequestsByProviderAsView1(
      ServiceProviderId providerId, PaginationFetchRequest pagination);

  PageData<ServiceRequestView1> loadAllRequestByProviderAndStatusAsView1(
      ServiceProviderId providerId, ServiceRequestStatus status, PaginationFetchRequest pagination);

  ServiceRequest load(ServiceRequestId id) throws ServiceRequestNotFoundException;
}
