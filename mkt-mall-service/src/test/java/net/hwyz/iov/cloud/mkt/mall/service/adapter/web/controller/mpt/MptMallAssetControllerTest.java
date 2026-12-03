package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.framework.security.annotation.Logical;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallAssetAppService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MPT 素材上传契约测试（§7：复用 EDD-OSS）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 素材上传契约")
class MptMallAssetControllerTest {

    private static final String BASE = "/api/mpt/mall/v1/assets";

    @Mock
    private MallAssetAppService assetAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MptMallAssetController(assetAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("申请与完成上传契约")
    void 上传() throws Exception {
        when(assetAppService.generate(any())).thenReturn(Map.of("objectId", "obj_1",
                "uploadUrl", "https://cos.example/put"));
        when(assetAppService.complete("obj_1")).thenReturn(Map.of("accessUrl", "https://assets.example/a.jpg"));

        mockMvc.perform(post(BASE + "/uploads").contentType("application/json")
                        .content("{\"originalFilename\":\"a.jpg\",\"contentType\":\"image/jpeg\",\"size\":1000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.objectId").value("obj_1"));
        mockMvc.perform(post(BASE + "/uploads/obj_1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessUrl").value("https://assets.example/a.jpg"));
        verify(assetAppService).complete("obj_1");
    }

    @Test
    @DisplayName("上传端点使用 add/edit 任一权限")
    void 权限点() throws Exception {
        for (Method method : MptMallAssetController.class.getDeclaredMethods()) {
            if (method.getAnnotation(PostMapping.class) == null) {
                continue;
            }
            RequiresPermissions permission = method.getAnnotation(RequiresPermissions.class);
            assertNotNull(permission, method.getName() + " 权限点缺失");
            assertEquals(Logical.OR, permission.logical());
            assertNotNull(Arrays.stream(permission.value())
                    .filter(value -> value.equals("mkt:mall:add") || value.equals("mkt:mall:edit"))
                    .findFirst().orElse(null), method.getName() + " 权限点不匹配");
        }
    }
}
