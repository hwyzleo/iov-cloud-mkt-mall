package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallChannelAppService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
 * MPT 频道管理契约测试（MKT-MALL-DSN-CR-001 §7 / US-006）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 频道管理契约")
class MptMallChannelControllerTest {

    private static final String BASE = "/api/mpt/mall/v1/channels";

    @Mock
    private MallChannelAppService channelAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MptMallChannelController(channelAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("频道列表契约")
    void 列表() throws Exception {
        when(channelAppService.list()).thenReturn(List.of(MallChannelView.builder()
                .channelCode("RECOMMEND").name("推荐").sortNo(10).status("ENABLED").build()));

        mockMvc.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].channelCode").value("RECOMMEND"))
                .andExpect(jsonPath("$.data[0].name").value("推荐"));
    }

    @Test
    @DisplayName("新增频道契约")
    void 新增() throws Exception {
        when(channelAppService.create(any())).thenReturn(MallChannelView.builder()
                .channelCode("NEWS").name("资讯").sortNo(30).status("ENABLED").build());

        mockMvc.perform(post(BASE).contentType("application/json")
                        .content("{\"channelCode\":\"NEWS\",\"name\":\"资讯\",\"sortNo\":30,\"status\":\"ENABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.channelCode").value("NEWS"));

        ArgumentCaptor<MallChannelCmd> captor = ArgumentCaptor.forClass(MallChannelCmd.class);
        verify(channelAppService).create(captor.capture());
        assertEquals("NEWS", captor.getValue().getChannelCode());
        assertEquals(30, captor.getValue().getSortNo());
    }

    @Test
    @DisplayName("修改频道契约")
    void 修改() throws Exception {
        when(channelAppService.update(eq("NEWS"), any())).thenReturn(MallChannelView.builder()
                .channelCode("NEWS").name("资讯2").status("DISABLED").build());

        mockMvc.perform(put(BASE + "/NEWS").contentType("application/json")
                        .content("{\"name\":\"资讯2\",\"sortNo\":31,\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));

        ArgumentCaptor<MallChannelCmd> captor = ArgumentCaptor.forClass(MallChannelCmd.class);
        verify(channelAppService).update(eq("NEWS"), captor.capture());
        assertEquals("NEWS", captor.getValue().getChannelCode());
    }

    @Test
    @DisplayName("管理端点必须声明权限点")
    void 权限点() throws Exception {
        assertPermission("list", GetMapping.class, "mkt:mall:query");
        assertPermission("create", PostMapping.class, "mkt:mall:add");
        assertPermission("update", PutMapping.class, "mkt:mall:edit");
        for (Method method : MptMallChannelController.class.getDeclaredMethods()) {
            if (method.getAnnotation(GetMapping.class) == null
                    && method.getAnnotation(PostMapping.class) == null
                    && method.getAnnotation(PutMapping.class) == null) {
                continue;
            }
            assertNotNull(method.getAnnotation(RequiresPermissions.class),
                    "管理端点缺少权限点: " + method.getName());
        }
    }

    private <T extends java.lang.annotation.Annotation> void assertPermission(String name,
                                                                              Class<T> mapping,
                                                                              String expected) throws Exception {
        Method method = java.util.Arrays.stream(MptMallChannelController.class.getDeclaredMethods())
                .filter(item -> item.getName().equals(name)).findFirst().orElseThrow();
        assertNotNull(method.getAnnotation(mapping), name + " 路由注解缺失");
        RequiresPermissions permission = method.getAnnotation(RequiresPermissions.class);
        assertNotNull(permission, name + " 权限点缺失");
        assertTrue(java.util.Arrays.asList(permission.value()).contains(expected),
                name + " 权限点不匹配");
    }
}
