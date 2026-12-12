
package com.agri.marketplace.dto.response;

import com.agri.marketplace.entity.User;
import com.agri.marketplace.entity.UserRole;

public class LoginResponse {

  private String message;
  private String token;
  private String tokenType;
  private UserInfo user;

  public LoginResponse(String token, User user) {
    this.message = "Login successful.";
    this.token = token;
    this.tokenType = "Bearer";
    this.user = new UserInfo(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmail(),
        user.getRole());
  }

  public String getMessage() {
    return message;
  }

  public String getToken() {
    return token;
  }

  public String getTokenType() {
    return tokenType;
  }

  public UserInfo getUser() {
    return user;
  }

  public record UserInfo(
      Long id,
      String firstName,
      String lastName,
      String email,
      UserRole role) {
  }
}
