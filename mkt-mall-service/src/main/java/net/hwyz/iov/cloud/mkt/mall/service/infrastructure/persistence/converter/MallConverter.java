package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter;

import net.hwyz.iov.cloud.mkt.mall.service.common.enums.BannerTargetType;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.CartItemStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OperationResult;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderAction;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCartItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrder;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderItem;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallOrderOperation;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductDetail;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductImage;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallRecommendSlot;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallAddressPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallBannerPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallCartItemPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallCategoryPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallChannelPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallOrderItemPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallOrderOperationPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallOrderPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductDetailPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductCategoryPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductImagePo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallRecommendSlotPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallTopicItemPo;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallTopicPo;

import java.time.Instant;

/**
 * 商城领域对象与持久化对象显式转换。
 * <p>
 * 跨层使用显式转换，不把 PO 泄漏到领域/应用层；枚举以名称存储，空值保持 null。
 *
 * @author hwyz_leo
 */
public final class MallConverter {

    private MallConverter() {
    }

    public static MallChannelPo fromDomain(MallChannel domain) {
        MallChannelPo po = new MallChannelPo();
        po.setChannelCode(domain.getChannelCode());
        po.setName(domain.getName());
        po.setSortNo(domain.getSortNo());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallChannel toDomain(MallChannelPo po) {
        return MallChannel.builder()
                .channelCode(po.getChannelCode())
                .name(po.getName())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .status(po.getStatus() == null ? null : ContentStatus.valueOf(po.getStatus()))
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallBannerPo fromDomain(MallBanner domain) {
        MallBannerPo po = new MallBannerPo();
        po.setId(domain.getId());
        po.setBannerId(domain.getBannerId());
        po.setTitle(domain.getTitle());
        po.setImageUrl(domain.getImageUrl());
        po.setImageWidth(domain.getImageWidth());
        po.setImageHeight(domain.getImageHeight());
        po.setImageMime(domain.getImageMime());
        po.setImageSize(domain.getImageSize());
        po.setTargetType(domain.getTargetType() == null ? null : domain.getTargetType().name());
        po.setTargetRefId(domain.getTargetRefId());
        po.setTargetUrl(domain.getTargetUrl());
        po.setTargetRouteCode(domain.getTargetRouteCode());
        po.setTargetParams(domain.getTargetParams());
        po.setSortNo(domain.getSortNo());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setStartAt(domain.getStartAt());
        po.setEndAt(domain.getEndAt());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallBanner toDomain(MallBannerPo po) {
        return MallBanner.builder()
                .id(po.getId())
                .bannerId(po.getBannerId())
                .title(po.getTitle())
                .imageUrl(po.getImageUrl())
                .imageWidth(po.getImageWidth())
                .imageHeight(po.getImageHeight())
                .imageMime(po.getImageMime())
                .imageSize(po.getImageSize())
                .targetType(po.getTargetType() == null ? null : BannerTargetType.valueOf(po.getTargetType()))
                .targetRefId(po.getTargetRefId())
                .targetUrl(po.getTargetUrl())
                .targetRouteCode(po.getTargetRouteCode())
                .targetParams(po.getTargetParams())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .status(po.getStatus() == null ? null : ContentStatus.valueOf(po.getStatus()))
                .startAt(po.getStartAt())
                .endAt(po.getEndAt())
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallTopicPo fromDomain(MallTopic domain) {
        MallTopicPo po = new MallTopicPo();
        po.setId(domain.getId());
        po.setTopicId(domain.getTopicId());
        po.setName(domain.getName());
        po.setSummary(domain.getSummary());
        po.setImageUrl(domain.getImageUrl());
        po.setImageWidth(domain.getImageWidth());
        po.setImageHeight(domain.getImageHeight());
        po.setImageMime(domain.getImageMime());
        po.setImageSize(domain.getImageSize());
        po.setSortNo(domain.getSortNo());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallTopic toDomain(MallTopicPo po) {
        return MallTopic.builder()
                .id(po.getId())
                .topicId(po.getTopicId())
                .name(po.getName())
                .summary(po.getSummary())
                .imageUrl(po.getImageUrl())
                .imageWidth(po.getImageWidth())
                .imageHeight(po.getImageHeight())
                .imageMime(po.getImageMime())
                .imageSize(po.getImageSize())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .status(po.getStatus() == null ? null : ContentStatus.valueOf(po.getStatus()))
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallTopicItemPo fromDomain(MallTopicItem domain, String operator, Instant now) {
        MallTopicItemPo po = new MallTopicItemPo();
        po.setTopicId(domain.getTopicId());
        po.setProductId(domain.getProductId());
        po.setSortNo(domain.getSortNo());
        po.setCreateBy(operator);
        po.setCreateTime(now);
        po.setModifyBy(operator);
        po.setModifyTime(now);
        return po;
    }

    public static MallTopicItem toDomain(MallTopicItemPo po) {
        return MallTopicItem.builder()
                .topicId(po.getTopicId())
                .productId(po.getProductId())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .build();
    }

    public static MallProductPo fromDomain(MallProduct domain) {
        MallProductPo po = new MallProductPo();
        po.setId(domain.getId());
        po.setProductId(domain.getProductId());
        po.setTitle(domain.getTitle());
        po.setSummary(domain.getSummary());
        po.setPrice(domain.getPrice());
        po.setOriginalPrice(domain.getOriginalPrice());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setSortNo(domain.getSortNo());
        po.setLockVersion(domain.getLockVersion());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallProduct toDomain(MallProductPo po) {
        return MallProduct.builder()
                .id(po.getId())
                .productId(po.getProductId())
                .title(po.getTitle())
                .summary(po.getSummary())
                .price(po.getPrice())
                .originalPrice(po.getOriginalPrice())
                .status(po.getStatus() == null ? null : ProductStatus.valueOf(po.getStatus()))
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .lockVersion(po.getLockVersion() == null ? 0 : po.getLockVersion())
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallProductImagePo fromDomain(MallProductImage domain, String operator, Instant now) {
        MallProductImagePo po = new MallProductImagePo();
        po.setProductId(domain.getProductId());
        po.setSortNo(domain.getSortNo());
        po.setUrl(domain.getUrl());
        po.setWidth(domain.getWidth());
        po.setHeight(domain.getHeight());
        po.setMime(domain.getMime());
        po.setSize(domain.getSize());
        po.setCreateBy(operator);
        po.setCreateTime(now);
        po.setModifyBy(operator);
        po.setModifyTime(now);
        return po;
    }

    public static MallProductImage toDomain(MallProductImagePo po) {
        return MallProductImage.builder()
                .productId(po.getProductId())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .url(po.getUrl())
                .width(po.getWidth())
                .height(po.getHeight())
                .mime(po.getMime())
                .size(po.getSize())
                .build();
    }

    public static MallProductDetailPo fromDomain(MallProductDetail domain) {
        MallProductDetailPo po = new MallProductDetailPo();
        po.setProductId(domain.getProductId());
        po.setContentType(domain.getContentType());
        po.setBody(domain.getBody());
        po.setContentHash(domain.getContentHash());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallProductDetail toDomain(MallProductDetailPo po) {
        return MallProductDetail.builder()
                .productId(po.getProductId())
                .contentType(po.getContentType())
                .body(po.getBody())
                .contentHash(po.getContentHash())
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallCartItemPo fromDomain(MallCartItem domain) {
        MallCartItemPo po = new MallCartItemPo();
        po.setId(domain.getId());
        po.setCartItemId(domain.getCartItemId());
        po.setUserId(domain.getUserId());
        po.setProductId(domain.getProductId());
        po.setQuantity(domain.getQuantity());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallCartItem toDomain(MallCartItemPo po) {
        return MallCartItem.builder()
                .id(po.getId())
                .cartItemId(po.getCartItemId())
                .userId(po.getUserId())
                .productId(po.getProductId())
                .quantity(po.getQuantity())
                .status(po.getStatus() == null ? null : CartItemStatus.valueOf(po.getStatus()))
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallOrderPo fromDomain(MallOrder domain) {
        MallOrderPo po = new MallOrderPo();
        po.setId(domain.getId());
        po.setOrderId(domain.getOrderId());
        po.setOrderNo(domain.getOrderNo());
        po.setUserId(domain.getUserId());
        po.setTotalAmount(domain.getTotalAmount());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setReceiverName(domain.getReceiverName());
        po.setReceiverPhone(domain.getReceiverPhone());
        po.setReceiverAddress(domain.getReceiverAddress());
        po.setAddressSourceId(domain.getAddressSourceId());
        po.setPaidAt(domain.getPaidAt());
        po.setFinishedAt(domain.getFinishedAt());
        po.setCancelledAt(domain.getCancelledAt());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallOrder toDomain(MallOrderPo po) {
        return MallOrder.builder()
                .id(po.getId())
                .orderId(po.getOrderId())
                .orderNo(po.getOrderNo())
                .userId(po.getUserId())
                .totalAmount(po.getTotalAmount())
                .status(po.getStatus() == null ? null : OrderStatus.valueOf(po.getStatus()))
                .receiverName(po.getReceiverName())
                .receiverPhone(po.getReceiverPhone())
                .receiverAddress(po.getReceiverAddress())
                .addressSourceId(po.getAddressSourceId())
                .paidAt(po.getPaidAt())
                .finishedAt(po.getFinishedAt())
                .cancelledAt(po.getCancelledAt())
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallOrderItemPo fromDomain(MallOrderItem domain, String operator, Instant now) {
        MallOrderItemPo po = new MallOrderItemPo();
        po.setOrderItemId(domain.getOrderItemId());
        po.setOrderId(domain.getOrderId());
        po.setProductId(domain.getProductId());
        po.setTitle(domain.getTitle());
        po.setPrice(domain.getPrice());
        po.setQuantity(domain.getQuantity());
        po.setAmount(domain.getAmount());
        po.setCreateBy(operator);
        po.setCreateTime(now);
        po.setModifyBy(operator);
        po.setModifyTime(now);
        return po;
    }

    public static MallOrderItem toDomain(MallOrderItemPo po) {
        return MallOrderItem.builder()
                .orderItemId(po.getOrderItemId())
                .orderId(po.getOrderId())
                .productId(po.getProductId())
                .title(po.getTitle())
                .price(po.getPrice())
                .quantity(po.getQuantity())
                .amount(po.getAmount())
                .build();
    }

    public static MallOrderOperationPo fromDomain(MallOrderOperation domain) {
        MallOrderOperationPo po = new MallOrderOperationPo();
        po.setOperationId(domain.getOperationId());
        po.setOrderId(domain.getOrderId());
        po.setAction(domain.getAction() == null ? null : domain.getAction().name());
        po.setOperator(domain.getOperator());
        po.setOperatedAt(domain.getOperatedAt());
        po.setResult(domain.getResult() == null ? null : domain.getResult().name());
        po.setDetail(domain.getDetail());
        return po;
    }

    public static MallOrderOperation toDomain(MallOrderOperationPo po) {
        return MallOrderOperation.builder()
                .operationId(po.getOperationId())
                .orderId(po.getOrderId())
                .action(po.getAction() == null ? null : OrderAction.valueOf(po.getAction()))
                .operator(po.getOperator())
                .operatedAt(po.getOperatedAt())
                .result(po.getResult() == null ? null : OperationResult.valueOf(po.getResult()))
                .detail(po.getDetail())
                .build();
    }

    public static MallCategoryPo fromDomain(MallCategory domain) {
        MallCategoryPo po = new MallCategoryPo();
        po.setId(domain.getId());
        po.setCategoryId(domain.getCategoryId());
        po.setCategoryCode(domain.getCategoryCode());
        po.setName(domain.getName());
        po.setParentId(domain.getParentId());
        po.setLevel(domain.getLevel());
        po.setSortNo(domain.getSortNo());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallCategory toDomain(MallCategoryPo po) {
        return MallCategory.builder()
                .id(po.getId())
                .categoryId(po.getCategoryId())
                .categoryCode(po.getCategoryCode())
                .name(po.getName())
                .parentId(po.getParentId() == null ? MallCategory.ROOT_PARENT_ID : po.getParentId())
                .level(po.getLevel() == null ? MallCategory.LEVEL_ONE : po.getLevel())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .status(po.getStatus() == null ? null : ContentStatus.valueOf(po.getStatus()))
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallProductCategoryPo fromDomain(MallProductCategory domain) {
        MallProductCategoryPo po = new MallProductCategoryPo();
        po.setId(domain.getId());
        po.setProductId(domain.getProductId());
        po.setCategoryId(domain.getCategoryId());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallProductCategory toDomain(MallProductCategoryPo po) {
        return MallProductCategory.builder()
                .id(po.getId())
                .productId(po.getProductId())
                .categoryId(po.getCategoryId())
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallRecommendSlotPo fromDomain(MallRecommendSlot domain) {
        MallRecommendSlotPo po = new MallRecommendSlotPo();
        po.setId(domain.getId());
        po.setSlotId(domain.getSlotId());
        po.setProductId(domain.getProductId());
        po.setSortNo(domain.getSortNo());
        po.setStatus(domain.getStatus() == null ? null : domain.getStatus().name());
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallRecommendSlot toDomain(MallRecommendSlotPo po) {
        return MallRecommendSlot.builder()
                .id(po.getId())
                .slotId(po.getSlotId())
                .productId(po.getProductId())
                .sortNo(po.getSortNo() == null ? 0 : po.getSortNo())
                .status(po.getStatus() == null ? null : ContentStatus.valueOf(po.getStatus()))
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }

    public static MallAddressPo fromDomain(MallAddress domain) {
        MallAddressPo po = new MallAddressPo();
        po.setId(domain.getId());
        po.setAddressId(domain.getAddressId());
        po.setUserId(domain.getUserId());
        po.setReceiverName(domain.getReceiverName());
        po.setPhone(domain.getPhone());
        po.setProvince(domain.getProvince());
        po.setCity(domain.getCity());
        po.setDistrict(domain.getDistrict());
        po.setDetailAddress(domain.getDetailAddress());
        po.setTag(domain.getTag());
        po.setIsDefault(domain.defaultAddress() ? 1 : 0);
        po.setCreateBy(domain.getCreateBy());
        po.setCreateTime(domain.getCreateTime());
        po.setModifyBy(domain.getModifyBy());
        po.setModifyTime(domain.getModifyTime());
        return po;
    }

    public static MallAddress toDomain(MallAddressPo po) {
        return MallAddress.builder()
                .id(po.getId())
                .addressId(po.getAddressId())
                .userId(po.getUserId())
                .receiverName(po.getReceiverName())
                .phone(po.getPhone())
                .province(po.getProvince())
                .city(po.getCity())
                .district(po.getDistrict())
                .detailAddress(po.getDetailAddress())
                .tag(po.getTag())
                .isDefault(po.getIsDefault() != null && po.getIsDefault() == 1)
                .createBy(po.getCreateBy())
                .createTime(po.getCreateTime())
                .modifyBy(po.getModifyBy())
                .modifyTime(po.getModifyTime())
                .build();
    }
}
