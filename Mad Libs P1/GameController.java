package com.madlibs.controller;

import com.madlibs.model.ParseRequest;
import com.madlibs.model.ParsedWord;
import com.madlibs.model.ResultResponse;
import com.madlibs.service.NlpService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(originPatterns = "*") // Allows local file:// & localhost during development
public class GameController {

    private final NlpService nlpService;

    public GameController(NlpService nlpService) {
        this.nlpService = nlpService;
    }

    @PostMapping("/parse")
    public List<ParsedWord> parseText(@RequestBody ParseRequest request) {
        return nlpService.parse(request.getText());
    }

    @PostMapping("/result")
    public ResultResponse getResult(@RequestBody List<ParsedWord> words) {
        return nlpService.mergeResult(words);
    }
}