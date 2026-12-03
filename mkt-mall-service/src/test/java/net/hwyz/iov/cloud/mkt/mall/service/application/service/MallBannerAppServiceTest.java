package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallBannerCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTargetCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallBanner;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallBannerRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallTopicRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.service.MallMediaValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 轮播图应用服务单元测试（MKT-MALL-DSN-CR-001 §3.1 / US-001、US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("轮播图应用服务")
class MallBannerAppServiceTest {

    private static final String HOST = "openiov-1471221926.cos.ap-guangzhou.myqcloud.com";

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallBannerRepository bannerRepository;

    @Mock
    private MallProductRepository productRepository;

    @Mock
    private MallTopicRepository topicRepository;

    private MallBannerAppService bannerAppService;

    @BeforeEach
    void setUp() {
        MallMediaValidator validator = new MallMediaValidator(Set.of(HOST),
                Set.of("https://h5.example.com"), Set.of("mallTopic"), Set.of("id"), 1024L);
        bannerAppService = new MallBannerAppService(bannerRepository, productRepository, topicRepository,
                validator, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("新增商品跳转轮播图并校验目标存在")
    void 新增轮播图() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(product()));
        MallBannerView view = bannerAppService.create(cmd("PRODUCT", "mp_1", null));
        assertEquals("PRODUCT", view.getTarget().getType());
        assertEquals("mp_1", view.getTarget().getRefId());
        verify(bannerRepository).insert(any(MallBanner.class));
    }

    @Test
    @DisplayName("跳转目标商品不存在拒绝")
    void 目标不存在() {
        when(productRepository.findById("mp_x")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> bannerAppService.create(cmd("PRODUCT", "mp_x", null)));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("H5 非白名单 origin 拒绝")
    void H5白名单() {
        MallBannerCmd cmd = cmd("H5", null, "https://evil.example.com/page");
        MallException exception = assertThrows(MallException.class,
                () -> bannerAppService.create(cmd));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改不存在轮播图返回 404")
    void 修改不存在() {
        when(bannerRepository.findById("mb_x")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> bannerAppService.update("mb_x", cmd("PRODUCT", "mp_1", null)));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("手机端仅返回有效时间内的轮播图")
    void 手机端可见() {
        when(bannerRepository.findVisible(any())).thenReturn(List.of(MallBanner.builder()
                .bannerId("mb_1").title("活动").sortNo(0).build()));
        List<MallBannerView> views = bannerAppService.mobileList();
        assertEquals(1, views.size());
        assertEquals("mb_1", views.get(0).getBannerId());
    }

    private MallBannerCmd cmd(String type, String refId, String url) {
        return MallBannerCmd.builder()
                .title("活动")
                .image(MallImageCommand.builder()
                        .url("https://" + HOST + "/b.jpg")
                        .width(800).height(400).mime("image/jpeg").size(1000L)
                        .build())
                .target(MallTargetCommand.builder()
                        .type(type).refId(refId).url(url)
                        .routeCode("TOPIC".equals(type) ? null : null)
                        .params(null)
                        .build())
                .sortNo(0)
                .status("ENABLED")
                .operator("admin")
                .build();
    }

    private MallProduct product() {
        return MallProduct.builder().productId("mp_1").title("商品")
                .price(100L).status(ProductStatus.ON_SALE).build();
    }
}
