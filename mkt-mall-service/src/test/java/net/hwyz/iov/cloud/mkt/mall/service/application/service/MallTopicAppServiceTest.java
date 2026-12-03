package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopic;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallTopicItem;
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
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 商品专题应用服务单元测试（MKT-MALL-DSN-CR-001 §3.2 / US-002、US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("商品专题应用服务")
class MallTopicAppServiceTest {

    private static final String HOST = "openiov-1471221926.cos.ap-guangzhou.myqcloud.com";

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallTopicRepository topicRepository;

    @Mock
    private MallProductRepository productRepository;

    private MallTopicAppService topicAppService;

    @BeforeEach
    void setUp() {
        MallMediaValidator validator = new MallMediaValidator(Set.of(HOST), Set.of(),
                Set.of(), Set.of(), 1024L);
        topicAppService = new MallTopicAppService(topicRepository, productRepository, validator,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("新增专题与人工排序条目")
    void 新增专题() {
        when(productRepository.findByIds(any())).thenReturn(List.of(product("mp_1"), product("mp_2")));
        MallTopicCmd cmd = cmd(List.of(item("mp_1", 1), item("mp_2", 2)));

        topicAppService.create(cmd);

        verify(topicRepository).insert(any(MallTopic.class));
        verify(topicRepository).insertItems(any(), anyString(), any());
    }

    @Test
    @DisplayName("专题商品重复拒绝")
    void 商品重复() {
        MallException exception = assertThrows(MallException.class,
                () -> topicAppService.create(cmd(List.of(item("mp_1", 1), item("mp_1", 2)))));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("专题条目排序重复拒绝")
    void 排序重复() {
        MallException exception = assertThrows(MallException.class,
                () -> topicAppService.create(cmd(List.of(item("mp_1", 1), item("mp_2", 1)))));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("专题引用不存在商品拒绝")
    void 商品不存在() {
        when(productRepository.findByIds(any())).thenReturn(List.of(product("mp_1")));
        MallException exception = assertThrows(MallException.class,
                () -> topicAppService.create(cmd(List.of(item("mp_1", 1), item("mp_2", 2)))));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("手机端专题详情过滤下架商品并保持人工顺序")
    void 手机端详情() {
        when(topicRepository.findById("mt_1")).thenReturn(Optional.of(topic()));
        when(topicRepository.findItems("mt_1")).thenReturn(List.of(
                MallTopicItem.builder().topicId("mt_1").productId("mp_1").sortNo(1).build(),
                MallTopicItem.builder().topicId("mt_1").productId("mp_2").sortNo(2).build()));
        when(productRepository.findOnSaleByIds(any())).thenReturn(List.of(
                product("mp_1"), product("mp_2")));
        when(productRepository.findImagesByProductIds(any())).thenReturn(Map.of());

        MallTopicDetailView view = topicAppService.mobileDetail("mt_1");
        assertEquals(2, view.getProducts().size());
        assertEquals("mp_1", view.getProducts().get(0).getProductId());

        when(productRepository.findOnSaleByIds(any())).thenReturn(List.of(product("mp_2")));
        MallTopicDetailView filtered = topicAppService.mobileDetail("mt_1");
        assertEquals(1, filtered.getProducts().size());
        assertEquals("mp_2", filtered.getProducts().get(0).getProductId());
    }

    @Test
    @DisplayName("停用专题手机端不可见")
    void 停用不可见() {
        when(topicRepository.findById("mt_1")).thenReturn(Optional.of(topic().toBuilder()
                .status(ContentStatus.DISABLED).build()));
        MallException exception = assertThrows(MallException.class,
                () -> topicAppService.mobileDetail("mt_1"));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改不存在专题返回 404")
    void 修改不存在() {
        when(topicRepository.findById("mt_x")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> topicAppService.update("mt_x", cmd(List.of())));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    private MallTopicCmd cmd(List<MallTopicItemCmd> items) {
        return MallTopicCmd.builder()
                .name("专题")
                .summary("摘要")
                .image(MallImageCommand.builder()
                        .url("https://" + HOST + "/t.jpg")
                        .width(800).height(400).mime("image/jpeg").size(1000L)
                        .build())
                .sortNo(0)
                .status("ENABLED")
                .items(items)
                .operator("admin")
                .build();
    }

    private MallTopicItemCmd item(String productId, int sortNo) {
        return MallTopicItemCmd.builder().productId(productId).sortNo(sortNo).build();
    }

    private MallTopic topic() {
        return MallTopic.builder()
                .topicId("mt_1").name("专题").summary("摘要")
                .imageUrl("https://" + HOST + "/t.jpg")
                .imageWidth(800).imageHeight(400).imageMime("image/jpeg").imageSize(1000L)
                .sortNo(0).status(ContentStatus.ENABLED)
                .createTime(NOW).modifyTime(NOW)
                .build();
    }

    private MallProduct product(String productId) {
        return MallProduct.builder().productId(productId).title("商品").price(100L)
                .status(ProductStatus.ON_SALE).build();
    }
}
