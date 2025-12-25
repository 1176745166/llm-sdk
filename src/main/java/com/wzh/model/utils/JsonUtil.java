package com.wzh.model.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;

/**
 * @author wzh
 */
public class JsonUtil {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);

    private static final ObjectMapper mapper;

    static {
        mapper = new ObjectMapper();

        mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true);

        mapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);

        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

        mapper.configure(SerializationFeature.WRITE_ENUMS_USING_TO_STRING, true);

        mapper.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);

        mapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
    }

    public static ObjectMapper getMapper() {
        return mapper;
    }


    public static String toString(Object o) {
        try {
            if (o == null) {
                return "";
            }
            return getMapper().writeValueAsString(o);
        } catch (JsonProcessingException e) {
            logger.warn("write to json string error:" + o, (Throwable) e);
            return null;
        }
    }


    public static String toFormatJson(Object o) {
        try {
            if (o == null) {
                return "";
            }
            return getMapper().writerWithDefaultPrettyPrinter().writeValueAsString(o);
        } catch (JsonProcessingException e) {
            logger.warn("write to json string error:" + o, (Throwable) e);
            return null;
        }
    }


    public static <T> T toObject(String jsonString, Class<T> clazz) {
        try {
            return getMapper().readValue(jsonString, clazz);
        } catch (IOException e) {
            logger.warn("parse json string error:" + jsonString, (Throwable) e);
            return null;
        }
    }

    public static <T> T toObject(String json, TypeReference<T> valueTypeRef) {
        try {
            return getMapper().readValue(json, valueTypeRef);
        } catch (IOException e) {
            logger.warn("parse json string error:" + json, e);
            return null;
        }
    }


    public static <T> T toObject(JsonNode jsonNode, Class<T> clazz) {
        try {
            return getMapper().treeToValue(jsonNode, clazz);
        } catch (IOException e) {
            logger.warn("parse json string error:" + jsonNode, e);
            return null;
        }
    }

    public static JsonNode toJsonNode(String json) {
        try {
            return getMapper().readTree(json);
        } catch (JsonProcessingException e) {
            logger.warn("parse json string error:" + json, e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(Object o) {
        return toObject(toString(o), Map.class);
    }

    public static JsonNode objectToJsonNode(Object o) {
        return toJsonNode(toString(o));
    }

    public static JsonNode merge(JsonNode from, JsonNode to) {
        if (from == null) {
            return to;
        }
        if (from == to) {
            return from;
        }

        Iterator<Map.Entry<String, JsonNode>> iterator = from.fields();
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            if (to.has(entry.getKey()) && to.get(entry.getKey()) != null) {
                merge(entry.getValue(), to.get(entry.getKey()));
            } else {
                ((ObjectNode) to).put(entry.getKey(), entry.getValue());
            }
        }
        return to;
    }

    public static JsonNode mergeNode(JsonNode fromNode, JsonNode toNode) {
        return JsonUtil.mergeNode(fromNode, toNode, true);
    }

    public static JsonNode mergeNode(JsonNode fromNode, JsonNode toNode, boolean ignoreNull) {

        if (fromNode == null || toNode == null) {
            throw new IllegalArgumentException("fromNode and toNode can not be null.");
        }

        Iterator<String> fieldNames = fromNode.fieldNames();

        while (fieldNames.hasNext()) {

            String fieldName = fieldNames.next();
            JsonNode jsonNode = toNode.get(fieldName);

            if (jsonNode != null && jsonNode.isObject()) {

                if (fromNode.get(fieldName).isNull() && !ignoreNull) {
                    ((ObjectNode) toNode).replace(fieldName, null);
                } else {
                    mergeNode(fromNode.get(fieldName), jsonNode, ignoreNull);
                }
            } else {
                if (toNode instanceof ObjectNode) {
                    JsonNode value = fromNode.get(fieldName);

                    if (!value.isNull() || !ignoreNull) {

                        ((ObjectNode) toNode).replace(fieldName, value);
                    }
                }
            }
        }

        return toNode;
    }

}