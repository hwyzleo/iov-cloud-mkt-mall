package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartItemView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCartAppService;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 手机端购物车 API 契约测试（MKT-MALL-DSN-CR-001 §4、§6 / US-003）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("手机端商城 - 购物车契约")
class MobileMallCartControllerTest {

    private static final String BASE = "/api/mobile/mall/v1/cart";

    @Mock
    private MallCartAppService cartAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setUserId("u1");
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileMallCartController(cartAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.remove();
    }

    @Test
    @DisplayName("购物车查询使用 CIAM 身份")
    void 查询() throws Exception {
        when(cartAppService.get("u1")).thenReturn(cartView());
        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalQuantity").value(2));
    }

    @Test
    @DisplayName("加购/改数量/移除契约")
    void 增删改() throws Exception {
        when(cartAppService.add(eq("u1"), any())).thenReturn(cartView());
        when(cartAppService.updateQuantity("u1", "mci_1", 3)).thenReturn(cartView());
        when(cartAppService.remove("u1", "mci_1")).thenReturn(cartView());

        mockMvc.perform(post(BASE + "/items").contentType("application/json")
                        .content("{\"productId\":\"mp_1\",\"quantity\":2}"))
                .andExpect(status().isOk());
        ArgumentCaptor<MallCartItemCmd> captor = ArgumentCaptor.forClass(MallCartItemCmd.class);
        verify(cartAppService).add(eq("u1"), captor.capture());
        assertEquals("mp_1", captor.getValue().getProductId());
        assertEquals(2, captor.getValue().getQuantity());

        mockMvc.perform(put(BASE + "/items/mci_1").contentType("application/json")
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk());
        verify(cartAppService).updateQuantity("u1", "mci_1", 3);

        mockMvc.perform(delete(BASE + "/items/mci_1"))
                .andExpect(status().isOk());
        verify(cartAppService).remove("u1", "mci_1");
    }

    @Test
    @DisplayName("未登录返回 401 与 106008")
    void 未登录() throws Exception {
        SecurityContextHolder.remove();
        when(cartAppService.get("")).thenThrow(new MallException(
                MallErrorCode.MALL_UNAUTHENTICATED, "购物车与订单操作需要登录"));

        mockMvc.perform(get(BASE))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("106008"));
    }

    private MallCartView cartView() {
        return MallCartView.builder()
                .items(List.of(MallCartItemView.builder()
                        .itemId("mci_1").productId("mp_1").title("商品").quantity(2).amount(200L).build()))
                .totalQuantity(2).totalAmount(200L).build();
    }
}
