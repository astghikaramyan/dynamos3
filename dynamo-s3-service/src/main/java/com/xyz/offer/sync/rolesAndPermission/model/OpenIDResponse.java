package com.xyz.offer.sync.rolesAndPermission.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder
    ({
        "sub",
        "FirstName",
        "roles",
        "LastName",
        "email"
    })
public class OpenIDResponse {

  @JsonProperty("sub")
  private String sub;

  @JsonProperty("firstName")
  private String firstName;

  @JsonProperty("roles")
  private List<String> roles;

  @JsonProperty("lastName")
  private String lastName;

  @JsonProperty("email")
  private String email;

  @Override
  public String toString() {
    ObjectMapper mapper = new ObjectMapper();
    try {
      return mapper.writeValueAsString(this);
    } catch (JsonProcessingException e) {
      e.printStackTrace();
      return super.toString();
    }
  }

}
