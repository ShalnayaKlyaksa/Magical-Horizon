package ru.magical_horizon.common.aspect;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.ArrayList;
import java.util.List;

final class AspectDefinitionJson {
    private AspectDefinitionJson() {
    }

    static AspectDefinition parse(ResourceLocation id, JsonElement source) {
        JsonObject json = GsonHelper.convertToJsonObject(source, id.toString());
        int color = parseColor(id, json.get("color"));
        ResourceLocation icon = json.has("icon")
                ? parseId(GsonHelper.getAsString(json, "icon"), "icon of " + id)
                : ResourceLocation.fromNamespaceAndPath(
                        id.getNamespace(),
                        "textures/aspect/" + id.getPath() + ".png"
                );

        List<ResourceLocation> components = new ArrayList<>(2);
        if (json.has("components")) {
            JsonArray values = GsonHelper.getAsJsonArray(json, "components");
            values.forEach(value -> components.add(parseId(
                    GsonHelper.convertToString(value, "component of " + id),
                    "component of " + id
            )));
        }

        try {
            return new AspectDefinition(id, color, icon, components);
        } catch (IllegalArgumentException exception) {
            throw new JsonParseException("Invalid aspect " + id + ": " + exception.getMessage(), exception);
        }
    }

    private static int parseColor(ResourceLocation id, JsonElement value) {
        if (value == null || value.isJsonNull()) {
            throw new JsonParseException("Missing color for aspect " + id);
        }

        try {
            int color;
            if (value.getAsJsonPrimitive().isNumber()) {
                color = value.getAsInt();
            } else {
                String text = value.getAsString().trim();
                if (text.startsWith("#")) {
                    text = text.substring(1);
                } else if (text.startsWith("0x") || text.startsWith("0X")) {
                    text = text.substring(2);
                }
                color = Integer.parseInt(text, 16);
            }

            if (color < 0 || color > 0xFFFFFF) {
                throw new NumberFormatException("outside 24-bit RGB range");
            }
            return color;
        } catch (RuntimeException exception) {
            throw new JsonParseException("Invalid color for aspect " + id + ": " + value, exception);
        }
    }

    private static ResourceLocation parseId(String value, String description) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) {
            throw new JsonParseException("Invalid resource location for " + description + ": " + value);
        }
        return id;
    }
}
