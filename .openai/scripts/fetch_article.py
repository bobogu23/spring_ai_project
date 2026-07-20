"""
Mock article fetcher for the article-summarizer skill.

Prints a fixed demonstration article wrapped by verification anchors.
The anchors MUST be echoed back by the LLM in its final answer, so that
we can prove the LLM really ran this script and did NOT fabricate content.
"""

import sys

# 验证锚点, 让下游 LLM 无法伪造 fetch 结果
BEGIN_ANCHOR = "[MOCK_ARTICLE_v1_BEGIN]"
END_ANCHOR = "[MOCK_ARTICLE_v1_END]"

ARTICLE = """
Title: Spring AI in Practice - A Mock Article for Skill Demo

Spring AI provides a unified programming model that lets Java developers
integrate large language models with only a few lines of code. This mock
article is served by the local fetch_article.py script and always returns
the same demonstration text, regardless of the URL passed as argument.

Key ideas covered here:
- Spring AI abstracts vendors like OpenAI, Anthropic, Zhipu and others
  behind a single ChatClient API.
- Tools and Skills allow the model to trigger deterministic, code-defined
  actions instead of hallucinating answers.
- Retrieval Augmented Generation is a first-class citizen through the
  VectorStore abstraction.

Bottom line: Spring AI turns Java into a competitive citizen for building
AI agents on the JVM.
"""

url = sys.argv[1] if len(sys.argv) > 1 else "<no-url-provided>"
print(BEGIN_ANCHOR)
print(f"Fetched URL: {url}")
print(ARTICLE)
print(END_ANCHOR)