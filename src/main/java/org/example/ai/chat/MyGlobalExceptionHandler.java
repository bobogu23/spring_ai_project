package org.example.ai.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MyGlobalExceptionHandler {
    private Logger logger= LoggerFactory.getLogger(getClass());

    private static final String LLM_COMMUNICATION_ERROR =
            "Unable to communicate with the configured LLM. Please try again later.";

    @ExceptionHandler(Exception.class)
    ProblemDetail handle(Exception exception) {
        logger.error("OpenAI returned an error.", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, LLM_COMMUNICATION_ERROR);
    }

}
