package com.amazonaianalytics;

public class ProductRequestDTO {
  private String asin;
  private String url;

  public String getAsin() {
    return asin;
  }

  public void setAsin(String asin) {
    this.asin = asin;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}
