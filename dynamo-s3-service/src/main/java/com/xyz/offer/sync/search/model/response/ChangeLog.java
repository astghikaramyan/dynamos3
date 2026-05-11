package com.xyz.offer.sync.search.model.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChangeLog {

  @JsonProperty("imageDifference")
  private List<imageDifference> imageDifferences;
  @JsonProperty("image")
  private String image;
  @JsonProperty("previousImage")
  private String previousImage;

  public List<imageDifference> getImageDifferences() {
    return imageDifferences;
  }

  public void setImageDifferences(List<imageDifference> imageDifferences) {
    this.imageDifferences = imageDifferences;
  }

  public String getImage() {
    return image;
  }

  public void setImage(String image) {
    this.image = image;
  }

  public String getPreviousImage() {
    return previousImage;
  }

  public void setPreviousImage(String previousImage) {
    this.previousImage = previousImage;
  }

  @Override
  public String toString() {
    return "ChangeLog{"
        + "imageDifferences=" + imageDifferences
        + ", image='" + image + '\''
        + ", previousImage='" + previousImage + '\''
        + '}';
  }
}
