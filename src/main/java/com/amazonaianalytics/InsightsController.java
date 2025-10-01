package com.amazonaianalytics;

import java.security.Principal;
import java.util.ArrayList;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = {"insights"})
@Validated
@CrossOrigin
public class InsightsController {
  @Autowired
  private InsightsService insightsService;

  @PostMapping("/analysis")
  public ResponseEntity<Object> analyzeProduct(@Valid @RequestBody ProductRequestDTO productRequestDTO, Principal principal) {
    try {
      ArrayList<String> strings = insightsService.doAnalysis(productRequestDTO.getAsin(),
              productRequestDTO.getUrl(), principal.getName());
      if (strings.size() > 0) {
        return ResponseEntity.status(HttpStatus.OK).body(strings.get(0));
      } else {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
      }
    } catch (InterruptedException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }
  }
}
