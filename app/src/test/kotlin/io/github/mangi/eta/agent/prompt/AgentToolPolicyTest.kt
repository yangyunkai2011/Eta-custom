package io.github.mangi.eta.agent.prompt

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentToolPolicyTest {
    private fun regularTool(name: String): JSONObject = JSONObject()
        .put("type", "function")
        .put("function", JSONObject().put("name", name).put("description", "d"))

    private fun deviceInfoTool(): JSONObject = JSONObject()
        .put("type", "function")
        .put(
            "function",
            JSONObject()
                .put("name", "device_info")
                .put("description", "d")
                .put(
                    "parameters",
                    JSONObject()
                        .put("type", "object")
                        .put(
                            "properties",
                            JSONObject().put(
                                "target",
                                JSONObject()
                                    .put("type", "string")
                                    .put("enum", JSONArray(listOf("status", "network"))),
                            ),
                        ),
                ),
        )

    @Test
    fun whitelistKeepsOnlyAllowedRegularTools() {
        val tools = JSONArray().put(regularTool("observe_screen")).put(regularTool("terminal"))
        val policy = AgentToolPolicy(mode = ToolPolicyMode.ALLOW_LIST, allowedTools = setOf("observe_screen"))
        val filtered = policy.filterTools(tools)
        assertEquals(1, filtered.length())
        assertEquals("observe_screen", filtered.getJSONObject(0).getJSONObject("function").getString("name"))

        assertTrue(policy.allows("observe_screen"))
        assertFalse(policy.allows("terminal"))
    }

    @Test
    fun whitelistFiltersConsolidatedToolMembers() {
        val tools = JSONArray().put(deviceInfoTool()).put(regularTool("observe_screen"))
        val policy = AgentToolPolicy(mode = ToolPolicyMode.ALLOW_LIST, allowedTools = setOf("device_status"))
        val filtered = policy.filterTools(tools)
        assertEquals(1, filtered.length())
        val enum = filtered.getJSONObject(0)
            .getJSONObject("function")
            .getJSONObject("parameters")
            .getJSONObject("properties")
            .getJSONObject("target")
            .getJSONArray("enum")
        assertEquals(listOf("status"), (0 until enum.length()).map(enum::getString))
    }

    @Test
    fun emptyWhitelistDropsEveryTool() {
        val policy = AgentToolPolicy(mode = ToolPolicyMode.ALLOW_LIST, allowedTools = emptySet())
        val tools = JSONArray().put(regularTool("observe_screen")).put(deviceInfoTool())
        assertEquals(0, policy.filterTools(tools).length())
    }

    @Test
    fun allowAllLeavesCatalogUntouched() {
        val policy = AgentToolPolicy()
        val tools = JSONArray().put(regularTool("observe_screen")).put(deviceInfoTool())
        assertEquals(tools.length(), policy.filterTools(tools).length())
        assertTrue(policy.allows("anything"))
    }
}
