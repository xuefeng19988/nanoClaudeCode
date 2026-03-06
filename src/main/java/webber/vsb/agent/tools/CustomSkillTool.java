package webber.vsb.agent.tools;

import webber.vsb.agent.skills.SkillDefinition;

import java.util.HashMap;
import java.util.Map;

public class CustomSkillTool implements Tool {
    private final SkillDefinition definition;
    private final Map<String, Object> inputSchema;

    public CustomSkillTool(SkillDefinition definition) {
        this.definition = definition;
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        Map<String, Object> properties = new HashMap<String, Object>();
        Map<String, Object> input = new HashMap<String, Object>();
        input.put("type", "string");
        properties.put("input", input);
        schema.put("properties", properties);
        this.inputSchema = schema;
    }

    @Override
    public String getName() {
        return definition.getName();
    }

    @Override
    public String getDescription() {
        return definition.getDescription();
    }

    @Override
    public Map<String, Object> getInputSchema() {
        return inputSchema;
    }

    @Override
    public String execute(Map<String, Object> input) {
        String template = definition.getTemplate();
        if (template == null) {
            template = "";
        }
        String value = null;
        if (input != null) {
            Object v = input.get("input");
            if (v != null) {
                value = String.valueOf(v);
            }
        }
        if (value == null || value.isEmpty()) {
            return template;
        }
        if (template.contains("{{input}}")) {
            return template.replace("{{input}}", value);
        }
        return template + "\n" + value;
    }
}
