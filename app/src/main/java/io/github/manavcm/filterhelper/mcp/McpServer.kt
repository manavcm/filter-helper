package io.github.manavcm.filterhelper.mcp

import io.github.manavcm.filterhelper.filter.Advice
import io.github.manavcm.filterhelper.filter.FilterAdvisor
import io.github.manavcm.filterhelper.filter.Liquid
import io.github.manavcm.filterhelper.filter.Membrane
import io.github.manavcm.filterhelper.filter.Purpose
import io.github.manavcm.filterhelper.filter.Sample
import org.json.JSONArray
import org.json.JSONObject

/**
 * A small MCP server that runs inside the app. The AI chat asks it which filter
 * to use, and it answers with the same rules as the Find screen. There is no
 * web server and no port: AskBridge hands the messages over.
 */
object McpServer {
    private const val PROTOCOL = "2025-06-18"

    /** HTTP status and body for one JSON-RPC message. */
    data class Answer(val status: Int, val body: String)

    fun answer(message: String): Answer {
        val request = try {
            JSONObject(message)
        } catch (e: Exception) {
            return Answer(400, error(JSONObject.NULL, -32700, "This is not JSON.").toString())
        }
        if (!request.has("id")) return Answer(202, "")          // a notification wants no answer
        val id = request.get("id")
        val params = request.optJSONObject("params") ?: JSONObject()
        val reply = when (request.optString("method")) {
            "initialize" -> result(id, initialize(params))
            "ping" -> result(id, JSONObject())
            "tools/list" -> result(id, JSONObject().put("tools", tools()))
            "tools/call" -> call(id, params)
            else -> error(id, -32601, "This server does not know ${request.optString("method")}.")
        }
        return Answer(200, reply.toString())
    }

    private fun initialize(params: JSONObject) = JSONObject()
        .put("protocolVersion", params.optString("protocolVersion").ifEmpty { PROTOCOL })
        .put("capabilities", JSONObject().put("tools", JSONObject()))
        .put("serverInfo", JSONObject().put("name", "filter-helper").put("version", "1.0"))
        .put("instructions", "Use recommend_filter before you name a filter. Do not guess chemical compatibility.")

    private fun tools() = JSONArray()
        .put(tool("recommend_filter", "Recommend a laboratory filter for a sample: membrane, pore size and filter size, with reasons.",
            JSONObject()
                .put("liquid", choices("The liquid the sample is in.", Liquid.entries.map { it.name }))
                .put("purpose", choices("What the sample is filtered for.", Purpose.entries.map { it.name }))
                .put("volume_ml", JSONObject().put("type", "number").put("minimum", 0).put("description", "Volume in millilitres."))
                .put("protein", JSONObject().put("type", "boolean").put("description", "True when protein must stay in the sample."))
                .put("cloudy", JSONObject().put("type", "boolean").put("description", "True when particles can be seen.")),
            listOf("liquid", "purpose")))
        .put(tool("check_compatibility", "Say whether one membrane stands one liquid.",
            JSONObject()
                .put("membrane", choices("The membrane.", Membrane.entries.map { it.name }))
                .put("liquid", choices("The liquid.", Liquid.entries.map { it.name })),
            listOf("membrane", "liquid")))

    private fun call(id: Any, params: JSONObject): JSONObject {
        val args = params.optJSONObject("arguments") ?: JSONObject()
        return try {
            when (params.optString("name")) {
                "recommend_filter" -> result(id, text(describe(FilterAdvisor.advise(sample(args)))))
                "check_compatibility" -> {
                    val membrane = pick<Membrane>(args, "membrane")
                    val liquid = pick<Liquid>(args, "liquid")
                    result(id, text("${membrane.label} with ${liquid.label}: ${membrane.fit(liquid).name.lowercase()}. ${membrane.about}"))
                }
                else -> error(id, -32602, "There is no tool ${params.optString("name")}.")
            }
        } catch (e: IllegalArgumentException) {
            // The model reads this and can ask again with a right value.
            result(id, text(e.message ?: "Wrong value.").put("isError", true))
        }
    }

    private fun sample(args: JSONObject): Sample {
        val volume = args.optDouble("volume_ml", 5.0)
        require(volume >= 0) { "volume_ml cannot be below 0." }
        return Sample(pick(args, "liquid"), pick(args, "purpose"), volume.toInt(), args.optBoolean("protein"), args.optBoolean("cloudy"))
    }

    private inline fun <reified E : Enum<E>> pick(args: JSONObject, name: String): E {
        val value = args.optString(name)
        return enumValues<E>().firstOrNull { it.name.equals(value, ignoreCase = true) }
            ?: throw IllegalArgumentException("$name must be one of ${enumValues<E>().joinToString { it.name }}.")
    }

    fun describe(advice: Advice): String = buildString {
        appendLine("Best: ${advice.best.membrane.label}, ${advice.sample.purpose.poreUm} µm, ${advice.size}.")
        advice.reasons.forEach { appendLine("- $it") }
        if (advice.others.isNotEmpty()) appendLine("Also possible: " + advice.others.joinToString { "${it.membrane.label} (${it.note.lowercase()})" })
        if (advice.avoid.isNotEmpty()) appendLine("Do not use: " + advice.avoid.joinToString { it.membrane.label })
        append("General guidance. Check the maker's chemical compatibility chart.")
    }

    private fun tool(name: String, about: String, properties: JSONObject, required: List<String>) = JSONObject()
        .put("name", name).put("description", about)
        .put("inputSchema", JSONObject().put("type", "object").put("properties", properties).put("required", JSONArray(required)))
        .put("annotations", JSONObject().put("readOnlyHint", true))

    private fun choices(about: String, values: List<String>) =
        JSONObject().put("type", "string").put("enum", JSONArray(values)).put("description", about)

    private fun text(value: String) = JSONObject().put("content", JSONArray().put(JSONObject().put("type", "text").put("text", value)))

    private fun result(id: Any, value: JSONObject) = JSONObject().put("jsonrpc", "2.0").put("id", id).put("result", value)

    private fun error(id: Any, code: Int, message: String) =
        JSONObject().put("jsonrpc", "2.0").put("id", id).put("error", JSONObject().put("code", code).put("message", message))
}
