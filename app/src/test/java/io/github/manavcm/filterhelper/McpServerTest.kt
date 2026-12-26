package io.github.manavcm.filterhelper

import io.github.manavcm.filterhelper.mcp.McpServer
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class McpServerTest {
    private fun ask(method: String, params: String = "{}") = JSONObject(McpServer.answer("""{"jsonrpc":"2.0","id":7,"method":"$method","params":$params}""").body)
    private fun call(name: String, args: String) = ask("tools/call", """{"name":"$name","arguments":$args}""")
    private fun JSONObject.text() = getJSONObject("result").getJSONArray("content").getJSONObject(0).getString("text")

    @Test fun `it introduces itself and lists its tools`() {
        assertEquals("2025-03-26", ask("initialize", """{"protocolVersion":"2025-03-26"}""").getJSONObject("result").getString("protocolVersion"))
        val tools = ask("tools/list").getJSONObject("result").getJSONArray("tools")
        assertEquals(listOf("recommend_filter", "check_compatibility"), (0 until tools.length()).map { tools.getJSONObject(it).getString("name") })
    }

    @Test fun `it recommends a filter`() {
        val said = call("recommend_filter", """{"liquid":"water","purpose":"STERILE","volume_ml":50,"protein":true}""").text()
        assertTrue(said, said.startsWith("Best: PES, 0.22 µm, 25 mm syringe filter."))
    }

    @Test fun `a wrong value comes back as words the model can use`() {
        val reply = call("recommend_filter", """{"liquid":"honey","purpose":"HPLC"}""")
        assertTrue(reply.getJSONObject("result").getBoolean("isError"))
        assertTrue(reply.text().contains("ACETONITRILE"))
    }

    @Test fun `notifications, bad JSON and unknown methods`() {
        assertEquals(202, McpServer.answer("""{"jsonrpc":"2.0","method":"notifications/initialized"}""").status)
        assertEquals(400, McpServer.answer("hello").status)
        assertEquals(-32601, ask("resources/list").getJSONObject("error").getInt("code"))
    }
}
