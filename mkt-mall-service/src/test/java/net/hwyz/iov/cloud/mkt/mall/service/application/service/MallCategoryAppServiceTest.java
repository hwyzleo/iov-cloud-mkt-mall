package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProduct;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallProductCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallProductRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 类目应用服务单元测试（MKT-MALL-DSN-CR-002 §1.1 / US-007、US-008、US-009）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("类目应用服务")
class MallCategoryAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallCategoryRepository categoryRepository;

    @Mock
    private MallProductCategoryRepository productCategoryRepository;

    @Mock
    private MallProductRepository productRepository;

    private MallCategoryAppService categoryAppService;

    @BeforeEach
    void setUp() {
        categoryAppService = new MallCategoryAppService(categoryRepository, productCategoryRepository,
                productRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("手机端类目树仅返回启用类目，停用类目下的子类目不返回")
    void 手机端类目树过滤() {
        MallCategory enabledRoot = category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                ContentStatus.ENABLED);
        MallCategory enabledChild = category("mc_child", "APPAREL_MEN", "男装", "mc_root", 2,
                ContentStatus.ENABLED);
        MallCategory orphanChild = category("mc_orphan", "HIDDEN_CHILD", "隐藏子类", "mc_hidden", 2,
                ContentStatus.ENABLED);
        when(categoryRepository.findEnabled()).thenReturn(List.of(enabledRoot, enabledChild, orphanChild));

        List<MallCategoryView> tree = categoryAppService.mobileTree();

        assertEquals(1, tree.size());
        assertEquals("APPAREL", tree.get(0).getCategoryCode());
        assertEquals(1, tree.get(0).getChildren().size());
        assertEquals("APPAREL_MEN", tree.get(0).getChildren().get(0).getCategoryCode());
        assertTrue(tree.stream().noneMatch(view -> "HIDDEN_CHILD".equals(view.getCategoryCode())));
    }

    @Test
    @DisplayName("一级类目过滤包含已启用子类目，停用子类目不计入")
    void 一级类目解析() {
        MallCategory root = category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                ContentStatus.ENABLED);
        when(categoryRepository.findByCode("APPAREL")).thenReturn(Optional.of(root));
        when(categoryRepository.findByParentIds(List.of("mc_root"))).thenReturn(List.of(
                category("mc_child", "APPAREL_MEN", "男装", "mc_root", 2, ContentStatus.ENABLED),
                category("mc_off", "APPAREL_OFF", "停用子类", "mc_root", 2, ContentStatus.DISABLED)));

        List<String> ids = categoryAppService.resolveMobileCategoryIds("APPAREL");

        assertEquals(List.of("mc_root", "mc_child"), ids);
    }

    @Test
    @DisplayName("类目编码为空时不做过滤")
    void 类目编码为空() {
        assertNull(categoryAppService.resolveMobileCategoryIds("  "));
        verify(categoryRepository, never()).findByCode(any());
    }

    @Test
    @DisplayName("类目不存在或已停用返回 106011")
    void 类目不可见() {
        when(categoryRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> categoryAppService.resolveMobileCategoryIds("UNKNOWN"));
        assertEquals(MallErrorCode.MALL_CATEGORY_NOT_FOUND.getCode(), exception.getErrorCode().getCode());

        when(categoryRepository.findByCode("APPAREL_OFF")).thenReturn(Optional.of(
                category("mc_off", "APPAREL_OFF", "停用类目", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.DISABLED)));
        MallException disabled = assertThrows(MallException.class,
                () -> categoryAppService.resolveMobileCategoryIds("APPAREL_OFF"));
        assertEquals(MallErrorCode.MALL_CATEGORY_NOT_FOUND.getCode(),
                disabled.getErrorCode().getCode());
    }

    @Test
    @DisplayName("二级类目新增挂在一级类目下")
    void 新增二级类目() {
        when(categoryRepository.findByCode("APPAREL_MEN")).thenReturn(Optional.empty());
        when(categoryRepository.findById("mc_root")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));

        MallCategoryView view = categoryAppService.create(cmd("APPAREL_MEN", "男装", "mc_root", "ENABLED"));

        assertEquals(2, view.getLevel());
        assertEquals("mc_root", view.getParentId());
        verify(categoryRepository).insert(any(MallCategory.class));
    }

    @Test
    @DisplayName("类目编码重复或超过两级拒绝")
    void 新增校验() {
        when(categoryRepository.findByCode("APPAREL")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));
        MallException duplicate = assertThrows(MallException.class,
                () -> categoryAppService.create(cmd("APPAREL", "服饰", null, "ENABLED")));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), duplicate.getErrorCode().getCode());

        when(categoryRepository.findByCode("APPAREL_KIDS")).thenReturn(Optional.empty());
        when(categoryRepository.findById("mc_child")).thenReturn(Optional.of(
                category("mc_child", "APPAREL_MEN", "男装", "mc_root", 2, ContentStatus.ENABLED)));
        MallException tooDeep = assertThrows(MallException.class,
                () -> categoryAppService.create(cmd("APPAREL_KIDS", "童装", "mc_child", "ENABLED")));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), tooDeep.getErrorCode().getCode());
    }

    @Test
    @DisplayName("类目启停仅接受 ENABLED / DISABLED")
    void 启停() {
        when(categoryRepository.findById("mc_root")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));
        when(categoryRepository.update(any())).thenReturn(1);

        MallCategoryView view = categoryAppService.changeStatus("mc_root",
                MallContentStatusCmd.builder().status("DISABLED").operator("admin").build());
        assertEquals("DISABLED", view.getStatus());

        MallException invalid = assertThrows(MallException.class,
                () -> categoryAppService.changeStatus("mc_root",
                        MallContentStatusCmd.builder().status("OFF").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), invalid.getErrorCode().getCode());
    }

    @Test
    @DisplayName("商品类目归属：末级类目可归属")
    void 归属末级类目() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(MallProduct.builder()
                .productId("mp_1").title("商品").build()));
        when(categoryRepository.findById("mc_child")).thenReturn(Optional.of(
                category("mc_child", "APPAREL_MEN", "男装", "mc_root", 2, ContentStatus.ENABLED)));
        when(categoryRepository.findById("mc_root")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));

        MallProductCategoryView view = categoryAppService.assignProductCategory("mp_1",
                MallProductCategoryCmd.builder().productId("mp_1").categoryId("mc_child")
                        .operator("admin").build());

        assertEquals("mc_child", view.getCategoryId());
        assertEquals("服饰 / 男装", view.getCategoryPath());
        verify(productCategoryRepository).replace(eq("mp_1"), eq("mc_child"), eq("admin"), any());
    }

    @Test
    @DisplayName("非末级/停用类目不可归属")
    void 归属校验() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(MallProduct.builder()
                .productId("mp_1").title("商品").build()));
        when(categoryRepository.findById("mc_root")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));
        when(categoryRepository.countChildren("mc_root")).thenReturn(1L);

        MallException notLeaf = assertThrows(MallException.class,
                () -> categoryAppService.assignProductCategory("mp_1",
                        MallProductCategoryCmd.builder().productId("mp_1").categoryId("mc_root")
                                .operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), notLeaf.getErrorCode().getCode());

        when(categoryRepository.findById("mc_off")).thenReturn(Optional.of(
                category("mc_off", "APPAREL_OFF", "停用类目", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.DISABLED)));
        MallException disabled = assertThrows(MallException.class,
                () -> categoryAppService.assignProductCategory("mp_1",
                        MallProductCategoryCmd.builder().productId("mp_1").categoryId("mc_off")
                                .operator("admin").build()));
        assertEquals(MallErrorCode.MALL_CATEGORY_NOT_FOUND.getCode(), disabled.getErrorCode().getCode());
        verify(productCategoryRepository, never()).replace(any(), any(), any(), any());
    }

    @Test
    @DisplayName("未归属类目的商品回显 categoryId 为空")
    void 未归属回显() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(MallProduct.builder()
                .productId("mp_1").title("商品").build()));
        when(productCategoryRepository.findByProductId("mp_1")).thenReturn(Optional.empty());

        MallProductCategoryView view = categoryAppService.productCategory("mp_1");

        assertEquals("mp_1", view.getProductId());
        assertNull(view.getCategoryId());
    }

    @Test
    @DisplayName("已归属商品回显类目路径")
    void 已归属回显() {
        when(productRepository.findById("mp_1")).thenReturn(Optional.of(MallProduct.builder()
                .productId("mp_1").title("商品").build()));
        when(productCategoryRepository.findByProductId("mp_1")).thenReturn(Optional.of(
                MallProductCategory.builder().productId("mp_1").categoryId("mc_child").build()));
        when(categoryRepository.findById("mc_child")).thenReturn(Optional.of(
                category("mc_child", "APPAREL_MEN", "男装", "mc_root", 2, ContentStatus.ENABLED)));
        when(categoryRepository.findById("mc_root")).thenReturn(Optional.of(
                category("mc_root", "APPAREL", "服饰", MallCategory.ROOT_PARENT_ID, 1,
                        ContentStatus.ENABLED)));

        MallProductCategoryView view = categoryAppService.productCategory("mp_1");

        assertEquals("APPAREL_MEN", view.getCategoryCode());
        assertEquals("服饰 / 男装", view.getCategoryPath());
        assertFalse(view.getCategoryPath().isEmpty());
    }

    private MallCategoryCmd cmd(String code, String name, String parentId, String status) {
        return MallCategoryCmd.builder()
                .categoryCode(code).name(name).parentId(parentId).sortNo(1)
                .status(status).operator("admin").build();
    }

    private MallCategory category(String categoryId, String code, String name, String parentId,
                                  int level, ContentStatus status) {
        return MallCategory.builder()
                .categoryId(categoryId).categoryCode(code).name(name).parentId(parentId)
                .level(level).sortNo(1).status(status).build();
    }
}
