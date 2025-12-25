package com.wzh.model.utils;

import lombok.NoArgsConstructor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author wzh
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class CodeUtil {


    private static final Pattern DESERIALIZED_CONTENT_PATTERN = Pattern.compile("(?i)```(xml|json)\\n?([\\s\\S]*?)```");

    /**
     * extract xml or json content
     *
     * @param content content
     * @param type xml or json
     * @return java.lang.String
     */
    public static String deserializedContentExtraction(String content, String type) {
        Matcher matcher = DESERIALIZED_CONTENT_PATTERN.matcher(content);
        while (matcher.find()){
            // Extract 'XML' or 'JSON'
            String language = matcher.group(1);
            if (type.equalsIgnoreCase(language)) {
                return matcher.group(2);
            }
        }
        return content;
    }
}
