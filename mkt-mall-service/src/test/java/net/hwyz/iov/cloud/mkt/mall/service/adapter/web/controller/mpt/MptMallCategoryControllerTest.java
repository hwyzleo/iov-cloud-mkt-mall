package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCategoryAppService;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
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
 * MPT 类目与商品类目归属契约测试（MKT-MALL-DSN-CR-002 §5 / US-007、US-009）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MPT 商城 - 类目管理契约")
class MptMallCategoryControllerTest {

    private static final String BASE = "/api/mpt/mall/v1";

    @Mock
    private MallCategoryAppService categoryAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MptMallCategoryController(categoryAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("类目树契约")
    void 类目树() throws Exception {
        when(categoryAppService.adminTree()).thenReturn(List.of(MallCategoryView.builder()
                .categoryId("mc_1").categoryCode("APPAREL").name("服饰").level(1).sortNo(1)
                .status("ENABLED")
                .children(List.of(MallCategoryView.builder()
                        .categoryId("mc_2").categoryCode("APPAREL_MEN").name("男装").level(2)
                        .parentId("mc_1").sortNo(1).status("DISABLED").children(List.of()).build()))
                .build()));

        mockMvc.perform(get(BASE + "/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].categoryCode").value("APPAREL"))
                .andExpect(jsonPath("$.data[0].children[0].status").value("DISABLED"));
    }

    @Test
    @DisplayName("新增类目透传编码/名称/父级/排序/状态")
    void 新增() throws Exception {
        when(categoryAppService.create(any())).thenReturn(MallCategoryView.builder()
                .categoryId("mc_2").categoryCode("APPAREL_MEN").name("男装").level(2).build());

        mockMvc.perform(post(BASE + "/categories").contentType("application/json")
                        .content("{\"categoryCode\":\"APPAREL_MEN\",\"name\":\"男装\","
                                + "\"parentId\":\"mc_1\",\"sortNo\":2,\"status\":\"ENABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryId").value("mc_2"));

        ArgumentCaptor<MallCategoryCmd> captor = ArgumentCaptor.forClass(MallCategoryCmd.class);
        verify(categoryAppService).create(captor.capture());
        assertEquals("APPAREL_MEN", captor.getValue().getCategoryCode());
        assertEquals("mc_1", captor.getValue().getParentId());
        assertEquals(2, captor.getValue().getSortNo());
    }

    @Test
    @DisplayName("修改类目契约")
    void 修改() throws Exception {
        when(categoryAppService.update(eq("mc_2"), any())).thenReturn(MallCategoryView.builder()
                .categoryId("mc_2").name("男装改").build());

        mockMvc.perform(put(BASE + "/categories/mc_2").contentType("application/json")
                        .content("{\"name\":\"男装改\",\"sortNo\":3,\"status\":\"ENABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("男装改"));

        ArgumentCaptor<MallCategoryCmd> captor = ArgumentCaptor.forClass(MallCategoryCmd.class);
        verify(categoryAppService).update(eq("mc_2"), captor.capture());
        assertEquals("mc_2", captor.getValue().getCategoryId());
        assertEquals(3, captor.getValue().getSortNo());
    }

    @Test
    @DisplayName("类目启停契约")
    void 启停() throws Exception {
        when(categoryAppService.changeStatus(eq("mc_2"), any())).thenReturn(MallCategoryView.builder()
                .categoryId("mc_2").status("DISABLED").build());

        mockMvc.perform(put(BASE + "/categories/mc_2/status").contentType("application/json")
                        .content("{\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));

        ArgumentCaptor<MallContentStatusCmd> captor = ArgumentCaptor.forClass(MallContentStatusCmd.class);
        verify(categoryAppService).changeStatus(eq("mc_2"), captor.capture());
        assertEquals("DISABLED", captor.getValue().getStatus());
    }

    @Test
    @DisplayName("商品类目归属读写契约")
    void 商品类目归属() throws Exception {
        when(categoryAppService.productCategory("mp_1")).thenReturn(MallProductCategoryView.builder()
                .productId("mp_1").categoryId("mc_2").categoryCode("APPAREL_MEN")
                .categoryName("男装").level(2).categoryPath("服饰 / 男装").build());
        when(categoryAppService.assignProductCategory(eq("mp_1"), any()))
                .thenReturn(MallProductCategoryView.builder()
                        .productId("mp_1").categoryId("mc_2").categoryPath("服饰 / 男装").build());

        mockMvc.perform(get(BASE + "/products/mp_1/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryPath").value("服饰 / 男装"));

        mockMvc.perform(put(BASE + "/products/mp_1/category").contentType("application/json")
                        .content("{\"categoryId\":\"mc_2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryId").value("mc_2"));

        ArgumentCaptor<MallProductCategoryCmd> captor = ArgumentCaptor.forClass(MallProductCategoryCmd.class);
        verify(categoryAppService).assignProductCategory(eq("mp_1"), captor.capture());
        assertEquals("mc_2", captor.getValue().getCategoryId());
        assertEquals("mp_1", captor.getValue().getProductId());
    }

    @Test
    @DisplayName("类目不可见映射 404 / 106011")
    void 类目不可见() throws Exception {
        when(categoryAppService.adminTree())
                .thenThrow(new MallException(MallErrorCode.MALL_CATEGORY_NOT_FOUND, "类目不存在"));

        mockMvc.perform(get(BASE + "/categories"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("106011"));
    }
}
