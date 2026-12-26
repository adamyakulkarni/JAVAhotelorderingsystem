package com.tablemate.util;

import com.tablemate.exception.InvalidInputException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java JSON parser and serializer using String handling (Unit 3):
 * length(), charAt(), substring(), indexOf(), StringBuilder, and Character wrapper checks.
 */
public final class SimpleJson {
    private final String src;
    private int pos;

    private SimpleJson(String src) {
        this.src = new String(src != null ? src : "");
        this.pos = 0;
    }

    public static Map<String, Object> parseObject(String json) throws InvalidInputException {
        if (json == null || json.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }
        SimpleJson parser = new SimpleJson(json);
        Object val = parser.parseValue();
        if (!(val instanceof Map)) {
            throw new InvalidInputException("Expected a JSON object body.");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) val;
        return map;
    }

    private void skipWhitespace() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
            pos++;
        }
    }

    private Object parseValue() throws InvalidInputException {
        skipWhitespace();
        if (pos >= src.length()) {
            throw new InvalidInputException("Unexpected end of JSON input.");
        }
        char ch = src.charAt(pos);
        if (ch == '{') return parseObj();
        if (ch == '[') return parseArr();
        if (ch == '"') return parseStr();
        if (ch == 't' && src.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (ch == 'f' && src.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        if (ch == 'n' && src.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        return parseNum();
    }

    private Map<String, Object> parseObj() throws InvalidInputException {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++; // '{'
        skipWhitespace();
        if (pos < src.length() && src.charAt(pos) == '}') {
            pos++;
            return map;
        }
        while (pos < src.length()) {
            skipWhitespace();
            String key = parseStr();
            skipWhitespace();
            if (pos >= src.length() || src.charAt(pos) != ':') {
                throw new InvalidInputException("Malformed JSON object: expected ':'");
            }
            pos++;
            Object value = parseValue();
            map.put(key, value);
            skipWhitespace();
            if (pos < src.length() && src.charAt(pos) == ',') {
                pos++;
            } else if (pos < src.length() && src.charAt(pos) == '}') {
                pos++;
                return map;
            } else {
                throw new InvalidInputException("Malformed JSON object: expected ',' or '}'");
            }
        }
        throw new InvalidInputException("Unterminated JSON object.");
    }

    private List<Object> parseArr() throws InvalidInputException {
        List<Object> list = new ArrayList<>();
        pos++; // '['
        skipWhitespace();
        if (pos < src.length() && src.charAt(pos) == ']') {
            pos++;
            return list;
        }
        while (pos < src.length()) {
            list.add(parseValue());
            skipWhitespace();
            if (pos < src.length() && src.charAt(pos) == ',') {
                pos++;
            } else if (pos < src.length() && src.charAt(pos) == ']') {
                pos++;
                return list;
            } else {
                throw new InvalidInputException("Malformed JSON array.");
            }
        }
        throw new InvalidInputException("Unterminated JSON array.");
    }

    private String parseStr() throws InvalidInputException {
        if (pos >= src.length() || src.charAt(pos) != '"') {
            throw new InvalidInputException("Expected string opening quote.");
        }
        pos++;
        StringBuilder sb = new StringBuilder();
        while (pos < src.length()) {
            char c = src.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && pos < src.length()) {
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 <= src.length()) {
                            String hex = src.substring(pos, pos + 4);
                            sb.append((char) Integer.parseInt(hex, 16));
                            pos += 4;
                        }
                        break;
                    default: sb.append(esc);
                }
            } else {
                sb.append(c);
            }
        }
        throw new InvalidInputException("Unterminated JSON string.");
    }

    private Number parseNum() throws InvalidInputException {
        int start = pos;
        if (pos < src.length() && src.charAt(pos) == '-') pos++;
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (Character.isDigit(c) || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                pos++;
            } else {
                break;
            }
        }
        String numStr = src.substring(start, pos);
        try {
            if (numStr.indexOf('.') >= 0 || numStr.indexOf('e') >= 0 || numStr.indexOf('E') >= 0) {
                return Double.valueOf(numStr);
            }
            long lv = Long.parseLong(numStr);
            if (lv >= Integer.MIN_VALUE && lv <= Integer.MAX_VALUE) {
                return Integer.valueOf((int) lv);
            }
            return Long.valueOf(lv);
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Invalid numeric value in JSON: " + numStr);
        }
    }

    public static String stringify(Object value) {
        StringBuilder sb = new StringBuilder();
        writeJson(value, sb);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void writeJson(Object val, StringBuilder sb) {
        if (val == null) {
            sb.append("null");
        } else if (val instanceof Boolean || val instanceof Number) {
            sb.append(val.toString());
        } else if (val instanceof String) {
            writeEscaped((String) val, sb);
        } else if (val instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> entry : ((Map<String, Object>) val).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                writeEscaped(String.valueOf(entry.getKey()), sb);
                sb.append(':');
                writeJson(entry.getValue(), sb);
            }
            sb.append('}');
        } else if (val instanceof List) {
            sb.append('[');
            boolean first = true;
            for (Object item : (List<Object>) val) {
                if (!first) sb.append(',');
                first = false;
                writeJson(item, sb);
            }
            sb.append(']');
        } else {
            writeEscaped(String.valueOf(val), sb);
        }
    }

    private static void writeEscaped(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}
