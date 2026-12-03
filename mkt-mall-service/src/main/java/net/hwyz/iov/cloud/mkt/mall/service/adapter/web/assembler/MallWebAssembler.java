package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallAddressRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallBannerRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallCategoryRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallChannelCreateRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallChannelUpdateRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallImageRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallProductCategoryRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallProductRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallRecommendSlotRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallTargetRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallTopicItemRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallTopicRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAddressCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallBannerCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallRecommendSlotCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTargetCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicItemCmd;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商城 Web 层显式转换（请求 VO → 应用命令）。
 *
 * @author hwyz_leo
 */
public final class MallWebAssembler {

    private MallWebAssembler() {
    }

    public static MallChannelCmd toCreateCmd(MallChannelCreateRequest request, String operator) {
        return MallChannelCmd.builder()
                .channelCode(request.getChannelCode())
                .name(request.getName())
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .operator(operator)
                .build();
    }

    public static MallChannelCmd toUpdateCmd(String channelCode, MallChannelUpdateRequest request,
                                             String operator) {
        return MallChannelCmd.builder()
                .channelCode(channelCode)
                .name(request.getName())
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .operator(operator)
                .build();
    }

    public static MallCategoryCmd toCmd(String categoryId, MallCategoryRequest request, String operator) {
        return MallCategoryCmd.builder()
                .categoryId(categoryId)
                .categoryCode(request.getCategoryCode())
                .name(request.getName())
                .parentId(request.getParentId())
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .operator(operator)
                .build();
    }

    public static MallRecommendSlotCmd toCmd(String slotId, MallRecommendSlotRequest request, String operator) {
        return MallRecommendSlotCmd.builder()
                .slotId(slotId)
                .productId(request.getProductId())
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .operator(operator)
                .build();
    }

    public static MallAddressCmd toCmd(String addressId, String userId, MallAddressRequest request,
                                       String operator) {
        return MallAddressCmd.builder()
                .addressId(addressId)
                .userId(userId)
                .receiverName(request.getReceiverName())
                .phone(request.getPhone())
                .province(request.getProvince())
                .city(request.getCity())
                .district(request.getDistrict())
                .detailAddress(request.getDetailAddress())
                .tag(request.getTag())
                .isDefault(request.getIsDefault())
                .operator(operator)
                .build();
    }

    public static MallProductCategoryCmd toCmd(String productId, MallProductCategoryRequest request,
                                               String operator) {
        return MallProductCategoryCmd.builder()
                .productId(productId)
                .categoryId(request.getCategoryId())
                .operator(operator)
                .build();
    }

    public static MallContentStatusCmd toCmd(String targetId, String status, String operator) {
        return MallContentStatusCmd.builder()
                .targetId(targetId)
                .status(status)
                .operator(operator)
                .build();
    }

    public static MallBannerCmd toCmd(String bannerId, MallBannerRequest request, String operator) {
        return MallBannerCmd.builder()
                .bannerId(bannerId)
                .title(request.getTitle())
                .image(toImageCommand(request.getImage()))
                .target(toTargetCommand(request.getTarget()))
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .operator(operator)
                .build();
    }

    public static MallTopicCmd toCmd(String topicId, MallTopicRequest request, String operator) {
        return MallTopicCmd.builder()
                .topicId(topicId)
                .name(request.getName())
                .summary(request.getSummary())
                .image(toImageCommand(request.getImage()))
                .sortNo(request.getSortNo())
                .status(request.getStatus())
                .items(request.getItems() == null ? List.of() : request.getItems().stream()
                        .map(MallWebAssembler::toItemCommand)
                        .collect(Collectors.toList()))
                .operator(operator)
                .build();
    }

    public static MallProductCmd toCmd(String productId, MallProductRequest request, String operator) {
        return MallProductCmd.builder()
                .productId(productId)
                .title(request.getTitle())
                .summary(request.getSummary())
                .price(request.getPrice())
                .originalPrice(request.getOriginalPrice())
                .status(request.getStatus())
                .sortNo(request.getSortNo())
                .images(request.getImages() == null ? List.of() : request.getImages().stream()
                        .map(MallWebAssembler::toImageCommand)
                        .collect(Collectors.toList()))
                .detailBody(request.getDetail() == null ? null : request.getDetail().getBody())
                .lockVersion(request.getLockVersion())
                .operator(operator)
                .build();
    }

    private static MallTopicItemCmd toItemCommand(MallTopicItemRequest request) {
        return MallTopicItemCmd.builder()
                .productId(request.getProductId())
                .sortNo(request.getSortNo())
                .build();
    }

    private static MallImageCommand toImageCommand(MallImageRequest request) {
        if (request == null) {
            return null;
        }
        return MallImageCommand.builder()
                .url(request.getUrl())
                .width(request.getWidth())
                .height(request.getHeight())
                .mime(request.getMime())
                .size(request.getSize())
                .build();
    }

    private static MallTargetCommand toTargetCommand(MallTargetRequest request) {
        if (request == null) {
            return null;
        }
        return MallTargetCommand.builder()
                .type(request.getType())
                .refId(request.getRefId())
                .url(request.getUrl())
                .routeCode(request.getRouteCode())
                .params(request.getParams())
                .build();
    }
}
