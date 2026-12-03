package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallChannelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 商城频道应用服务。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallChannelAppService {

    private static final Pattern CHANNEL_CODE = Pattern.compile("^[A-Z][A-Z0-9_]{0,31}$");

    private final MallChannelRepository channelRepository;
    private final Clock mallClock;

    /**
     * 管理端频道列表
     *
     * @return 频道列表
     */
    public List<MallChannelView> list() {
        return channelRepository.findAll().stream()
                .map(MallViewAssembler::toChannelView)
                .collect(Collectors.toList());
    }

    /**
     * 手机端已启用频道
     *
     * @return 频道列表
     */
    public List<MallChannelView> mobileList() {
        return channelRepository.findEnabled().stream()
                .map(MallViewAssembler::toChannelView)
                .collect(Collectors.toList());
    }

    /**
     * 新增频道（编码创建后不可变）
     *
     * @param cmd 命令
     * @return 频道视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallChannelView create(MallChannelCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String channelCode = MallGuard.requireText(cmd.getChannelCode(), "频道编码", 32);
        if (!CHANNEL_CODE.matcher(channelCode).matches()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "频道编码必须以大写字母开头，仅允许大写字母、数字与下划线");
        }
        if (channelRepository.findByCode(channelCode).isPresent()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "频道编码已存在: " + channelCode);
        }
        String name = MallGuard.requireText(cmd.getName(), "频道名称", 64);
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        ContentStatus status = parseStatus(cmd.getStatus());
        Instant now = Instant.now(mallClock);
        MallChannel channel = MallChannel.create(channelCode, name, sortNo, status, operator, now);
        channelRepository.insert(channel);
        log.info("商城频道创建成功: channelCode={}, operator={}", channelCode, operator);
        return MallViewAssembler.toChannelView(channel);
    }

    /**
     * 修改频道（编码不可变）
     *
     * @param channelCode 频道编码
     * @param cmd         命令
     * @return 频道视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallChannelView update(String channelCode, MallChannelCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String code = MallGuard.requireText(channelCode, "频道编码", 32);
        MallChannel existing = channelRepository.findByCode(code)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "频道不存在: " + code));
        String name = MallGuard.requireText(cmd.getName(), "频道名称", 64);
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", existing.getSortNo());
        ContentStatus status = cmd.getStatus() == null ? existing.getStatus() : parseStatus(cmd.getStatus());
        Instant now = Instant.now(mallClock);
        MallChannel updated = existing.updated(name, sortNo, status, operator, now);
        if (channelRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "频道不存在: " + code);
        }
        log.info("商城频道修改成功: channelCode={}, operator={}", code, operator);
        return MallViewAssembler.toChannelView(updated);
    }

    private ContentStatus parseStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return ContentStatus.ENABLED;
        }
        try {
            return ContentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "频道状态仅允许 ENABLED / DISABLED");
        }
    }
}
