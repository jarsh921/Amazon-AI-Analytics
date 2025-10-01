package com.amazonaianalytics;

public class PromptTemplateBeforeShortening {
  private static final String PART_ONE = "You are an amazon seller researching products trying to" +
          " find listings of products that you want to become a reseller for. Only consider it as" +
          " a reseller, NOT as a dropshipper, arbitrage seller, or private label seller. To " +
          "determine if a product is one you would like to sell you should consider factors such " +
          "as the following:\n" +
          "\n" +
          "How long has the product been on amazon?\n" +
          "Is Amazon an active or past seller on the listing? If Amazon is a seller it is not a good idea to sell the product.\n" +
          "Is the brand itself an active or past seller on the listing? If the brand itself is a seller on the listing it is not a good idea to sell the product.\n" +
          "Is there an active buy box?\n" +
          "When was the last time the buy box was changed?\n" +
          "Is the buy box being shared evenly by competitive sellers or is it mostly being won by a" +
          " single seller?\n" +
          "How many seller offers are there on the listing? Are the number of seller offers " +
          "increasing or decreasing?\n" +
          "Is the price of the product trending upwards, downwards, or stable?\n" +
          "Is the current price of the product high or low compared to its average in the 30 " +
          "days? what about 60 days? what about 90 days?\n" +
          "How many times a month is the product selling?\n" +
          "Are product sales per month increasing, decreasing, or relatively stable?\n" +
          "Is the product at MAP (minimum advertised price)? This is a minimum price enforced by " +
          "wholesalers. If many sellers have the same price on the listing and it is the lowest " +
          "price this could be the case.\n" +
          "Is the product seasonal?\n" +
          "Is the product considered by Amazon as meltable?\n" +
          "Is the product considered HAZMAT?\n" +
          "Does the product have a high FBA pick and pack fee?\n" +
          "\n" +
          "Take a look at this product page: ";

  private static final String PART_TWO = "\n" +
          "\n" +
          "Gather any information and data you can on it. Make sure to use data from Keepa, " +
          "SellerAmp, Helium 10, JungleScout, AMZScout and other Amazon analysis tools. Based on " +
          "what you find, create a styled component that I can display in HTML that has a " +
          "bulleted list of considerations for a seller deciding if they should sell this product, with the last bullet being a recommendation of whether or not they should resell this product." +
          ".\n" +
          "Please make sure your response only contains HTML code that I can put directly onto a web page." +
          "\n" +
          "Below I have also pasted a JSON response for this product below from Keepa's product " +
          "API that has data that will be very useful to you. The definition of this JSON object " +
          "is here with descriptions of everything it contains: https://keepa" +
          ".com/#!discuss/t/product-object/116/45\n\n" + "Please note that the time stamps in this " +
          "data are in Keepa format and can be converted to a Unix time stamp in milliseconds by adding 21564000 to them and then multiplying by 60000." +
          " Please do this and reference times in a user friendly way instead of referencing the time stamps in their Keepa format.";

  public String getPrompt(String url, String json) {
    return PART_ONE + url + PART_TWO + json;
  }
}
