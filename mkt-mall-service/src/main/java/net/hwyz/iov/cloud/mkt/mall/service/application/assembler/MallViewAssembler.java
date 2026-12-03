package net.hwyz.iov.cloud.mkt.mall.service.application.assembler;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartItemView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallImageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderItemView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTargetView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicItemView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallPhoneMask;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商城应用层视图装配（显式转换，不泄漏持久化对象）。
 *
 * @author hwyz_leo
 */
public final class MallViewAssembler {

    private MallViewAssembler() {
    }

    public static MallCategoryView toCategoryView(MallCategory category, List<MallCategoryView> children) {
        return MallCategoryView.builder()
                .categoryId(category.getCategoryId())
                .categoryCode(category.getCategoryCode())
                .name(category.getName())
                .parentId(category.getParentId())
                .level(category.getLevel())
                .sortNo(category.getSortNo())
                .status(category.getStatus() == null ? null : category.getStatus().name())
                .createdAt(category.getCreateTime())
                .updatedAt(category.getModifyTime())
                .children(children == null ? List.of() : children)
                .build();
    }

    public static MallRecommendSlotView toRecommendSlotView(MallRecommendSlot slot, MallProduct product) {
        return MallRecommendSlotView.builder()
                .slotId(slot.getSlotId())
                .productId(slot.getProductId())
                .sortNo(slot.getSortNo())
                .status(slot.getStatus() == null ? null : slot.getStatus().name())
                .product(product == null ? null : toProductSummaryView(product))
                .createdAt(slot.getCreateTime())
                .updatedAt(slot.getModifyTime())
                .build();
    }

    public static MallAddressView toAddressView(MallAddress address) {
        return MallAddressView.builder()
                .addressId(address.getAddressId())
                .receiverName(address.getReceiverName())
                .phone(MallPhoneMask.mask(address.getPhone()))
                .province(address.getProvince())
                .city(address.getCity())
                .district(address.getDistrict())
                .detailAddress(address.getDetailAddress())
                .tag(address.getTag())
                .isDefault(address.defaultAddress())
                .createdAt(address.getCreateTime())
                .updatedAt(address.getModifyTime())
                .build();
    }

    public static MallProductCategoryView toProductCategoryView(String productId, MallCategory category,
                                                               MallCategory parent) {
        String path = parent == null
                ? category.getName()
                : parent.getName() + " / " + category.getName();
        return MallProductCategoryView.builder()
                .productId(productId)
                .categoryId(category.getCategoryId())
                .categoryCode(category.getCategoryCode())
                .categoryName(category.getName())
                .level(category.getLevel())
                .categoryPath(path)
                .build();
    }

    public static MallChannelView toChannelView(MallChannel channel) {
        return MallChannelView.builder()
                .channelCode(channel.getChannelCode())
                .name(channel.getName())
                .sortNo(channel.getSortNo())
                .status(channel.getStatus() == null ? null : channel.getStatus().name())
                .createdAt(channel.getCreateTime())
                .updatedAt(channel.getModifyTime())
                .build();
    }

    public static MallBannerView toBannerView(MallBanner banner) {
        return MallBannerView.builder()
                .bannerId(banner.getBannerId())
                .title(banner.getTitle())
                .image(MallImageView.builder()
                        .url(banner.getImageUrl())
                        .width(banner.getImageWidth())
                        .height(banner.getImageHeight())
                        .mime(banner.getImageMime())
                        .size(banner.getImageSize())
                        .build())
                .target(MallTargetView.builder()
                        .type(banner.getTargetType() == null ? null : banner.getTargetType().name())
                        .refId(banner.getTargetRefId())
                        .url(banner.getTargetUrl())
                        .routeCode(banner.getTargetRouteCode())
                        .params(banner.getTargetParams())
                        .build())
                .sortNo(banner.getSortNo())
                .status(banner.getStatus() == null ? null : banner.getStatus().name())
                .startAt(banner.getStartAt())
                .endAt(banner.getEndAt())
                .createdAt(banner.getCreateTime())
                .updatedAt(banner.getModifyTime())
                .build();
    }

    public static MallTopicView toTopicView(MallTopic topic, List<MallTopicItem> items) {
        return MallTopicView.builder()
                .topicId(topic.getTopicId())
                .name(topic.getName())
                .summary(topic.getSummary())
                .image(MallImageView.builder()
                        .url(topic.getImageUrl())
                        .width(topic.getImageWidth())
                        .height(topic.getImageHeight())
                        .mime(topic.getImageMime())
                        .size(topic.getImageSize())
                        .build())
                .sortNo(topic.getSortNo())
                .status(topic.getStatus() == null ? null : topic.getStatus().name())
                .items(items == null ? List.of() : items.stream()
                        .map(item -> MallTopicItemView.builder()
                                .productId(item.getProductId())
                                .sortNo(item.getSortNo())
                                .build())
                        .collect(Collectors.toList()))
                .createdAt(topic.getCreateTime())
                .updatedAt(topic.getModifyTime())
                .build();
    }

    public static MallTopicDetailView toTopicDetailView(MallTopic topic, List<MallProduct> products) {
        return MallTopicDetailView.builder()
                .topicId(topic.getTopicId())
                .name(topic.getName())
                .summary(topic.getSummary())
                .image(MallImageView.builder()
                        .url(topic.getImageUrl())
                        .width(topic.getImageWidth())
                        .height(topic.getImageHeight())
                        .mime(topic.getImageMime())
                        .size(topic.getImageSize())
                        .build())
                .sortNo(topic.getSortNo())
                .products(products.stream().map(MallViewAssembler::toProductSummaryView)
                        .collect(Collectors.toList()))
                .build();
    }

    public static MallProductSummaryView toProductSummaryView(MallProduct product) {
        return MallProductSummaryView.builder()
                .productId(product.getProductId())
                .title(product.getTitle())
                .summary(product.getSummary())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .coverUrl(product.coverUrl())
                .status(product.getStatus() == null ? null : product.getStatus().name())
                .sortNo(product.getSortNo())
                .lockVersion(product.getLockVersion())
                .build();
    }

    public static MallProductView toProductView(MallProduct product) {
        return MallProductView.builder()
                .productId(product.getProductId())
                .title(product.getTitle())
                .summary(product.getSummary())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .status(product.getStatus() == null ? null : product.getStatus().name())
                .sortNo(product.getSortNo())
                .lockVersion(product.getLockVersion())
                .images(product.getImages() == null ? List.of() : product.getImages().stream()
                        .map(MallViewAssembler::toImageView)
                        .collect(Collectors.toList()))
                .detail(product.getDetail() == null ? null : MallProductDetailView.builder()
                        .contentType(product.getDetail().getContentType())
                        .body(product.getDetail().getBody())
                        .build())
                .createdAt(product.getCreateTime())
                .updatedAt(product.getModifyTime())
                .build();
    }

    public static MallImageView toImageView(MallProductImage image) {
        return MallImageView.builder()
                .url(image.getUrl())
                .width(image.getWidth())
                .height(image.getHeight())
                .mime(image.getMime())
                .size(image.getSize())
                .build();
    }

    public static MallCartView toCartView(List<MallCartItem> items, Map<String, MallProduct> products) {
        List<MallCartItemView> views = items.stream().map(item -> {
            MallProduct product = products.get(item.getProductId());
            Long price = product == null ? null : product.getPrice();
            Long amount = price == null ? null : price * item.getQuantity();
            return MallCartItemView.builder()
                    .itemId(item.getCartItemId())
                    .productId(item.getProductId())
                    .title(product == null ? null : product.getTitle())
                    .coverUrl(product == null ? null : product.coverUrl())
                    .price(price)
                    .originalPrice(product == null ? null : product.getOriginalPrice())
                    .productStatus(product == null || product.getStatus() == null
                            ? null : product.getStatus().name())
                    .quantity(item.getQuantity())
                    .amount(amount)
                    .createdAt(item.getCreateTime())
                    .updatedAt(item.getModifyTime())
                    .build();
        }).collect(Collectors.toList());
        int totalQuantity = items.stream().mapToInt(MallCartItem::getQuantity).sum();
        long totalAmount = views.stream().mapToLong(view -> view.getAmount() == null ? 0L : view.getAmount()).sum();
        return MallCartView.builder()
                .items(views)
                .totalQuantity(totalQuantity)
                .totalAmount(totalAmount)
                .build();
    }

    public static MallOrderView toOrderView(MallOrder order, List<MallOrderItem> items) {
        return MallOrderView.builder()
                .orderId(order.getOrderId())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())
                .status(order.getStatus() == null ? null : order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .receiverName(order.getReceiverName())
                .receiverPhone(MallPhoneMask.mask(order.getReceiverPhone()))
                .receiverAddress(order.getReceiverAddress())
                .addressSourceId(order.getAddressSourceId())
                .createdAt(order.getCreateTime())
                .paidAt(order.getPaidAt())
                .finishedAt(order.getFinishedAt())
                .cancelledAt(order.getCancelledAt())
                .items(items == null ? List.of() : items.stream()
                        .map(item -> MallOrderItemView.builder()
                                .productId(item.getProductId())
                                .title(item.getTitle())
                                .price(item.getPrice())
                                .quantity(item.getQuantity())
                                .amount(item.getAmount())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
