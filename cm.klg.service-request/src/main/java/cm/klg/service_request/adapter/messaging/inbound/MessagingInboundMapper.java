package cm.klg.service_request.adapter.messaging.inbound;

import cm.klg.generated.uam.adapter.messaging.inbound.dto.UamUserCreatedEventDTO;
import cm.klg.generated.uam.adapter.messaging.inbound.dto.UamUserUpdatedEventDTO;
import cm.klg.service_request.application.usecase.AddServiceProviderServiceTypeUseCase;
import cm.klg.service_request.application.usecase.ApproveServiceProviderUseCase;
import cm.klg.service_request.application.usecase.BanServiceProviderUseCase;
import cm.klg.service_request.application.usecase.CreateUserUseCase;
import cm.klg.service_request.application.usecase.UnbanServiceProviderUseCase;
import cm.klg.service_request.application.usecase.UpdateUserUseCase;
import cm.klg.service_request.domain.service_request.ServiceTypeId;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.openapitools.model.ServiceProviderServiceProviderApprovedEventDTO;
import org.openapitools.model.ServiceProviderServiceProviderBannedEventDTO;
import org.openapitools.model.ServiceProviderServiceProviderServiceAddedEventDTO;
import org.openapitools.model.ServiceProviderServiceProviderServiceTypeDTO;
import org.openapitools.model.ServiceProviderServiceProviderUnbannedEventDTO;

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MessagingInboundMapper {

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id")
  @Mapping(target = "firstname", source = "firstname")
  @Mapping(target = "lastname", source = "lastname")
  @Mapping(target = "countryCode", source = "phoneNumber.countryCode")
  @Mapping(target = "phoneNumber", source = "phoneNumber.number")
  @Mapping(target = "email", source = "email")
  @Mapping(target = "createdAt", source = "createdAt")
  CreateUserUseCase.CreateNewUserCommand toCreateUserCommand(
      UamUserCreatedEventDTO userCreatedEventDTO);

  @Mapping(target = "userId.value", source = "id")
  @Mapping(target = "lastname.value", source = "lastname")
  @Mapping(target = "firstname.value", source = "firstname")
  @Mapping(target = "email.value", source = "email")
  @Mapping(target = "phoneNumber.countryCode", source = "phoneNumber.countryCode")
  @Mapping(target = "phoneNumber.number", source = "phoneNumber.number")
  UpdateUserUseCase.UpdateUserCommand toUpdateUserCommand(
      UamUserUpdatedEventDTO userUpdatedEventDTO);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "userId.value", source = "userId")
  @Mapping(target = "serviceProviderId.value", source = "serviceProviderId")
  @Mapping(target = "approvedAt.value", source = "approvedAt")
  @Mapping(
      target = "activeServiceTypeIds",
      expression = "java(activeServiceTypeIds(providerApprovedEventDTO))")
  ApproveServiceProviderUseCase.ApproveServiceProviderCommand toApproveServiceProviderCommand(
      ServiceProviderServiceProviderApprovedEventDTO providerApprovedEventDTO);

  default Set<ServiceTypeId> activeServiceTypeIds(
      ServiceProviderServiceProviderApprovedEventDTO event) {
    if (event == null || event.getServiceTypes() == null) {
      return Set.of();
    }
    return event.getServiceTypes().stream()
        .filter(type -> Boolean.TRUE.equals(type.getIsActive()))
        .map(ServiceProviderServiceProviderServiceTypeDTO::getServiceTypeId)
        .filter(java.util.Objects::nonNull)
        .map(ServiceTypeId::from)
        .collect(Collectors.toSet());
  }

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "serviceProviderId.value", source = "serviceProviderId")
  @Mapping(target = "serviceTypeId.value", source = "serviceTypeId")
  @Mapping(target = "active", source = "isActive")
  AddServiceProviderServiceTypeUseCase.Command toAddServiceProviderServiceTypeCommand(
      ServiceProviderServiceProviderServiceAddedEventDTO event);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "serviceProviderId.value", source = "serviceProviderId")
  BanServiceProviderUseCase.Command toBanServiceProviderCommand(
      ServiceProviderServiceProviderBannedEventDTO event);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "serviceProviderId.value", source = "serviceProviderId")
  UnbanServiceProviderUseCase.Command toUnbanServiceProviderCommand(
      ServiceProviderServiceProviderUnbannedEventDTO event);
}
