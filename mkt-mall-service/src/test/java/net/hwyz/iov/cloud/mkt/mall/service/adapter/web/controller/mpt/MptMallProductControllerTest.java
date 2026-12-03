package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallImageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallProductAppService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MPT 商品管理契约测试（MKT-MALL-DSN-CR-001 §7 / US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 商品管理契约")
class MptMallProductControllerTest {

    private static final String BASE = "/api/mpt/mall/v1/products";

    @Mock
    private MallProductAppService productAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MptMallProductController(productAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("商品分页契约")
    void 列表() throws Exception {
        when(productAppService.search("ON_SALE", "手机", 0, 10))
                .thenReturn(MallPageView.<MallProductSummaryView>builder()
                        .items(List.of(MallProductSummaryView.builder()
                                .productId("mp_1").title("手机").price(100L)
                                .coverUrl("https://example.com/a.jpg").status("ON_SALE").build()))
                        .total(1).page(0).size(10).build());

        mockMvc.perform(get(BASE).param("status", "ON_SALE").param("keyword", "手机")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].productId").value("mp_1"));
    }

    @Test
    @DisplayName("商品详情契约")
    void 详情() throws Exception {
        when(productAppService.get("mp_1")).thenReturn(productView());
        mockMvc.perform(get(BASE + "/mp_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productId").value("mp_1"))
                .andExpect(jsonPath("$.data.images[0].url").value("https://example.com/a.jpg"))
                .andExpect(jsonPath("$.data.detail.body").value("<p>详情</p>"));
    }

    @Test
    @DisplayName("新增商品携带多图与富文本详情")
    void 新增() throws Exception {
        when(productAppService.create(any())).thenReturn(productView());
        String body = "{\"title\":\"手机\",\"summary\":\"摘要\",\"price\":100,\"originalPrice\":120,"
                + "\"status\":\"ON_SALE\",\"sortNo\":0,"
                + "\"images\":[{\"url\":\"https://example.com/a.jpg\",\"width\":800,\"height\":600,"
                + "\"mime\":\"image/jpeg\",\"size\":1000}],"
                + "\"detail\":{\"body\":\"<p>详情</p>\"}}";

        mockMvc.perform(post(BASE).contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productId").value("mp_1"));

        ArgumentCaptor<MallProductCmd> captor = ArgumentCaptor.forClass(MallProductCmd.class);
        verify(productAppService).create(captor.capture());
        assertEquals(1, captor.getValue().getImages().size());
        assertEquals("<p>详情</p>", captor.getValue().getDetailBody());
    }

    @Test
    @DisplayName("修改商品携带乐观锁版本")
    void 修改() throws Exception {
        when(productAppService.update(eq("mp_1"), any())).thenReturn(productView());
        String body = "{\"title\":\"手机\",\"price\":100,\"status\":\"OFF_SALE\",\"lockVersion\":1,"
                + "\"images\":[{\"url\":\"https://example.com/a.jpg\",\"width\":800,\"height\":600,"
                + "\"mime\":\"image/jpeg\",\"size\":1000}],"
                + "\"detail\":{\"body\":\"<p>详情</p>\"}}";

        mockMvc.perform(put(BASE + "/mp_1").contentType("application/json").content(body))
                .andExpect(status().isOk());

        ArgumentCaptor<MallProductCmd> captor = ArgumentCaptor.forClass(MallProductCmd.class);
        verify(productAppService).update(eq("mp_1"), captor.capture());
        assertEquals(1, captor.getValue().getLockVersion());
        assertEquals("mp_1", captor.getValue().getProductId());
    }

    private MallProductView productView() {
        return MallProductView.builder()
                .productId("mp_1").title("手机").price(100L).originalPrice(120L)
                .status("ON_SALE").sortNo(0).lockVersion(0)
                .images(List.of(MallImageView.builder()
                        .url("https://example.com/a.jpg").width(800).height(600)
                        .mime("image/jpeg").size(1000L).build()))
                .detail(MallProductDetailView.builder()
                        .contentType("text/html; charset=utf-8").body("<p>详情</p>").build())
                .build();
    }
}
