package net.hwyz.iov.cloud.mkt.mall.service.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;

import java.time.Instant;

/**
 * 商城频道。
 *
 * @author hwyz_leo
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MallChannel {

    private String channelCode;

    private String name;

    private Integer sortNo;

    private ContentStatus status;

    private String createBy;

    private Instant createTime;

    private String modifyBy;

    private Instant modifyTime;

    /**
     * 新建频道
     *
     * @param channelCode 频道编码
     * @param name        名称
     * @param sortNo      排序
     * @param status      状态
     * @param operator    操作人
     * @param now         服务端时间
     * @return 频道
     */
    public static MallChannel create(String channelCode, String name, int sortNo, ContentStatus status,
                                     String operator, Instant now) {
        return MallChannel.builder()
                .channelCode(channelCode)
                .name(name)
                .sortNo(sortNo)
                .status(status)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }

    /**
     * 修改频道
     *
     * @param name     名称
     * @param sortNo   排序
     * @param status   状态
     * @param operator 操作人
     * @param now      服务端时间
     * @return 修改后的频道
     */
    public MallChannel updated(String name, int sortNo, ContentStatus status, String operator, Instant now) {
        return toBuilder()
                .name(name)
                .sortNo(sortNo)
                .status(status)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }
}
