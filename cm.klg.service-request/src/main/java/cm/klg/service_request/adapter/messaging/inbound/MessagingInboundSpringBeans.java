package cm.klg.service_request.adapter.messaging.inbound;

import cm.klg.service_request.application.usecase.AddServiceProviderServiceTypeUseCase;
import cm.klg.service_request.application.usecase.ApproveServiceProviderUseCase;
import cm.klg.service_request.application.usecase.BanServiceProviderUseCase;
import cm.klg.service_request.application.usecase.CreateUserUseCase;
import cm.klg.service_request.application.usecase.DeleteUserUseCase;
import cm.klg.service_request.application.usecase.UnbanServiceProviderUseCase;
import cm.klg.service_request.application.usecase.UpdateUserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessagingInboundSpringBeans {

  @Bean
  public CreateUserInboundEventHandler createUserInboundEventHandler(
      CreateUserUseCase createUserUseCase, MessagingInboundMapper messagingInboundMapper) {
    return new CreateUserInboundEventHandler(createUserUseCase, messagingInboundMapper);
  }

  @Bean
  public UpdateUserInboundEventHandler updateUserInboundEventHandler(
      UpdateUserUseCase updateUserUseCase, MessagingInboundMapper messagingInboundMapper) {
    return new UpdateUserInboundEventHandler(updateUserUseCase, messagingInboundMapper);
  }

  @Bean
  public DeleteUserInboundEventHandler deleteUserInboundEventHandler(
      DeleteUserUseCase deleteUserUseCase, MessagingInboundMapper messagingInboundMapper) {
    return new DeleteUserInboundEventHandler(deleteUserUseCase, messagingInboundMapper);
  }

  @Bean
  public ApproveServiceProviderInboundEventHandler approveServiceProviderInboundEventHandler(
      ApproveServiceProviderUseCase approveServiceProviderUseCase,
      MessagingInboundMapper messagingInboundMapper) {
    return new ApproveServiceProviderInboundEventHandler(
        approveServiceProviderUseCase, messagingInboundMapper);
  }

  @Bean
  public AddServiceProviderServiceTypeInboundEventHandler
      addServiceProviderServiceTypeInboundEventHandler(
          AddServiceProviderServiceTypeUseCase useCase, MessagingInboundMapper mapper) {
    return new AddServiceProviderServiceTypeInboundEventHandler(useCase, mapper);
  }

  @Bean
  public BanServiceProviderInboundEventHandler banServiceProviderInboundEventHandler(
      BanServiceProviderUseCase useCase, MessagingInboundMapper mapper) {
    return new BanServiceProviderInboundEventHandler(useCase, mapper);
  }

  @Bean
  public UnbanServiceProviderInboundEventHandler unbanServiceProviderInboundEventHandler(
      UnbanServiceProviderUseCase useCase, MessagingInboundMapper mapper) {
    return new UnbanServiceProviderInboundEventHandler(useCase, mapper);
  }
}
