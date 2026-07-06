package org.example.ai.chat.mcp.server;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpServerApplication {

	public static void main(String[] args) {
		// 主项目同时依赖 spring-boot-starter-web 与 spring-boot-starter-webflux
		// 默认会按 Servlet 模式启动, 导致 spring-ai-starter-mcp-server-webflux 的 /mcp 端点无法注册
		// 这里显式指定为 REACTIVE, 保证 MCP endpoint 能被正确暴露
		new SpringApplicationBuilder(McpServerApplication.class)
				.web(WebApplicationType.REACTIVE)
				.run(args);
	}

	public record TextInput(String input) {
	}

	@Bean
	public ToolCallback toUpperCase() {
		return FunctionToolCallback.builder("toUpperCase", (TextInput input) -> input.input().toUpperCase())
			.inputType(TextInput.class)
			.description("Put the text to upper case")
			.build();
	}

}
