package com.gaebalhagae.llm;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenRouterClientTest {

    @Test
    void 쉼표로_여러_모델을_받고_맨_끝에_무료_라우터를_붙인다() {
        assertThat(OpenRouterClient.parseModels(" a:free , b:free,,a:free "))
                .containsExactly("a:free", "b:free", OpenRouterClient.FREE_ROUTER);
    }

    @Test
    void 무료_라우터를_직접_적었으면_한_번만_넣는다() {
        assertThat(OpenRouterClient.parseModels("openrouter/free, a:free"))
                .containsExactly(OpenRouterClient.FREE_ROUTER, "a:free");
    }

    @Test
    void 비어_있으면_무료_라우터만_쓴다() {
        assertThat(OpenRouterClient.parseModels("")).containsExactly(OpenRouterClient.FREE_ROUTER);
        assertThat(OpenRouterClient.parseModels(null)).containsExactly(OpenRouterClient.FREE_ROUTER);
    }

    @Test
    void 요청에_첫_모델과_대체_순서를_함께_보낸다() {
        Map<String, Object> body = OpenRouterClient.requestBody(
                List.of("a:free", OpenRouterClient.FREE_ROUTER), "sys", "user");
        assertThat(body.get("model")).isEqualTo("a:free");
        assertThat(body.get("models")).isEqualTo(List.of("a:free", OpenRouterClient.FREE_ROUTER));
        assertThat(body.get("max_tokens")).isEqualTo(OpenRouterClient.MAX_TOKENS);
    }
}
