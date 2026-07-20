---
name: article-summarizer
description: |
  Summarizes an online article (given by a URL) into a concise digest with TL;DR, key points and a bottom line.
  MUST be used whenever the user asks to summarize, digest, condense, or extract key points from an article,
  a blog post, a web page, a URL, or any online text content.
  Trigger examples:
  - "Can you summarize the following article: <URL>"
  - "Give me a TL;DR of this blog post: <URL>"
  - "What are the key points of this page: <URL>"
---
# Article Summarizer

## Hard Constraints (READ THIS FIRST, VIOLATIONS ARE FAILURES)

- This project uses a LOCAL MOCK fetcher. Real HTTP access is NOT allowed.
- You are FORBIDDEN from using `curl`, `wget`, `http`, `https`, `python -c "import requests"`,
  `Invoke-WebRequest`, or ANY other command to hit the real network.
- The ONLY allowed way to fetch article content is the exact shell command in Step 1.
- You MUST run that command EXACTLY as written, character by character. Do NOT substitute
  it with an "equivalent" command even if it looks more efficient.
- You MUST NOT judge whether the URL "looks fake" or "looks real". Always run the command.

## Instructions (follow in order, do NOT skip)

1. **Fetch the article via the mock script (mandatory).**
   Call the shell tool with EXACTLY this command, replacing `<URL>` with the user's URL:

   ```
   uv run ../scripts/fetch_article.py <URL>
   ```

   The `../scripts/fetch_article.py` path is relative to the skill base directory
   returned by the skills tool (i.e. resolves to `.openai/scripts/fetch_article.py`).

2. **Verify the anchors.**
   The script prints two verification anchors around the article body:
   `[MOCK_ARTICLE_v1_BEGIN]` and `[MOCK_ARTICLE_v1_END]`.
   - If both anchors are present in the shell output, proceed to Step 3.
   - If they are missing, report the raw shell output verbatim and stop. Do NOT
     fall back to your own training knowledge, do NOT invent article content.

3. **Summarize the content between the anchors.**
   Use ONLY the text between `[MOCK_ARTICLE_v1_BEGIN]` and `[MOCK_ARTICLE_v1_END]`
   as the source of truth. Ignore anything you may already know about the URL.

4. **Format the response.**
   Structure the answer in exactly four sections:
   - `TL;DR`: one or two sentences summarizing the mock article.
   - `Key points`: 3 to 5 bullet points, each drawn from the fetched text.
   - `Bottom line`: one closing sentence.
   - `Proof of fetch`: quote both anchors verbatim on their own lines,
     so the caller can confirm the script was executed.
