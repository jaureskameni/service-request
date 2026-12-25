package cm.klg.service_request.domain.service_request;

import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
public class ServiceRequestFollowUp {
  public static final ServiceRequestFollowUp NULL = empty(ServiceRequestFollowUpId.NULL);

  private final ServiceRequestFollowUpId id;
  private BilateralAnswers agreement;
  private BilateralAnswers completion;
  private FollowUpDateTime scheduledAt;
  private FollowUpDateTime agreementConfirmedAt;
  private FollowUpDateTime completionConfirmedAt;

  ServiceRequestFollowUp(
      ServiceRequestFollowUpId id,
      BilateralAnswers agreement,
      BilateralAnswers completion,
      FollowUpDateTime scheduledAt,
      FollowUpDateTime agreementConfirmedAt,
      FollowUpDateTime completionConfirmedAt) {
    this.id = id;
    this.agreement = agreement;
    this.completion = completion;
    this.scheduledAt = scheduledAt;
    this.agreementConfirmedAt = agreementConfirmedAt;
    this.completionConfirmedAt = completionConfirmedAt;
  }

  private static ServiceRequestFollowUp empty(ServiceRequestFollowUpId id) {
    return new ServiceRequestFollowUp(
        id,
        BilateralAnswers.EMPTY,
        BilateralAnswers.EMPTY,
        FollowUpDateTime.NULL,
        FollowUpDateTime.NULL,
        FollowUpDateTime.NULL);
  }

  public static ServiceRequestFollowUp start() {
    return empty(ServiceRequestFollowUpId.generate());
  }

  public static ServiceRequestFollowUp reconstitute(
      ServiceRequestFollowUpId id,
      FollowUpAnswer clientAgreement,
      FollowUpDateTime clientAgreementAt,
      FollowUpAnswer providerAgreement,
      FollowUpDateTime providerAgreementAt,
      FollowUpDateTime scheduledAt,
      FollowUpDateTime agreementConfirmedAt,
      FollowUpAnswer clientCompletion,
      FollowUpDateTime clientCompletionAt,
      FollowUpAnswer providerCompletion,
      FollowUpDateTime providerCompletionAt,
      FollowUpDateTime completionConfirmedAt) {
    return new ServiceRequestFollowUp(
        id,
        new BilateralAnswers(
            clientAgreement, clientAgreementAt, providerAgreement, providerAgreementAt),
        new BilateralAnswers(
            clientCompletion, clientCompletionAt, providerCompletion, providerCompletionAt),
        scheduledAt,
        agreementConfirmedAt,
        completionConfirmedAt);
  }

  void answerAgreement(FollowUpParty party, FollowUpAnswer answer) {
    requireOpenStage(answer, agreement);
    FollowUpDateTime answeredAt = FollowUpDateTime.from(LocalDateTime.now());
    agreement = agreement.withAnswer(party, answer, answeredAt);
    if (bothPartiesAnsweredYes()) {
      agreementConfirmedAt = answeredAt;
    }
  }

  void answerCompletion(
      FollowUpParty party, FollowUpAnswer completionAnswer, Duration completionDelay) {
    requireOpenStage(completionAnswer, completion);
    if (!bothPartiesAnsweredYes()) {
      throw new InvalidFollowUpTransitionException();
    }
    LocalDateTime answeredAt = LocalDateTime.now();
    FollowUpDateTime responseOpensAt = completionResponseWindowStartsAt(completionDelay);
    if (responseOpensAt.isNull()) {
      throw new InvalidFollowUpTransitionException();
    }
    if (answeredAt.isBefore(responseOpensAt.valueOrThrow())) {
      throw new CompletionNotYetAvailableException();
    }
    completion = completion.withAnswer(party, completionAnswer, FollowUpDateTime.from(answeredAt));
    if (completion.bothYes()) {
      completionConfirmedAt = FollowUpDateTime.from(answeredAt);
    }
  }

  private FollowUpDateTime completionResponseWindowStartsAt(Duration completionDelay) {
    if (isNull() || !bothPartiesAnsweredYes()) {
      return FollowUpDateTime.NULL;
    }
    LocalDateTime responseOpensAt = scheduledAt.isNull()
        ? agreementConfirmedAt.valueOrThrow().plus(completionDelay)
        : scheduledAt.valueOrThrow();
    return FollowUpDateTime.from(responseOpensAt);
  }

  public boolean isReviewEligible() {
    return completion.client() == FollowUpAnswer.YES;
  }

  ServiceRequestFollowUpActions computeAvailableActionsFor(
      FollowUpParty party, Duration completionDelay, boolean reviewAlreadyExists) {
    if (isNull()) {
      return ServiceRequestFollowUpActions.none();
    }
    boolean canAnswerCompletion =
        bothPartiesAnsweredYes()
            && !completion.isClosed()
            && !LocalDateTime.now()
                .isBefore(completionResponseWindowStartsAt(completionDelay).valueOrThrow());
    boolean canSubmitReview =
        party == FollowUpParty.CLIENT && isReviewEligible() && !reviewAlreadyExists;
    return new ServiceRequestFollowUpActions(
        !agreement.isClosed(),
        canAnswerCompletion,
        canSubmitReview,
        completionResponseWindowStartsAt(completionDelay));
  }

  public FollowUpStatus followUpStatus() {
    if (isNull()) {
      return FollowUpStatus.WAITING_FOR_AGREEMENT;
    }
    if (!agreement.isClosed()) {
      return FollowUpStatus.WAITING_FOR_AGREEMENT;
    }
    if (agreement.client() == FollowUpAnswer.YES
        && agreement.provider() == FollowUpAnswer.YES) {
      return switch (completion.client()) {
        case YES ->
            switch (completion.provider()) {
              case YES -> FollowUpStatus.COMPLETION_CONFIRMED;
              case NO -> FollowUpStatus.COMPLETION_DISPUTED;
              case NULL -> FollowUpStatus.COMPLETION_REPORTED_BY_CLIENT;
            };
        case NO ->
            switch (completion.provider()) {
              case YES -> FollowUpStatus.COMPLETION_DISPUTED;
              case NO -> FollowUpStatus.NOT_COMPLETED;
              case NULL -> FollowUpStatus.WAITING_FOR_COMPLETION;
            };
        case NULL ->
            switch (completion.provider()) {
              case YES -> FollowUpStatus.WAITING_FOR_COMPLETION;
              case NO -> FollowUpStatus.WAITING_FOR_COMPLETION;
              case NULL -> FollowUpStatus.WAITING_FOR_COMPLETION;
            };
      };
    }
    if (agreement.client() == FollowUpAnswer.NO
        && agreement.provider() == FollowUpAnswer.NO) {
      return FollowUpStatus.NO_AGREEMENT;
    }
    if (agreement.client() == FollowUpAnswer.YES
        && agreement.provider() == FollowUpAnswer.NO) {
      return FollowUpStatus.AGREEMENT_DISPUTED;
    }
    if (agreement.client() == FollowUpAnswer.NO
        && agreement.provider() == FollowUpAnswer.YES) {
      return FollowUpStatus.AGREEMENT_DISPUTED;
    }
    throw new IllegalStateException("Closed agreement has an unsupported answer combination");
  }

  public boolean isNull() {
    return this == NULL;
  }

    public FollowUpAnswer getClientAgreement() {
    return agreement.client();
  }

  public FollowUpDateTime getClientAgreementAt() {
    return agreement.clientAt();
  }

  public FollowUpAnswer getProviderAgreement() {
    return agreement.provider();
  }

  public FollowUpDateTime getProviderAgreementAt() {
    return agreement.providerAt();
  }

  boolean bothPartiesAnsweredYes() {
    return agreement.bothYes();
  }

  public FollowUpAnswer getClientCompletion() {
    return completion.client();
  }

  public FollowUpDateTime getClientCompletionAt() {
    return completion.clientAt();
  }

  public FollowUpAnswer getProviderCompletion() {
    return completion.provider();
  }

  public FollowUpDateTime getProviderCompletionAt() {
    return completion.providerAt();
  }

  private void requireOpenStage(FollowUpAnswer answer, BilateralAnswers answers) {
    if (isNull() || answer == FollowUpAnswer.NULL || answers.isClosed()) {
      throw new InvalidFollowUpTransitionException();
    }
  }
}
