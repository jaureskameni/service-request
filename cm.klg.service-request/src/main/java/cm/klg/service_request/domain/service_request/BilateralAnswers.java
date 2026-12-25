package cm.klg.service_request.domain.service_request;

record BilateralAnswers(
    FollowUpAnswer client,
    FollowUpDateTime clientAt,
    FollowUpAnswer provider,
    FollowUpDateTime providerAt) {

  static final BilateralAnswers EMPTY =
      new BilateralAnswers(
          FollowUpAnswer.NULL, FollowUpDateTime.NULL, FollowUpAnswer.NULL, FollowUpDateTime.NULL);

  boolean isClosed() {
    return client != FollowUpAnswer.NULL && provider != FollowUpAnswer.NULL;
  }

  boolean bothYes() {
    return client == FollowUpAnswer.YES && provider == FollowUpAnswer.YES;
  }

  boolean bothNo() {
    return client == FollowUpAnswer.NO && provider == FollowUpAnswer.NO;
  }

  BilateralAnswers withAnswer(FollowUpParty party, FollowUpAnswer answer, FollowUpDateTime at) {
    return party == FollowUpParty.CLIENT
        ? new BilateralAnswers(answer, at, provider, providerAt)
        : new BilateralAnswers(client, clientAt, answer, at);
  }
}
