package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 受控 JSON 解析（NATIVE 目标参数）。
 *
 * @author hwyz_leo
 */
public final class MallJson {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private MallJson() {
    }

    /**
     * 解析 JSON 对象为字符串映射
     *
     * @param json  JSON 文本
     * @param field 字段名
     * @return 键值映射
     */
    @SuppressWarnings("unchecked")
    public static Map<String, String> readStringMap(String json, String field) {
        if (json == null || json.trim().isEmpty()) {
            return Map.of();
        }
        try {
            Object parsed = OBJECT_MAPPER.readValue(json, Object.class);
            if (!(parsed instanceof Map)) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 必须是 JSON 对象");
            }
            Map<String, String> result = new LinkedHashMap<>();
            ((Map<Object, Object>) parsed).forEach((key, value) -> {
                if (!(key instanceof String) || value == null || !(value instanceof String
                        || value instanceof Number || value instanceof Boolean)) {
                    throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                            field + " 仅允许字符串、数字或布尔值");
                }
                result.put((String) key, String.valueOf(value));
            });
            return result;
        } catch (JsonProcessingException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不是合法 JSON", exception);
        }
    }
}
