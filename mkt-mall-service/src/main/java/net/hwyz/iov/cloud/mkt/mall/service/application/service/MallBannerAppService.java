package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallBannerCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTargetCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.BannerTargetType;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallBannerRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallTopicRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 商城广告轮播图应用服务。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallBannerAppService {

    private final MallBannerRepository bannerRepository;
    private final MallProductRepository productRepository;
    private final MallTopicRepository topicRepository;
    private final MallMediaValidator mediaValidator;
    private final Clock mallClock;

    /**
     * 管理端轮播图列表
     *
     * @return 轮播图列表
     */
    public List<MallBannerView> list() {
        return bannerRepository.findAll().stream()
                .map(MallViewAssembler::toBannerView)
                .collect(Collectors.toList());
    }

    /**
     * 手机端有效轮播图
     *
     * @return 轮播图列表
     */
    public List<MallBannerView> mobileList() {
        return bannerRepository.findVisible(Instant.now(mallClock)).stream()
                .map(MallViewAssembler::toBannerView)
                .collect(Collectors.toList());
    }

    /**
     * 新增轮播图
     *
     * @param cmd 命令
     * @return 轮播图视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallBannerView create(MallBannerCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        Instant now = Instant.now(mallClock);
        MallBanner banner = build(MallIdGenerator.bannerId(), cmd, operator, now);
        bannerRepository.insert(banner);
        log.info("商城轮播图创建成功: bannerId={}, operator={}", banner.getBannerId(), operator);
        return MallViewAssembler.toBannerView(banner);
    }

    /**
     * 修改轮播图
     *
     * @param bannerId 轮播图标识
     * @param cmd      命令
     * @return 轮播图视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallBannerView update(String bannerId, MallBannerCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(bannerId, "轮播图标识", 64);
        bannerRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "轮播图不存在: " + id));
        Instant now = Instant.now(mallClock);
        MallBanner banner = build(id, cmd, operator, now);
        if (bannerRepository.update(banner) == 0) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "轮播图不存在: " + id);
        }
        log.info("商城轮播图修改成功: bannerId={}, operator={}", id, operator);
        return MallViewAssembler.toBannerView(banner);
    }

    private MallBanner build(String bannerId, MallBannerCmd cmd, String operator, Instant now) {
        String title = MallGuard.requireText(cmd.getTitle(), "轮播图标题", 255);
        MallImageCommand image = cmd.getImage();
        if (image == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "轮播图主图不能为空");
        }
        mediaValidator.validateImage(image.getUrl(), image.getWidth(), image.getHeight(),
                image.getMime(), image.getSize(), "轮播图主图");
        MallTargetCommand target = cmd.getTarget();
        if (target == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "轮播图跳转目标不能为空");
        }
        BannerTargetType type = parseTargetType(target.getType());
        mediaValidator.validateTarget(type, target.getRefId(), target.getUrl(),
                target.getRouteCode(), target.getParams());
        validateTargetReference(type, target.getRefId());
        MallGuard.validateTimeRange(cmd.getStartAt(), cmd.getEndAt());
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        ContentStatus status = parseStatus(cmd.getStatus());
        return MallBanner.builder()
                .bannerId(bannerId)
                .title(title)
                .imageUrl(trim(image.getUrl()))
                .imageWidth(image.getWidth())
                .imageHeight(image.getHeight())
                .imageMime(trim(image.getMime()).toLowerCase(Locale.ROOT))
                .imageSize(image.getSize())
                .targetType(type)
                .targetRefId(MallGuard.optionalText(target.getRefId(), "跳转目标", 64))
                .targetUrl(MallGuard.optionalText(target.getUrl(), "H5 地址", 1024))
                .targetRouteCode(MallGuard.optionalText(target.getRouteCode(), "NATIVE 路由编码", 128))
                .targetParams(MallGuard.optionalText(target.getParams(), "NATIVE 参数", 2048))
                .sortNo(sortNo)
                .status(status)
                .startAt(cmd.getStartAt())
                .endAt(cmd.getEndAt())
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }

    private void validateTargetReference(BannerTargetType type, String refId) {
        if (type == BannerTargetType.PRODUCT) {
            String id = MallGuard.requireText(refId, "商品标识", 64);
            productRepository.findById(id).orElseThrow(() -> new MallException(
                    MallErrorCode.MALL_CONTENT_NOT_FOUND, "跳转目标商品不存在: " + id));
        } else if (type == BannerTargetType.TOPIC) {
            String id = MallGuard.requireText(refId, "专题标识", 64);
            topicRepository.findById(id).orElseThrow(() -> new MallException(
                    MallErrorCode.MALL_CONTENT_NOT_FOUND, "跳转目标专题不存在: " + id));
        }
    }

    private BannerTargetType parseTargetType(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "跳转类型不能为空");
        }
        try {
            return BannerTargetType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "跳转类型仅允许 PRODUCT / TOPIC / H5 / NATIVE");
        }
    }

    private ContentStatus parseStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return ContentStatus.ENABLED;
        }
        try {
            return ContentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "轮播图状态仅允许 ENABLED / DISABLED");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
