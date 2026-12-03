package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import net.hwyz.iov.cloud.framework.web.context.SecurityContextHolder;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAddressCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallAddressAppService;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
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
 * 手机端收货地址 API 契约测试（MKT-MALL-DSN-CR-002 §3 / US-010）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("手机端商城 - 收货地址契约")
class MobileMallAddressControllerTest {

    private static final String BASE = "/api/mobile/mall/v1/addresses";

    private static final String BODY = "{\"receiverName\":\"张三\",\"phone\":\"13800001234\","
            + "\"province\":\"广东省\",\"city\":\"广州市\",\"district\":\"天河区\","
            + "\"detailAddress\":\"天河路 1 号\",\"tag\":\"家\",\"isDefault\":true}";

    @Mock
    private MallAddressAppService addressAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setUserId("u1");
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileMallAddressController(addressAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.remove();
    }

    @Test
    @DisplayName("地址列表默认在前且脱敏")
    void 列表() throws Exception {
        when(addressAppService.list("u1")).thenReturn(List.of(addressView(true), addressView(false)));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].isDefault").value(true))
                .andExpect(jsonPath("$.data[0].phone").value("138****1234"));
    }

    @Test
    @DisplayName("新增地址使用登录身份与请求字段")
    void 新增() throws Exception {
        when(addressAppService.create(eq("u1"), any())).thenReturn(addressView(true));

        mockMvc.perform(post(BASE).contentType("application/json").content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isDefault").value(true));

        ArgumentCaptor<MallAddressCmd> captor = ArgumentCaptor.forClass(MallAddressCmd.class);
        verify(addressAppService).create(eq("u1"), captor.capture());
        assertEquals("u1", captor.getValue().getUserId());
        assertEquals("张三", captor.getValue().getReceiverName());
        assertEquals("13800001234", captor.getValue().getPhone());
        assertTrue(captor.getValue().getIsDefault());
    }

    @Test
    @DisplayName("修改地址校验归属")
    void 修改() throws Exception {
        when(addressAppService.update(eq("u1"), eq("ma_1"), any())).thenReturn(addressView(true));

        mockMvc.perform(put(BASE + "/ma_1").contentType("application/json").content(BODY))
                .andExpect(status().isOk());

        ArgumentCaptor<MallAddressCmd> captor = ArgumentCaptor.forClass(MallAddressCmd.class);
        verify(addressAppService).update(eq("u1"), eq("ma_1"), captor.capture());
        assertEquals("ma_1", captor.getValue().getAddressId());
        assertEquals("u1", captor.getValue().getUserId());
    }

    @Test
    @DisplayName("删除默认地址返回重设结果")
    void 删除() throws Exception {
        when(addressAppService.delete("u1", "ma_1")).thenReturn(true);

        mockMvc.perform(delete(BASE + "/ma_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.addressId").value("ma_1"))
                .andExpect(jsonPath("$.data.hasDefault").value(true));
    }

    @Test
    @DisplayName("设默认地址契约")
    void 设默认() throws Exception {
        when(addressAppService.setDefault("u1", "ma_1")).thenReturn(addressView(true));

        mockMvc.perform(post(BASE + "/ma_1/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isDefault").value(true));
    }

    @Test
    @DisplayName("越权访问映射 404 / 106012，默认冲突映射 409 / 106013")
    void 错误映射() throws Exception {
        when(addressAppService.list("u1"))
                .thenThrow(new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND, "地址不存在"));
        mockMvc.perform(get(BASE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("106012"));

        when(addressAppService.create(eq("u1"), any()))
                .thenThrow(new MallException(MallErrorCode.MALL_ADDRESS_CONFLICT, "默认地址冲突"));
        mockMvc.perform(post(BASE).contentType("application/json").content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("106013"));
    }

    private MallAddressView addressView(boolean isDefault) {
        return MallAddressView.builder()
                .addressId("ma_1").receiverName("张三").phone("138****1234")
                .province("广东省").city("广州市").district("天河区")
                .detailAddress("天河路 1 号").tag("家").isDefault(isDefault)
                .build();
    }
}
