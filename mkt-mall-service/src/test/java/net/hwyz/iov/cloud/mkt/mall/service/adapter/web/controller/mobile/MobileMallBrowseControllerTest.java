package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMobileQueryAppService;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 手机端商城浏览/搜索/推荐 API 契约测试（MKT-MALL-DSN-CR-002 §2 / US-007～US-009）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("手机端商城 - 浏览/搜索/推荐契约")
class MobileMallBrowseControllerTest {

    private static final String BASE = "/api/mobile/mall/v1";

    @Mock
    private MallMobileQueryAppService mobileQueryAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileMallContentController(mobileQueryAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("类目树契约（一级含二级）")
    void 类目树() throws Exception {
        when(mobileQueryAppService.categories()).thenReturn(List.of(MallCategoryView.builder()
                .categoryId("mc_1").categoryCode("APPAREL").name("服饰").level(1).sortNo(1)
                .status("ENABLED")
                .children(List.of(MallCategoryView.builder()
                        .categoryId("mc_2").categoryCode("APPAREL_MEN").name("男装").level(2)
                        .parentId("mc_1").sortNo(1).status("ENABLED").children(List.of()).build()))
                .build()));

        mockMvc.perform(get(BASE + "/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].categoryCode").value("APPAREL"))
                .andExpect(jsonPath("$.data[0].children[0].categoryCode").value("APPAREL_MEN"));
    }

    @Test
    @DisplayName("商品列表透传类目/关键字/排序与分页")
    void 商品列表() throws Exception {
        when(mobileQueryAppService.products("APPAREL", "手机", "price_asc", 0, 10))
                .thenReturn(MallPageView.<MallProductSummaryView>builder()
                        .items(List.of(MallProductSummaryView.builder()
                                .productId("mp_1").title("手机").price(100L).status("ON_SALE").build()))
                        .total(1).page(0).size(10).build());

        mockMvc.perform(get(BASE + "/products")
                        .param("categoryCode", "APPAREL")
                        .param("keyword", "手机")
                        .param("sort", "price_asc")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].productId").value("mp_1"));

        verify(mobileQueryAppService).products("APPAREL", "手机", "price_asc", 0, 10);
    }

    @Test
    @DisplayName("推荐商品分页契约")
    void 推荐商品() throws Exception {
        when(mobileQueryAppService.recommendProducts(0, 10))
                .thenReturn(MallPageView.<MallRecommendSlotView>builder()
                        .items(List.of(MallRecommendSlotView.builder()
                                .slotId("ms_1").productId("mp_1").sortNo(1).status("ENABLED")
                                .product(MallProductSummaryView.builder()
                                        .productId("mp_1").title("手机").price(100L)
                                        .status("ON_SALE").build())
                                .build()))
                        .total(1).page(0).size(10).build());

        mockMvc.perform(get(BASE + "/recommend/products").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].slotId").value("ms_1"))
                .andExpect(jsonPath("$.data.items[0].product.productId").value("mp_1"));
    }

    @Test
    @DisplayName("类目不可见映射 404 / 106011")
    void 类目不可见() throws Exception {
        when(mobileQueryAppService.products("UNKNOWN", null, null, null, null))
                .thenThrow(new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND, "类目不存在"));

        mockMvc.perform(get(BASE + "/products").param("categoryCode", "UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("106011"));
    }
}
