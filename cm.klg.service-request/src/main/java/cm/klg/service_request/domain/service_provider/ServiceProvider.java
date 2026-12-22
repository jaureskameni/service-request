package cm.klg.service_request.domain.service_provider;

import cm.klg.common.base.domain.CreatedAt;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import cm.klg.service_request.domain.user.UserId;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

@Getter
public class ServiceProvider {
  private final ServiceProviderId id;
  private final UserId userId;
  private ServiceProviderStatus status;
  private @Nullable CreatedAt approvedAt;
  private final Set<ServiceTypeId> serviceTypeIds;

  public ServiceProvider(
      ServiceProviderId id,
      UserId userId,
      ServiceProviderStatus status,
      @Nullable CreatedAt approvedAt) {
    this(id, userId, status, approvedAt, Set.of());
  }

  public ServiceProvider(
      ServiceProviderId id,
      UserId userId,
      ServiceProviderStatus status,
      @Nullable CreatedAt approvedAt,
      Set<ServiceTypeId> serviceTypeIds) {
    this.id = id;
    this.userId = userId;
    this.status = status;
    this.approvedAt = approvedAt;
    this.serviceTypeIds = new HashSet<>(serviceTypeIds);
  }

  public static ServiceProvider reconstitute(
      ServiceProviderId id,
      UserId userId,
      ServiceProviderStatus status,
      @Nullable CreatedAt approvedAt) {
    return new ServiceProvider(id, userId, status, approvedAt);
  }

  public static ServiceProvider reconstitute(
      ServiceProviderId id,
      UserId userId,
      ServiceProviderStatus status,
      @Nullable CreatedAt approvedAt,
      Set<ServiceTypeId> serviceTypeIds) {
    return new ServiceProvider(id, userId, status, approvedAt, serviceTypeIds);
  }

  public void approve(CreatedAt approvedAt) {
    this.status = ServiceProviderStatus.APPROVED;
    this.approvedAt = approvedAt;
  }

  public void reject() {
    this.status = ServiceProviderStatus.REJECTED;
    this.approvedAt = null;
  }

  public void ban() {
    this.status = ServiceProviderStatus.BANNED;
  }

  public void unban() {
    this.status = ServiceProviderStatus.APPROVED;
  }

  public boolean isOwnedBy(UserId userId) {
    return this.userId.equals(userId);
  }

  public boolean isApproved() {
    return status == ServiceProviderStatus.APPROVED;
  }

  public boolean offersServiceType(ServiceTypeId serviceTypeId) {
    return serviceTypeIds.contains(serviceTypeId);
  }

  public void ensureDoesNotRequestServiceTypeItOffers(ServiceTypeId serviceTypeId) {
    if (offersServiceType(serviceTypeId)) {
      throw new ServiceProviderCannotRequestServiceItOffersException();
    }
  }

  public void setServiceTypeActive(ServiceTypeId serviceTypeId, boolean active) {
    if (active) {
      serviceTypeIds.add(serviceTypeId);
    } else {
      serviceTypeIds.remove(serviceTypeId);
    }
  }

  public void replaceActiveServiceTypes(Set<ServiceTypeId> activeServiceTypeIds) {
    serviceTypeIds.clear();
    serviceTypeIds.addAll(activeServiceTypeIds);
  }

  public void ensureCanReceiveRequestFrom(UserId requesterId) {
    if (isOwnedBy(requesterId)) {
      throw new ServiceProviderCannotRequestOwnServiceException();
    }
    if (!isApproved()) {
      throw new UnauthorizedProviderException();
    }
  }
}
