package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mobile;

import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.handler.MallExceptionHandler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallImageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTargetView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMobileQueryAppService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 手机端商城内容只读 API 契约测试（MKT-MALL-DSN-CR-001 §6 / US-001、US-002）。
 *
 * @author hwyz_leo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("手机端商城 - 内容只读契约")
class MobileMallContentControllerTest {

    private static final String BASE = "/api/mobile/mall/v1";

    @Mock
    private MallMobileQueryAppService mobileQueryAppService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MobileMallContentController(mobileQueryAppService))
                .setControllerAdvice(new MallExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    @DisplayName("频道/轮播图/专题列表契约")
    void 列表() throws Exception {
        when(mobileQueryAppService.channels()).thenReturn(List.of(MallChannelView.builder()
                .channelCode("RECOMMEND").name("推荐").sortNo(10).build()));
        when(mobileQueryAppService.banners()).thenReturn(List.of(MallBannerView.builder()
                .bannerId("mb_1").title("活动")
                .image(MallImageView.builder().url("https://example.com/a.jpg").build())
                .target(MallTargetView.builder().type("TOPIC").refId("mt_1").build())
                .sortNo(0).build()));
        when(mobileQueryAppService.topics()).thenReturn(List.of(MallTopicView.builder()
                .topicId("mt_1").name("专题").sortNo(0).build()));

        mockMvc.perform(get(BASE + "/channels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].channelCode").value("RECOMMEND"));
        mockMvc.perform(get(BASE + "/banners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].target.type").value("TOPIC"));
        mockMvc.perform(get(BASE + "/topics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].topicId").value("mt_1"));
    }

    @Test
    @DisplayName("专题详情仅返回已上架商品")
    void 专题详情() throws Exception {
        when(mobileQueryAppService.topicDetail("mt_1")).thenReturn(MallTopicDetailView.builder()
                .topicId("mt_1").name("专题")
                .products(List.of(MallProductSummaryView.builder()
                        .productId("mp_1").title("商品").price(100L).status("ON_SALE").build()))
                .build());

        mockMvc.perform(get(BASE + "/topics/mt_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.products[0].productId").value("mp_1"));
    }

    @Test
    @DisplayName("商品详情包含多图与富文本")
    void 商品详情() throws Exception {
        when(mobileQueryAppService.productDetail("mp_1")).thenReturn(MallProductView.builder()
                .productId("mp_1").title("商品").price(100L).status("ON_SALE")
                .images(List.of(MallImageView.builder().url("https://example.com/a.jpg").build()))
                .detail(MallProductDetailView.builder().body("<p>详情</p>").build())
                .build());

        mockMvc.perform(get(BASE + "/products/mp_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.images[0].url").value("https://example.com/a.jpg"))
                .andExpect(jsonPath("$.data.detail.body").value("<p>详情</p>"));
    }
}
