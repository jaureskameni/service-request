package cm.klg.service_request.adapter.persistence.outbound.jpa;

import cm.klg.common.base.domain.AggregateRootEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@SuppressWarnings("JpaDataSourceORMInspection")
@FieldNameConstants
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "t_service_provider")
public class ServiceProviderJpa extends AggregateRootEntity<UUID> {
  @Id
  @Column(name = "c_id")
  private UUID id;

  @Column(name = "c_user_id")
  private UUID userId;

  @Column(name = "c_status")
  private String status;

  @Column(name = "c_approved_at")
  private LocalDateTime approvedAt;

  @ElementCollection
  @CollectionTable(
      name = "t_service_provider_service_type",
      joinColumns = @JoinColumn(name = "c_service_provider_id"))
  @Column(name = "c_service_type_id", nullable = false)
  private Set<UUID> serviceTypeIds = new HashSet<>();

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    ServiceProviderJpa that = (ServiceProviderJpa) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
