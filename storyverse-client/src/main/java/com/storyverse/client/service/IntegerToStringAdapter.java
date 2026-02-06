package com.storyverse.client.service;

import com.google.gson.*;
import java.lang.reflect.Type;

/**
 * Custom Gson adapter to convert numeric IDs to clean string format
 * Prevents "1.0" from appearing when backend sends integers
 */
public class IntegerToStringAdapter implements JsonDeserializer<String> {
    
    @Override
    public String deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) 
            throws JsonParseException {
        if (json.isJsonNull()) {
            return null;
        }
        
        if (json.isJsonPrimitive()) {
            JsonPrimitive primitive = json.getAsJsonPrimitive();
            
            if (primitive.isNumber()) {
                try {
                    Number number = primitive.getAsNumber();
                    if (number instanceof Double || number instanceof Float) {
                        return String.valueOf(number.intValue());
                    }
                    return number.toString();
                } catch (Exception e) {
                    return primitive.getAsString();
                }
            }
            
            return primitive.getAsString();
        }
        
        return json.getAsString();
    }
}
