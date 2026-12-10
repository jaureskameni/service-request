package cm.klg.service_request.domain.service_request;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public final class PhoneNumber {
  private final @Nullable String phoneNumber;

  private PhoneNumber(@Nullable String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }

  public static @Nullable PhoneNumber from(@Nullable String phoneNumber) {
    return phoneNumber == null ? null : new PhoneNumber(phoneNumber);
  }

  public @Nullable String value() {
    return phoneNumber;
  }

  public boolean isBlank() {
    return phoneNumber == null || phoneNumber.isBlank();
  }

  public @Nullable String getValue() {
    return phoneNumber;
  }

  @Override
  public boolean equals(Object other) {
    return this == other
        || (other instanceof PhoneNumber that && Objects.equals(phoneNumber, that.phoneNumber));
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(phoneNumber);
  }
}
