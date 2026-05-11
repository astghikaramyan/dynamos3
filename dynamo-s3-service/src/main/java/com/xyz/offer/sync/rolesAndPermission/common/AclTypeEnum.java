package com.xyz.offer.sync.rolesAndPermission.common;

import java.io.IOException;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public enum AclTypeEnum {

  ALL("ALL"),
  USE_LIST("USE_LIST");

  private String value;

  AclTypeEnum(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  public static AclTypeEnum fromValue(String input) {
    for (AclTypeEnum b : AclTypeEnum.values()) {
      if (b.value.equals(input)) {
        return b;
      }
    }
    return null;
  }

  public static class Adapter extends TypeAdapter<AclTypeEnum> {
    @Override
    public void write(final JsonWriter jsonWriter, final AclTypeEnum enumeration) throws IOException {
      jsonWriter.value(String.valueOf(enumeration.getValue()));
    }

    @Override
    public AclTypeEnum read(final JsonReader jsonReader) throws IOException {
      Object value = jsonReader.nextString();
      return AclTypeEnum.fromValue((String) (value));
    }
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }
}
