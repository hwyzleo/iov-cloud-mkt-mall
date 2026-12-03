package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderItemView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
import org.junit.jupiter.api.AfterEach;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 手机端订单 API 契约测试（MKT-MALL-DSN-CR-001 §5、§6 / US-004、US-005）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("手机端商城 - 订单契约")
class MobileMallOrderControllerTest {

    private static final String BASE = "/api/mobile/mall/v1/orders";

    @Mock
    private MallOrderAppService orderAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setUserId("u1");
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileMallOrderController(orderAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.remove();
    }

    @Test
    @DisplayName("下单使用安全上下文身份与勾选条目")
    void 下单() throws Exception {
        when(orderAppService.create(any(), any())).thenReturn(orderView("PENDING_PAYMENT"));

        mockMvc.perform(post(BASE).contentType("application/json")
                        .content("{\"itemIds\":[\"mci_1\",\"mci_2\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_PAYMENT"));

        ArgumentCaptor<MallCreateOrderCmd> captor = ArgumentCaptor.forClass(MallCreateOrderCmd.class);
        verify(orderAppService).create(org.mockito.ArgumentMatchers.eq("u1"), captor.capture());
        assertEquals(List.of("mci_1", "mci_2"), captor.getValue().getItemIds());
        assertEquals("u1", captor.getValue().getUserId());
    }

    @Test
    @DisplayName("模拟支付/取消契约")
    void 支付取消() throws Exception {
        when(orderAppService.pay("u1", "mo_1")).thenReturn(orderView("PAID"));
        when(orderAppService.cancel("u1", "mo_1")).thenReturn(orderView("CANCELLED"));

        mockMvc.perform(post(BASE + "/mo_1/action/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAID"));
        mockMvc.perform(post(BASE + "/mo_1/action/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("我的订单分页与详情契约")
    void 查询() throws Exception {
        when(orderAppService.list("u1", 0, 10)).thenReturn(MallPageView.<MallOrderView>builder()
                .items(List.of(orderView("PAID"))).total(1).page(0).size(10).build());
        when(orderAppService.get("u1", "mo_1")).thenReturn(orderView("PAID"));

        mockMvc.perform(get(BASE).param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));
        mockMvc.perform(get(BASE + "/mo_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderId").value("mo_1"));
    }

    private MallOrderView orderView(String status) {
        return MallOrderView.builder()
                .orderId("mo_1").orderNo("MO20261203100000123456").userId("u1")
                .status(status).totalAmount(200L)
                .items(List.of(MallOrderItemView.builder()
                        .productId("mp_1").title("商品").price(100L).quantity(2).amount(200L).build()))
                .build();
    }
}
