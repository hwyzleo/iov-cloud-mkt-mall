package net.hwyz.iov.cloud.mkt.mall.service.common.util;

import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 商城应用层通用校验。
 *
 * @author hwyz_leo
 */
public final class MallGuard {

    private MallGuard() {
    }

    /**
     * 校验并返回管理端操作人
     *
     * @param operator 操作人
     * @return 去空白后的操作人
     */
    public static String requireOperator(String operator) {
        if (!StringUtils.hasText(operator)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "无法从安全上下文识别操作人");
        }
        return operator.trim();
    }

    /**
     * 校验并返回登录账号（CIAM）
     *
     * @param accountId 账号标识
     * @return 去空白后的账号
     */
    public static String requireAccountId(String accountId) {
        if (!StringUtils.hasText(accountId)) {
            throw new MallException(MallErrorCode.MALL_UNAUTHENTICATED, "购物车与订单操作需要登录");
        }
        return accountId.trim();
    }

    /**
     * 校验必填文本与最大长度
     *
     * @param value     文本
     * @param field     字段名
     * @param maxLength 最大长度
     * @return 去空白后的文本
     */
    public static String requireText(String value, String field, int maxLength) {
        if (!StringUtils.hasText(value)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 长度不得超过 " + maxLength);
        }
        return trimmed;
    }

    /**
     * 校验可选文本长度
     *
     * @param value     文本
     * @param field     字段名
     * @param maxLength 最大长度
     * @return 去空白后的文本（空值返回 null）
     */
    public static String optionalText(String value, String field, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 长度不得超过 " + maxLength);
        }
        return trimmed;
    }

    /**
     * 校验正整数
     *
     * @param value 数值
     * @param field 字段名
     * @return 数值
     */
    public static int requirePositive(Integer value, String field) {
        if (value == null || value <= 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 必须为正整数");
        }
        return value;
    }

    /**
     * 校验非负整数
     *
     * @param value        数值
     * @param field        字段名
     * @param defaultValue 缺省值
     * @return 数值
     */
    public static int nonNegative(Integer value, String field, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        if (value < 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不能为负数");
        }
        return value;
    }

    /**
     * 校验金额（分）
     *
     * @param value        金额
     * @param field        字段名
     * @param allowNull    是否允许为空
     * @return 金额
     */
    public static Long requireAmount(Long value, String field, boolean allowNull) {
        if (value == null) {
            if (allowNull) {
                return null;
            }
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不能为空");
        }
        if (value < 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不能为负数");
        }
        return value;
    }

    /**
     * 校验乐观锁版本
     *
     * @param lockVersion 版本
     * @return 版本
     */
    public static int requireLockVersion(Integer lockVersion) {
        if (lockVersion == null || lockVersion < 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "lockVersion 不能为空");
        }
        return lockVersion;
    }

    /**
     * 校验时间范围
     *
     * @param startAt 生效时间
     * @param endAt   失效时间
     */
    public static void validateTimeRange(Instant startAt, Instant endAt) {
        if (startAt != null && endAt != null && !endAt.isAfter(startAt)) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "失效时间必须晚于生效时间");
        }
    }

    /**
     * 校验翻页参数（page 从 0 开始）
     *
     * @param page        页码
     * @param size        页大小
     * @param defaultSize 默认页大小
     * @param maxSize     最大页大小
     * @return 归一化后的 [page, size]
     */
    public static int[] requirePage(Integer page, Integer size, int defaultSize, int maxSize) {
        int normalizedPage = page == null ? 0 : page;
        if (normalizedPage < 0) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "page 不能为负数");
        }
        int normalizedSize = size == null ? defaultSize : size;
        if (normalizedSize <= 0 || normalizedSize > maxSize) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "size 必须在 1 到 " + maxSize + " 之间");
        }
        return new int[]{normalizedPage, normalizedSize};
    }

    /**
     * 去重并校验非空集合
     *
     * @param values 集合
     * @param field  字段名
     * @param max    最大数量
     * @return 去重后的稳定顺序集合
     */
    public static Set<String> requireDistinctIds(Collection<String> values, String field, int max) {
        if (values == null || values.isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, field + " 不能为空");
        }
        Set<String> result = new LinkedHashSet<>();
        for (String value : values) {
            String trimmed = requireText(value, field, 64);
            result.add(trimmed);
        }
        if (result.size() > max) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    field + " 数量不得超过 " + max);
        }
        return result;
    }

    /**
     * 保持请求顺序的不可变列表
     *
     * @param values 集合
     * @param <T>    类型
     * @return 列表
     */
    public static <T> List<T> immutable(List<T> values) {
        return values == null ? List.of() : List.copyOf(values);
    }
}
