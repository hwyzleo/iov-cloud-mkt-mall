package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MPT 订单管理契约测试（MKT-MALL-DSN-CR-001 §7 / US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 订单管理契约")
class MptMallOrderControllerTest {

    private static final String BASE = "/api/mpt/mall/v1/orders";

    @Mock
    private MallOrderAppService orderAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MptMallOrderController(orderAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("订单分页契约")
    void 列表() throws Exception {
        when(orderAppService.adminSearch("PAID", "MO1", 0, 10))
                .thenReturn(MallPageView.<MallOrderView>builder()
                        .items(List.of(orderView("PAID"))).total(1).page(0).size(10).build());

        mockMvc.perform(get(BASE).param("status", "PAID").param("orderNo", "MO1")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].status").value("PAID"));
    }

    @Test
    @DisplayName("订单详情契约")
    void 详情() throws Exception {
        when(orderAppService.adminGet("mo_1")).thenReturn(orderView("PAID"));
        mockMvc.perform(get(BASE + "/mo_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderId").value("mo_1"));
    }

    @Test
    @DisplayName("修改订单状态契约")
    void 修改状态() throws Exception {
        when(orderAppService.adminChangeStatus(any())).thenReturn(orderView("FINISHED"));
        mockMvc.perform(put(BASE + "/mo_1/status").contentType("application/json")
                        .content("{\"status\":\"FINISHED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FINISHED"));

        ArgumentCaptor<MallOrderStatusCmd> captor = ArgumentCaptor.forClass(MallOrderStatusCmd.class);
        verify(orderAppService).adminChangeStatus(captor.capture());
        assertEquals("mo_1", captor.getValue().getOrderId());
        assertEquals("FINISHED", captor.getValue().getStatus());
    }

    private MallOrderView orderView(String status) {
        return MallOrderView.builder()
                .orderId("mo_1").orderNo("MO20261203100000123456").userId("u1")
                .status(status).totalAmount(100L).build();
    }
}
