package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallRecommendSlotCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallRecommendSlotAppService;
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
 * MPT 推荐位管理契约测试（MKT-MALL-DSN-CR-002 §5 / US-009）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 推荐位管理契约")
class MptMallRecommendSlotControllerTest {

    private static final String BASE = "/api/mpt/mall/v1/recommend-slots";

    @Mock
    private MallRecommendSlotAppService recommendSlotAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new MptMallRecommendSlotController(recommendSlotAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("推荐位分页契约")
    void 列表() throws Exception {
        when(recommendSlotAppService.adminSearch("ENABLED", 0, 10))
                .thenReturn(MallPageView.<MallRecommendSlotView>builder()
                        .items(List.of(slotView())).total(1).page(0).size(10).build());

        mockMvc.perform(get(BASE).param("status", "ENABLED")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].productId").value("mp_1"))
                .andExpect(jsonPath("$.data.items[0].product.title").value("手机"));
    }

    @Test
    @DisplayName("新增推荐位透传商品/排序/状态")
    void 新增() throws Exception {
        when(recommendSlotAppService.create(any())).thenReturn(slotView());

        mockMvc.perform(post(BASE).contentType("application/json")
                        .content("{\"productId\":\"mp_1\",\"sortNo\":1,\"status\":\"ENABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.slotId").value("ms_1"));

        ArgumentCaptor<MallRecommendSlotCmd> captor = ArgumentCaptor.forClass(MallRecommendSlotCmd.class);
        verify(recommendSlotAppService).create(captor.capture());
        assertEquals("mp_1", captor.getValue().getProductId());
        assertEquals(1, captor.getValue().getSortNo());
    }

    @Test
    @DisplayName("修改推荐位契约")
    void 修改() throws Exception {
        when(recommendSlotAppService.update(eq("ms_1"), any())).thenReturn(slotView());

        mockMvc.perform(put(BASE + "/ms_1").contentType("application/json")
                        .content("{\"productId\":\"mp_1\",\"sortNo\":2,\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<MallRecommendSlotCmd> captor = ArgumentCaptor.forClass(MallRecommendSlotCmd.class);
        verify(recommendSlotAppService).update(eq("ms_1"), captor.capture());
        assertEquals("ms_1", captor.getValue().getSlotId());
        assertEquals(2, captor.getValue().getSortNo());
    }

    @Test
    @DisplayName("推荐位启停契约")
    void 启停() throws Exception {
        when(recommendSlotAppService.changeStatus(eq("ms_1"), any())).thenReturn(slotView());

        mockMvc.perform(put(BASE + "/ms_1/status").contentType("application/json")
                        .content("{\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.slotId").value("ms_1"));

        ArgumentCaptor<MallContentStatusCmd> captor = ArgumentCaptor.forClass(MallContentStatusCmd.class);
        verify(recommendSlotAppService).changeStatus(eq("ms_1"), captor.capture());
        assertEquals("DISABLED", captor.getValue().getStatus());
    }

    private MallRecommendSlotView slotView() {
        return MallRecommendSlotView.builder()
                .slotId("ms_1").productId("mp_1").sortNo(1).status("ENABLED")
                .product(MallProductSummaryView.builder()
                        .productId("mp_1").title("手机").price(100L).status("ON_SALE").build())
                .build();
    }
}
