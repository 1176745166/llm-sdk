package com.wzh.model.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author wzh
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class XmlUtil {

    private static final XmlMapper XML_MAPPER;

    static {
        XML_MAPPER = new XmlMapper();
        XML_MAPPER.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        XML_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
        XML_MAPPER.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
    }

    public static <T> String toXml(T obj){
        try {
            getXmlMapper().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("to xml error", e);
        }
        return null;
    }

    public static String toFormatXml(Object o) {
        try {
            if (o == null) {
                return "";
            }
            return getXmlMapper().writerWithDefaultPrettyPrinter().writeValueAsString(o);
        } catch (JsonProcessingException e) {
            log.error("write to json string error: {}", o, (Throwable) e);
            return null;
        }
    }

    public static <T> T toObject(String xml, Class<T> clazz){
        try {
            return getXmlMapper().readValue(xml, clazz);
        } catch (JsonProcessingException e) {
            log.error("from xml error, clazz:{} xml: {}", clazz.getName(), xml, e);
        }
        return null;
    }

    public static <T> T toObject(String xml, TypeReference<T> typeReference){
        try {
            return getXmlMapper().readValue(xml, typeReference);
        } catch (JsonProcessingException e) {
            log.error("from xml error, clazz: {} xml: {}", typeReference.getType().getTypeName(), xml, e);
        }
        return null;
    }

    public static XmlMapper getXmlMapper(){
        return XML_MAPPER;
    }

}
