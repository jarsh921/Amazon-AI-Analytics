package com.amazonaianalytics;

public class PromptTemplate {
  private static final String PART_ONE = "You are an amazon seller researching products trying to" +
          " find products that you want to become a reseller for. Only consider it as" +
          " a reseller, NOT as a dropshipper, arbitrage seller, or private label seller." +
          "\n" +
          "Take a look at this product page: ";

  private static final String PART_TWO = "\n" +
          "\n" +
          "Gather any information and data you can on it. Based on " +
          "what you find, create a styled component that I can display in HTML that has a " +
          "bulleted list of considerations for a seller deciding if they should sell this product, with the last bullet being a recommendation of whether or not they should resell this product." +
          ".\n" +
          "Please make sure your response only contains HTML code that I can put directly onto a web page." +
          "\n" +
          "Below I have also pasted a JSON response for this product below from Keepa's product " +
          "API that has data that will be very useful to you. The definition of this JSON object " +
          "is here with descriptions of everything it contains: https://keepa" +
          ".com/#!discuss/t/product-object/116/45\n";

  public String getPrompt(String url, String json) {
    return PART_ONE + url + PART_TWO + json;
  }
}
