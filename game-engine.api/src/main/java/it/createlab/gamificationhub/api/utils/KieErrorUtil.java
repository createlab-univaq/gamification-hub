package it.createlab.gamificationhub.api.utils;

import org.apache.commons.lang3.StringUtils;
import org.drools.drl.parser.MessageImpl;
import org.kie.api.builder.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class KieErrorUtil {

    private static final int MAX_MESSAGE_LENGTH = 200;

    private static final String GENERATED_SOURCE_PREFIX = "Java source of ";

    private static final Pattern STACK_TRACE_START = Pattern.compile("(Problem stacktrace|Stack trace)\\s*:");

    private KieErrorUtil() {}

    public static Map<String, Message> parseErrors(Map<String, Message> logs) {
        Map<String, Message> parsedErrors = new HashMap<>();
        logs.forEach((key, message) -> {
            if (!isGeneratedSource(message)) {
                parsedErrors.put(key, withoutStackTrace(message));
            }
        });
        if (parsedErrors.isEmpty()) {
            logs.forEach((key, message) -> parsedErrors.put(key, withoutStackTrace(message)));
        }
        return parsedErrors;
    }

    private static boolean isGeneratedSource(Message message) {
        return message.getText().startsWith(GENERATED_SOURCE_PREFIX);
    }

    private static Message withoutStackTrace(Message message) {
        String text = message.getText();
        if (text.length() <= MAX_MESSAGE_LENGTH) {
            return message;
        }
        String readable = STACK_TRACE_START.split(text, 2)[0].strip();
        return new MessageImpl(message.getId(), message.getLevel(), message.getPath(),
                StringUtils.abbreviate(readable, MAX_MESSAGE_LENGTH));
    }

}
