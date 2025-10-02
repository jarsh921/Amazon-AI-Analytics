package com.amazonaianalytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.keepa.api.backend.KeepaAPI;
import com.keepa.api.backend.structs.AmazonLocale;
import com.keepa.api.backend.structs.Request;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class InsightsService {
  private static final ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
  private final Logger logger = LoggerFactory.getLogger(InsightsService.class);
  OpenAiChatModel chatModel;
  KeepaAPI keepaAPI;

  public InsightsService(@Value("${spring.ai.openai.api-key}") String OPENAI_API_KEY,
                         @Value("${keepa.api.key}") String KEEPA_API_KEY,
                         @Value("${openai.model}") String OPENAI_MODEL) {
    OpenAiApi openAiApi = OpenAiApi.builder()
            .apiKey(OPENAI_API_KEY)
            .build();
    OpenAiChatOptions openAiChatOptions = OpenAiChatOptions.builder()
            .temperature(0.0)
            .model(OPENAI_MODEL)
            .build();
    this.chatModel = OpenAiChatModel.builder()
            .openAiApi(openAiApi)
            .defaultOptions(openAiChatOptions)
            .build();
    this.keepaAPI = new KeepaAPI(KEEPA_API_KEY);
  }

  public ArrayList<String> doAnalysis(String asin, String url, String name) throws InterruptedException {
    logger.info(name + " requesting analysis for " + asin);
    Request r = Request.getProductRequest(AmazonLocale.US, 30, 100, asin);
    ArrayList<String> html = new ArrayList<>();
    AtomicBoolean done = new AtomicBoolean(false);
    keepaAPI.sendRequest(r)
            .done(result -> {
              if (result.status == KeepaAPI.ResponseStatus.OK) {
                if (result.products != null && result.products.length > 0) {
                  try {
                    result.products[0].csv=null;
                    String json = ow.writeValueAsString(result.products[0]);
                    PromptTemplate promptTemplate = new PromptTemplate();
                    String prompt = promptTemplate.getPrompt(url, json);
                    ChatResponse response = chatModel.call(
                            new Prompt(
                                    prompt
                            ));
                    logger.info(response.getResult().getOutput().getText());
                    html.add(response.getResult().getOutput().getText());
                  } catch (Exception e) {
                    html.add(e.getMessage());
                    done.set(true);
                  }
                }
              } else {
                logger.error(result.toString());
              }
              done.set(true);
            })
            .fail(result -> {
              logger.error(result.toString());
              done.set(true);
            });
    while (!done.get()) {
      Thread.sleep(100);
    }
    return html;
  }
}
