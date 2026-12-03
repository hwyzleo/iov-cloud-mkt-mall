package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallTopicRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商品专题应用服务。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallTopicAppService {

    private static final int MAX_TOPIC_ITEMS = 100;

    private final MallTopicRepository topicRepository;
    private final MallProductRepository productRepository;
    private final MallMediaValidator mediaValidator;
    private final Clock mallClock;

    /**
     * 管理端专题列表
     *
     * @return 专题列表
     */
    public List<MallTopicView> list() {
        return topicRepository.findAll().stream()
                .map(topic -> MallViewAssembler.toTopicView(topic, topicRepository.findItems(topic.getTopicId())))
                .collect(Collectors.toList());
    }

    /**
     * 管理端专题详情（含条目）
     *
     * @param topicId 专题标识
     * @return 专题视图
     */
    public MallTopicView get(String topicId) {
        String id = MallGuard.requireText(topicId, "专题标识", 64);
        MallTopic topic = topicRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "专题不存在: " + id));
        return MallViewAssembler.toTopicView(topic, topicRepository.findItems(id));
    }

    /**
     * 手机端已启用专题列表
     *
     * @return 专题列表
     */
    public List<MallTopicView> mobileList() {
        return topicRepository.findEnabled().stream()
                .map(topic -> MallViewAssembler.toTopicView(topic, List.of()))
                .collect(Collectors.toList());
    }

    /**
     * 手机端专题详情（仅已上架商品，保持人工顺序）
     *
     * @param topicId 专题标识
     * @return 专题详情
     */
    public MallTopicDetailView mobileDetail(String topicId) {
        String id = MallGuard.requireText(topicId, "专题标识", 64);
        MallTopic topic = topicRepository.findById(id)
                .filter(item -> item.getStatus() == ContentStatus.ENABLED)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "专题不存在或不可见: " + id));
        List<MallTopicItem> items = topicRepository.findItems(id);
        List<String> productIds = items.stream().map(MallTopicItem::getProductId)
                .collect(Collectors.toList());
        Map<String, MallProduct> products = productRepository.findOnSaleByIds(productIds).stream()
                .collect(Collectors.toMap(MallProduct::getProductId, product -> product,
                        (left, right) -> left, LinkedHashMap::new));
        attachImages(products.values());
        List<MallProduct> ordered = new ArrayList<>();
        for (MallTopicItem item : items) {
            MallProduct product = products.get(item.getProductId());
            if (product != null) {
                ordered.add(product);
            }
        }
        return MallViewAssembler.toTopicDetailView(topic, ordered);
    }

    /**
     * 新增专题（含人工排序条目）
     *
     * @param cmd 命令
     * @return 专题视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallTopicView create(MallTopicCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        Instant now = Instant.now(mallClock);
        String topicId = MallIdGenerator.topicId();
        MallTopic topic = build(topicId, cmd, operator, now);
        List<MallTopicItem> items = buildItems(topicId, cmd.getItems());
        topicRepository.insert(topic);
        topicRepository.insertItems(items, operator, now);
        log.info("商城专题创建成功: topicId={}, items={}, operator={}", topicId, items.size(), operator);
        return MallViewAssembler.toTopicView(topic, items);
    }

    /**
     * 修改专题（全量替换条目）
     *
     * @param topicId 专题标识
     * @param cmd     命令
     * @return 专题视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallTopicView update(String topicId, MallTopicCmd cmd) {
        String operator = MallGuard.requireOperator(cmd.getOperator());
        String id = MallGuard.requireText(topicId, "专题标识", 64);
        topicRepository.findById(id)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND,
                        "专题不存在: " + id));
        Instant now = Instant.now(mallClock);
        MallTopic topic = build(id, cmd, operator, now);
        List<MallTopicItem> items = buildItems(id, cmd.getItems());
        if (topicRepository.update(topic) == 0) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "专题不存在: " + id);
        }
        topicRepository.deleteItems(id);
        topicRepository.insertItems(items, operator, now);
        log.info("商城专题修改成功: topicId={}, items={}, operator={}", id, items.size(), operator);
        return MallViewAssembler.toTopicView(topic, items);
    }

    private MallTopic build(String topicId, MallTopicCmd cmd, String operator, Instant now) {
        String name = MallGuard.requireText(cmd.getName(), "专题名称", 128);
        MallImageCommand image = cmd.getImage();
        if (image == null) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "专题图片不能为空");
        }
        mediaValidator.validateImage(image.getUrl(), image.getWidth(), image.getHeight(),
                image.getMime(), image.getSize(), "专题图片");
        int sortNo = MallGuard.nonNegative(cmd.getSortNo(), "排序", 0);
        ContentStatus status = parseStatus(cmd.getStatus());
        return MallTopic.builder()
                .topicId(topicId)
                .name(name)
                .summary(MallGuard.optionalText(cmd.getSummary(), "专题摘要", 1024))
                .imageUrl(image.getUrl().trim())
                .imageWidth(image.getWidth())
                .imageHeight(image.getHeight())
                .imageMime(image.getMime().trim().toLowerCase(Locale.ROOT))
                .imageSize(image.getSize())
                .sortNo(sortNo)
                .status(status)
                .createBy(operator)
                .createTime(now)
                .modifyBy(operator)
                .modifyTime(now)
                .build();
    }

    private List<MallTopicItem> buildItems(String topicId, List<MallTopicItemCmd> commands) {
        if (commands == null || commands.isEmpty()) {
            return List.of();
        }
        if (commands.size() > MAX_TOPIC_ITEMS) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "专题商品数量不得超过 " + MAX_TOPIC_ITEMS);
        }
        Set<String> productIds = new HashSet<>();
        Set<Integer> sortNos = new HashSet<>();
        List<MallTopicItem> items = new ArrayList<>();
        for (MallTopicItemCmd command : commands) {
            String productId = MallGuard.requireText(command.getProductId(), "商品标识", 64);
            int sortNo = MallGuard.nonNegative(command.getSortNo(), "条目排序", 0);
            if (!productIds.add(productId)) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "专题商品重复: " + productId);
            }
            if (!sortNos.add(sortNo)) {
                throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "专题条目排序重复: " + sortNo);
            }
            items.add(MallTopicItem.builder()
                    .topicId(topicId)
                    .productId(productId)
                    .sortNo(sortNo)
                    .build());
        }
        if (productRepository.findByIds(productIds).size() != productIds.size()) {
            throw new MallException(MallErrorCode.MALL_CONTENT_NOT_FOUND, "专题中存在不存在的商品");
        }
        return items;
    }

    private void attachImages(Iterable<MallProduct> products) {
        List<String> ids = new ArrayList<>();
        products.forEach(product -> ids.add(product.getProductId()));
        Map<String, List<MallProductImage>> images = productRepository.findImagesByProductIds(ids);
        products.forEach(product -> product.setImages(images.getOrDefault(product.getProductId(), List.of())));
    }

    private ContentStatus parseStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return ContentStatus.ENABLED;
        }
        try {
            return ContentStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT,
                    "专题状态仅允许 ENABLED / DISABLED");
        }
    }
}
