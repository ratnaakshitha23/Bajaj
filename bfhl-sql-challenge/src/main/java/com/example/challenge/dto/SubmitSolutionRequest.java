package com.example.challenge.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubmitSolutionRequest {
    @JsonProperty("finalQuery")
    private String finalQuery;
}
