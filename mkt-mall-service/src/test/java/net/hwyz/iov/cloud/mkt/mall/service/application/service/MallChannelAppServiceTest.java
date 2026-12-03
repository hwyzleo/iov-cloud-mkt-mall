package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallChannel;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallChannelRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 频道应用服务单元测试（MKT-MALL-DSN-CR-001 §3.1 / US-001、US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("频道应用服务")
class MallChannelAppServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");

    @Mock
    private MallChannelRepository channelRepository;

    private MallChannelAppService channelAppService;

    @BeforeEach
    void setUp() {
        channelAppService = new MallChannelAppService(channelRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("新增频道校验编码格式并写入审计字段")
    void 新增频道() {
        when(channelRepository.findByCode("RECOMMEND")).thenReturn(Optional.empty());
        MallChannelCmd cmd = MallChannelCmd.builder()
                .channelCode("RECOMMEND").name("推荐").sortNo(10).status("ENABLED").operator("admin").build();

        MallChannelView view = channelAppService.create(cmd);
        assertEquals("RECOMMEND", view.getChannelCode());
        assertEquals(NOW, view.getCreatedAt());
        verify(channelRepository).insert(any(MallChannel.class));
    }

    @Test
    @DisplayName("小写编码与重复编码拒绝")
    void 非法编码() {
        MallException lower = assertThrows(MallException.class, () -> channelAppService.create(
                MallChannelCmd.builder().channelCode("recommend").name("推荐").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), lower.getErrorCode().getCode());

        when(channelRepository.findByCode("RECOMMEND"))
                .thenReturn(Optional.of(MallChannel.builder().channelCode("RECOMMEND").build()));
        MallException duplicate = assertThrows(MallException.class, () -> channelAppService.create(
                MallChannelCmd.builder().channelCode("RECOMMEND").name("推荐").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(), duplicate.getErrorCode().getCode());
    }

    @Test
    @DisplayName("修改不存在频道返回 404")
    void 修改不存在() {
        when(channelRepository.findByCode("NONE")).thenReturn(Optional.empty());
        MallException exception = assertThrows(MallException.class, () -> channelAppService.update("NONE",
                MallChannelCmd.builder().name("无").operator("admin").build()));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                exception.getErrorCode().getCode());
    }

    @Test
    @DisplayName("手机端仅返回已启用频道")
    void 手机端列表() {
        when(channelRepository.findEnabled()).thenReturn(List.of(MallChannel.builder()
                .channelCode("RECOMMEND").name("推荐").sortNo(10).status(ContentStatus.ENABLED).build()));
        List<MallChannelView> views = channelAppService.mobileList();
        assertEquals(1, views.size());
        assertEquals("RECOMMEND", views.get(0).getChannelCode());
    }
}
