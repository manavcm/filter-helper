# Filter Helper

An Android app that picks a laboratory filter for a sample, and lets you ask an AI why.

The AI does not guess. It calls a small MCP server written in Kotlin that runs **inside the app**, so the chat and the Find screen always use the same rules.

| Find | Ask |
|---|---|
| ![The Find screen: a nylon filter for water, with particles resting on the membrane](docs/find.png) | ![The Ask screen: the AI called recommend_filter and explains its answer](docs/ask.png) |

[Watch the demo video](docs/demo.mp4) (recorded on an emulator, the waiting is sped up)

## What it does

- **Find**: choose the liquid, the purpose, the volume, and whether the sample has protein or looks cloudy. You get a membrane, a pore size and a filter size, with the reasons.
- **Ask**: chat with [AI Connect](https://github.com/TensorPass/aiconnect). The first answers are free and need no sign in.

## How the chat reaches Kotlin

```
AI Connect chat (WebView, http://localhost)
      │  fetch("/mcp")          caught in the page, never leaves the phone
      ▼
AskBridge  (WebMessageListener, only for the app's own page)
      ▼
McpServer  (JSON-RPC: initialize, tools/list, tools/call)
      ▼
FilterAdvisor  (plain Kotlin rules, also used by the Find screen)
```

- The page comes from the app's assets through `WebViewAssetLoader` as `http://localhost`, an address that a TensorPass site key works on.
- There is no web server and no open port.
- Links open in the browser. The WebView only shows the app's own page.
- A wrong tool value comes back as words, so the model can correct itself.

The question you type, and the tool's answer, go to the AI service. The Find screen works without internet.

## Run it

1. Open the project in Android Studio (Android 8 or newer, JDK 17).
2. Create a site key at https://plan.tensorpass.app/sites and add it to `local.properties`:
   ```
   tensorpass.siteKey=tpk_...
   ```
   Without a key, Ask shows the answer from the app's own rules.
3. Press Run. Tests: `sh gradlew testDebugUnitTest`

## Good to know

- The rules are general laboratory guidance, not a maker's data. Always check the maker's chemical compatibility chart.
- Tested on an Android 16 emulator, not yet on a real phone.
- Built with help from Claude Opus 5.6 (Anthropic).
- This is an independent demo, not a TensorPass product.
