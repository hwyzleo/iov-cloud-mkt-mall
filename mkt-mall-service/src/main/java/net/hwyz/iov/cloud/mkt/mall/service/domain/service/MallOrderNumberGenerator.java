package net.hwyz.iov.cloud.mkt.mall.service.domain.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 订单号生成器。
 * <p>
 * MKT-MALL-DSN-CR-001 §8：格式为 {@code MO} + 14 位服务端时间戳（yyyyMMddHHmmss，UTC）
 * + 6 位随机数字；数据库唯一索引兜底，冲突时重新生成尾号重试。
 *
 * @author hwyz_leo
 */
public class MallOrderNumberGenerator {

    private static final String PREFIX = "MO";

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT).withZone(ZoneOffset.UTC);

    private static final int RANDOM_BOUND = 1_000_000;

    private final SecureRandom random;

    public MallOrderNumberGenerator() {
        this(new SecureRandom());
    }

    public MallOrderNumberGenerator(SecureRandom random) {
        this.random = random;
    }

    /**
     * 生成订单号
     *
     * @param now 服务端 UTC 时间
     * @return 订单号
     */
    public String generate(Instant now) {
        int suffix = random.nextInt(RANDOM_BOUND);
        return PREFIX + TIMESTAMP.format(now) + String.format(Locale.ROOT, "%06d", suffix);
    }
}
