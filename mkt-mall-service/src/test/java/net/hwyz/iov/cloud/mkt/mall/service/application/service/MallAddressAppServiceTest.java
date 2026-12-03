package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAddressCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallAddressRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 收货地址应用服务单元测试（MKT-MALL-DSN-CR-002 §3 / US-010）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("收货地址应用服务")
class MallAddressAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallAddressRepository addressRepository;

    private MallAddressAppService addressAppService;

    @BeforeEach
    void setUp() {
        addressAppService = new MallAddressAppService(addressRepository,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("首条地址自动设为默认")
    void 首条默认() {
        when(addressRepository.countByUser("u1")).thenReturn(0L);

        MallAddressView view = addressAppService.create("u1", cmd("13800001234", null));

        assertTrue(view.getIsDefault());
        assertEquals("138****1234", view.getPhone());
        verify(addressRepository).insert(any(MallAddress.class));
        verify(addressRepository, never()).clearDefault(any(), any(), any());
    }

    @Test
    @DisplayName("显式设为默认时取消原默认")
    void 显式默认() {
        when(addressRepository.countByUser("u1")).thenReturn(1L);

        MallAddressView view = addressAppService.create("u1", cmd("13800001234", true));

        assertTrue(view.getIsDefault());
        verify(addressRepository).clearDefault(eq("u1"), eq("u1"), any());
        verify(addressRepository).insert(any(MallAddress.class));
    }

    @Test
    @DisplayName("手机号格式不合法返回 106001")
    void 手机号非法() {
        when(addressRepository.countByUser("u1")).thenReturn(0L);
        MallException exception = assertThrows(MallException.class,
                () -> addressAppService.create("u1", cmd("123", null)));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), exception.getErrorCode().getCode());
        verify(addressRepository, never()).insert(any());
    }

    @Test
    @DisplayName("地址列表默认在前且手机号脱敏")
    void 列表脱敏() {
        when(addressRepository.findByUser("u1")).thenReturn(List.of(
                address("ma_1", true), address("ma_2", false)));

        List<MallAddressView> views = addressAppService.list("u1");

        assertEquals(2, views.size());
        assertTrue(views.get(0).getIsDefault());
        assertEquals("138****1234", views.get(1).getPhone());
    }

    @Test
    @DisplayName("越权访问地址统一返回 106012")
    void 越权访问() {
        when(addressRepository.findByIdAndUser("ma_9", "u2")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class,
                () -> addressAppService.update("u2", "ma_9", cmd("13800001234", null)));
        assertEquals(MallErrorCode.MALL_ADDRESS_NOT_FOUND.getCode(), exception.getErrorCode().getCode());
        verify(addressRepository, never()).update(any());
    }

    @Test
    @DisplayName("修改地址保留默认标记")
    void 修改地址() {
        when(addressRepository.findByIdAndUser("ma_1", "u1"))
                .thenReturn(Optional.of(address("ma_1", true)));
        when(addressRepository.update(any())).thenReturn(1);

        MallAddressView view = addressAppService.update("u1", "ma_1", cmd("13900001111", null));

        assertTrue(view.getIsDefault());
        assertEquals("139****1111", view.getPhone());
        verify(addressRepository).update(any(MallAddress.class));
        verify(addressRepository, never()).clearDefault(any(), any(), any());
    }

    @Test
    @DisplayName("删除默认地址后自动重设最新一条为默认")
    void 删除默认重设() {
        when(addressRepository.findByIdAndUser("ma_1", "u1"))
                .thenReturn(Optional.of(address("ma_1", true)));
        when(addressRepository.delete("ma_1", "u1")).thenReturn(1);
        when(addressRepository.findLatestByUser("u1"))
                .thenReturn(Optional.of(address("ma_2", false)));
        when(addressRepository.markDefault(eq("ma_2"), eq("u1"), eq("u1"), any())).thenReturn(1);

        assertTrue(addressAppService.delete("u1", "ma_1"));
        verify(addressRepository).markDefault(eq("ma_2"), eq("u1"), eq("u1"), any());
    }

    @Test
    @DisplayName("删除唯一默认地址后无默认")
    void 删除唯一默认() {
        when(addressRepository.findByIdAndUser("ma_1", "u1"))
                .thenReturn(Optional.of(address("ma_1", true)));
        when(addressRepository.delete("ma_1", "u1")).thenReturn(1);
        when(addressRepository.findLatestByUser("u1")).thenReturn(Optional.empty());

        assertFalse(addressAppService.delete("u1", "ma_1"));
        verify(addressRepository, never()).markDefault(any(), any(), any(), any());
    }

    @Test
    @DisplayName("删除非默认地址不重设默认")
    void 删除非默认() {
        when(addressRepository.findByIdAndUser("ma_2", "u1"))
                .thenReturn(Optional.of(address("ma_2", false)));
        when(addressRepository.delete("ma_2", "u1")).thenReturn(1);
        when(addressRepository.findDefaultByUser("u1")).thenReturn(Optional.of(address("ma_1", true)));

        assertTrue(addressAppService.delete("u1", "ma_2"));
        verify(addressRepository, never()).clearDefault(any(), any(), any());
        verify(addressRepository, never()).markDefault(any(), any(), any(), any());
    }

    @Test
    @DisplayName("设默认地址取消原默认")
    void 设默认() {
        when(addressRepository.findByIdAndUser("ma_2", "u1"))
                .thenReturn(Optional.of(address("ma_2", false)));
        when(addressRepository.markDefault(eq("ma_2"), eq("u1"), eq("u1"), any())).thenReturn(1);

        MallAddressView view = addressAppService.setDefault("u1", "ma_2");

        assertTrue(view.getIsDefault());
        verify(addressRepository).clearDefault(eq("u1"), eq("u1"), any());
        verify(addressRepository).markDefault(eq("ma_2"), eq("u1"), eq("u1"), any());
    }

    @Test
    @DisplayName("已是默认地址时幂等返回")
    void 已默认幂等() {
        when(addressRepository.findByIdAndUser("ma_1", "u1"))
                .thenReturn(Optional.of(address("ma_1", true)));

        MallAddressView view = addressAppService.setDefault("u1", "ma_1");

        assertTrue(view.getIsDefault());
        verify(addressRepository, never()).clearDefault(any(), any(), any());
        verify(addressRepository, never()).markDefault(any(), any(), any(), any());
    }

    private MallAddressCmd cmd(String phone, Boolean isDefault) {
        return MallAddressCmd.builder()
                .userId("u1").receiverName("张三").phone(phone)
                .province("广东省").city("广州市").district("天河区")
                .detailAddress("天河路 1 号").tag("家").isDefault(isDefault)
                .operator("u1").build();
    }

    private MallAddress address(String addressId, boolean isDefault) {
        return MallAddress.builder()
                .addressId(addressId).userId("u1").receiverName("张三").phone("13800001234")
                .province("广东省").city("广州市").district("天河区")
                .detailAddress("天河路 1 号").tag("家").isDefault(isDefault)
                .build();
    }
}
