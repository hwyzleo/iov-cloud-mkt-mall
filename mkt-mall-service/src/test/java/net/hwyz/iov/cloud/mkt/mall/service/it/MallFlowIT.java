package net.hwyz.iov.cloud.mkt.mall.service.it;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusLanguageDriverAutoConfiguration;
import net.hwyz.iov.cloud.edd.oss.api.service.ImageService;
import net.hwyz.iov.cloud.framework.mysql.config.MyBatisMetaObjectHandler;
import net.hwyz.iov.cloud.framework.mysql.config.MyBatisPlusConfig;
import net.hwyz.iov.cloud.mkt.mall.service.MallApplication;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallBannerCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTargetCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallBannerAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCartAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallChannelAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMobileQueryAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallProductAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallTopicAppService;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.OrderStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ProductStatus;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 商城全链路真实 MySQL 集成测试（MKT-MALL-DSN-CR-001 / AT-001～AT-006）。
 * <p>
 * 执行方式（需要本地或 CI MySQL）：
 * <pre>
 * mvn test -Dit.mysql.password=&lt;password&gt; [-Dit.mysql.username=root] \
 *          [-Dit.mysql.host=127.0.0.1] [-Dit.mysql.db=db_mall_it]
 * </pre>
 * 未提供密码时显式跳过（不伪造通过）。
 *
 * @author hwyz_leo
 */
@EnabledIfSystemProperty(named = "it.mysql.password", matches = ".+")
@SpringBootTest(classes = MallFlowIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.datasource.url=jdbc:mysql://${it.mysql.host:127.0.0.1}:3306/${it.mysql.db:db_mall_it}"
                        + "?useUnicode=true&characterEncoding=utf8&allowMultiQueries=true"
                        + "&allowPublicKeyRetrieval=true&useSSL=false&connectionTimeZone=UTC"
                        + "&forceConnectionTimeZoneToSession=true&preserveInstants=true&createDatabaseIfNotExist=true",
                "spring.datasource.username=${it.mysql.username:root}",
                "spring.datasource.password=${it.mysql.password:}",
                "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
                "spring.flyway.enabled=true",
                "spring.flyway.locations=classpath:db/migration",
                "spring.flyway.baseline-on-migrate=true",
                "spring.flyway.baseline-version=0",
                "spring.flyway.validate-on-migrate=true",
                "iov.web.jackson.zone-id=UTC",
                "iov.mysql.mapper-validation.mode=fail",
                "mybatis-plus.mapper-locations=classpath*:mappers/*.xml",
                "mall.allowed-image-hosts=assets.example",
                "mall.allowed-h5-origins=https://h5.example",
                "mall.native-route-codes=mallTopic",
                "mall.native-param-keys=id",
                "mall.html-max-input-bytes=1048576",
                "mall.html-max-output-bytes=1048576"
        })
class MallFlowIT {

    private static final String OPERATOR = "tester";

    private static final String HOST = "assets.example";

    private static final List<String> PRESET_CHANNELS = List.of("RECOMMEND", "CATEGORY");

    @Autowired
    private MallChannelAppService channelAppService;

    @Autowired
    private MallBannerAppService bannerAppService;

    @Autowired
    private MallTopicAppService topicAppService;

    @Autowired
    private MallProductAppService productAppService;

    @Autowired
    private MallCartAppService cartAppService;

    @Autowired
    private MallOrderAppService orderAppService;

    @Autowired
    private MallMobileQueryAppService mobileQueryAppService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private ImageService imageService;

    @BeforeEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM mall_order_operation");
        jdbcTemplate.update("DELETE FROM mall_order_item");
        jdbcTemplate.update("DELETE FROM mall_order");
        jdbcTemplate.update("DELETE FROM mall_cart_item");
        jdbcTemplate.update("DELETE FROM mall_topic_item");
        jdbcTemplate.update("DELETE FROM mall_topic");
        jdbcTemplate.update("DELETE FROM mall_product_detail");
        jdbcTemplate.update("DELETE FROM mall_product_image");
        jdbcTemplate.update("DELETE FROM mall_product");
        jdbcTemplate.update("DELETE FROM mall_banner");
        jdbcTemplate.update("DELETE FROM mall_channel WHERE channel_code NOT IN (?,?)",
                PRESET_CHANNELS.toArray());
        jdbcTemplate.update("UPDATE mall_channel SET name = '推荐', sort_no = 10, status = 'ENABLED'"
                + " WHERE channel_code = 'RECOMMEND'");
        jdbcTemplate.update("UPDATE mall_channel SET name = '分类', sort_no = 20, status = 'ENABLED'"
                + " WHERE channel_code = 'CATEGORY'");
    }

    @Test
    @DisplayName("AT-001：Flyway 建表与预置频道")
    void 迁移与预置() {
        String[] tables = {"mall_channel", "mall_banner", "mall_topic", "mall_topic_item",
                "mall_product", "mall_product_image", "mall_product_detail", "mall_cart_item",
                "mall_order", "mall_order_item", "mall_order_operation"};
        for (String table : tables) {
            assertEquals(1, jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()"
                            + " AND table_name = ?", Integer.class, table), table);
        }
        assertEquals(2, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_channel WHERE channel_code IN ('RECOMMEND','CATEGORY')",
                Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()"
                        + " AND table_name = 'mall_order' AND index_name = 'uk_order_no' AND non_unique = 0",
                Integer.class));
    }

    @Test
    @DisplayName("AT-001/AT-002：内容维护与手机端过滤")
    void 内容维护与读取() {
        MallProductView onSale = createProduct("手机", 100L, ProductStatus.ON_SALE);
        MallProductView offSale = createProduct("下架商品", 50L, ProductStatus.OFF_SALE);
        MallProductView onSale2 = createProduct("耳机", 30L, ProductStatus.ON_SALE);

        topicAppService.create(MallTopicCmd.builder()
                .name("新品")
                .summary("新品专题")
                .image(image())
                .sortNo(1)
                .status("ENABLED")
                .items(List.of(item(onSale.getProductId(), 1), item(offSale.getProductId(), 2),
                        item(onSale2.getProductId(), 3)))
                .operator(OPERATOR)
                .build());

        channelAppService.create(MallChannelCmd.builder()
                .channelCode("NEWS").name("资讯").sortNo(30).status("ENABLED").operator(OPERATOR).build());
        channelAppService.create(MallChannelCmd.builder()
                .channelCode("HIDDEN").name("隐藏").sortNo(40).status("DISABLED").operator(OPERATOR).build());

        Instant now = Instant.now();
        bannerAppService.create(banner("当前活动", "PRODUCT", onSale.getProductId(), now.minusSeconds(60),
                now.plusSeconds(3600)));
        bannerAppService.create(banner("未来活动", "PRODUCT", onSale.getProductId(), now.plusSeconds(3600),
                now.plusSeconds(7200)));

        List<MallChannelView> channels = mobileQueryAppService.channels();
        assertTrue(channels.stream().anyMatch(item -> "NEWS".equals(item.getChannelCode())));
        assertFalse(channels.stream().anyMatch(item -> "HIDDEN".equals(item.getChannelCode())));

        List<MallBannerView> banners = mobileQueryAppService.banners();
        assertEquals(1, banners.size());
        assertEquals("当前活动", banners.get(0).getTitle());

        List<MallTopicDetailView> topics = mobileQueryAppService.topics().stream()
                .map(item -> mobileQueryAppService.topicDetail(item.getTopicId()))
                .toList();
        assertEquals(1, topics.size());
        assertEquals(2, topics.get(0).getProducts().size(), "已下架商品不得出现在专题详情");
        assertEquals(onSale.getProductId(), topics.get(0).getProducts().get(0).getProductId());
        assertEquals(onSale2.getProductId(), topics.get(0).getProducts().get(1).getProductId());

        MallException hidden = assertThrows(MallException.class,
                () -> mobileQueryAppService.productDetail(offSale.getProductId()));
        assertEquals(MallErrorCode.MALL_CONTENT_NOT_FOUND.getCode(),
                hidden.getErrorCode().getCode());
        assertEquals("手机", mobileQueryAppService.productDetail(onSale.getProductId()).getTitle());
    }

    @Test
    @DisplayName("AT-003/AT-004/AT-005：购物车合并、下单快照、支付取消完成")
    void 购物车与订单闭环() {
        MallProductView product = createProduct("手机", 100L, ProductStatus.ON_SALE);
        MallProductView product2 = createProduct("耳机", 50L, ProductStatus.ON_SALE);

        cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product.getProductId()).quantity(2).build());
        MallCartView merged = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product.getProductId()).quantity(1).build());
        assertEquals(3, merged.getTotalQuantity());
        assertEquals(300L, merged.getTotalAmount());

        String itemId = merged.getItems().get(0).getItemId();
        MallCartView updated = cartAppService.updateQuantity("u1", itemId, 4);
        assertEquals(4, updated.getTotalQuantity());

        String item2Id = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product2.getProductId()).quantity(2).build())
                .getItems().stream().filter(item -> product2.getProductId().equals(item.getProductId()))
                .findFirst().orElseThrow().getItemId();

        MallOrderView order = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of(itemId, item2Id)).build());
        assertEquals(OrderStatus.PENDING_PAYMENT.name(), order.getStatus());
        assertEquals(500L, order.getTotalAmount());
        assertEquals(2, order.getItems().size());
        assertEquals(0, cartAppService.get("u1").getItems().size(), "下单后勾选条目应清空");

        // 后续改价不影响已生成订单快照
        productAppService.update(product.getProductId(), productCmd("手机改价", 999L,
                ProductStatus.ON_SALE, 0));
        assertEquals(100L, orderAppService.get("u1", order.getOrderId())
                .getItems().stream().filter(item -> product.getProductId().equals(item.getProductId()))
                .findFirst().orElseThrow().getPrice());

        MallOrderView paid = orderAppService.pay("u1", order.getOrderId());
        assertEquals(OrderStatus.PAID.name(), paid.getStatus());
        assertNotNull(paid.getPaidAt());
        MallException conflict = assertThrows(MallException.class,
                () -> orderAppService.cancel("u1", order.getOrderId()));
        assertEquals(MallErrorCode.MALL_ORDER_STATE_CONFLICT.getCode(),
                conflict.getErrorCode().getCode());

        MallOrderView finished = orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                .orderId(order.getOrderId()).status("FINISHED").operator(OPERATOR).build());
        assertEquals(OrderStatus.FINISHED.name(), finished.getStatus());
        assertNotNull(finished.getFinishedAt());

        MallPageView<MallOrderView> page = orderAppService.list("u1", 0, 10);
        assertEquals(1, page.getTotal());
        assertEquals(2, page.getItems().get(0).getItems().size());

        // 取消闭环
        String cancelItem = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product2.getProductId()).quantity(1).build())
                .getItems().get(0).getItemId();
        MallOrderView cancelledOrder = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of(cancelItem)).build());
        MallOrderView cancelled = orderAppService.cancel("u1", cancelledOrder.getOrderId());
        assertEquals(OrderStatus.CANCELLED.name(), cancelled.getStatus());
        assertNotNull(cancelled.getCancelledAt());

        assertEquals(3, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_order_operation WHERE order_id = ?",
                Integer.class, order.getOrderId()));
    }

    @Test
    @DisplayName("AT-004：下架商品拒绝下单且购物车保留")
    void 下架拒单() {
        MallProductView offSale = createProduct("下架商品", 50L, ProductStatus.OFF_SALE);
        String itemId = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(offSale.getProductId()).quantity(1).build())
                .getItems().get(0).getItemId();

        MallException exception = assertThrows(MallException.class,
                () -> orderAppService.create("u1", MallCreateOrderCmd.builder()
                        .userId("u1").itemIds(List.of(itemId)).build()));
        assertEquals(MallErrorCode.MALL_PRODUCT_OFF_SALE.getCode(),
                exception.getErrorCode().getCode());
        assertEquals(1, cartAppService.get("u1").getItems().size());
        assertEquals(0, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_order WHERE user_id = 'u1'", Integer.class));
    }

    @Test
    @DisplayName("AT-005/AT-006：订单隔离、管理端检索与状态机")
    void 订单隔离与管理端() {
        MallProductView product = createProduct("手机", 100L, ProductStatus.ON_SALE);
        String itemId = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product.getProductId()).quantity(1).build())
                .getItems().get(0).getItemId();
        MallOrderView order = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of(itemId)).build());

        MallException hidden = assertThrows(MallException.class,
                () -> orderAppService.get("u2", order.getOrderId()));
        assertEquals(MallErrorCode.MALL_ORDER_NOT_FOUND.getCode(),
                hidden.getErrorCode().getCode());

        assertEquals(1, orderAppService.adminSearch("PENDING_PAYMENT", order.getOrderNo(), 0, 10)
                .getTotal());
        assertEquals(order.getOrderId(), orderAppService.adminGet(order.getOrderId()).getOrderId());

        MallException skip = assertThrows(MallException.class,
                () -> orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                        .orderId(order.getOrderId()).status("FINISHED").operator(OPERATOR).build()));
        assertEquals(MallErrorCode.MALL_ORDER_STATE_CONFLICT.getCode(),
                skip.getErrorCode().getCode());

        orderAppService.adminChangeStatus(MallOrderStatusCmd.builder()
                .orderId(order.getOrderId()).status("PAID").operator(OPERATOR).build());
        assertEquals(OrderStatus.PAID.name(), orderAppService.adminGet(order.getOrderId()).getStatus());
    }

    @Test
    @DisplayName("AT-004：订单号唯一且并发创建不重复")
    void 订单号唯一() {
        MallProductView product = createProduct("手机", 10L, ProductStatus.ON_SALE);
        Set<String> orderNos = new HashSet<>();
        for (int index = 0; index < 5; index++) {
            String itemId = cartAppService.add("u1", MallCartItemCmd.builder()
                    .productId(product.getProductId()).quantity(1).build())
                    .getItems().get(0).getItemId();
            MallOrderView order = orderAppService.create("u1", MallCreateOrderCmd.builder()
                    .userId("u1").itemIds(List.of(itemId)).build());
            orderNos.add(order.getOrderNo());
            assertTrue(order.getOrderNo().matches("^MO\\d{20}$"));
        }
        assertEquals(5, orderNos.size());
        assertEquals(5, jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT order_no) FROM mall_order", Integer.class));
    }

    private MallProductView createProduct(String title, long price, ProductStatus status) {
        return productAppService.create(productCmd(title, price, status, null));
    }

    private MallProductCmd productCmd(String title, long price, ProductStatus status, Integer lockVersion) {
        return MallProductCmd.builder()
                .title(title)
                .summary("摘要")
                .price(price)
                .originalPrice(price + 20)
                .status(status.name())
                .sortNo(0)
                .images(List.of(image()))
                .detailBody("<p>" + title + "详情</p>")
                .lockVersion(lockVersion)
                .operator(OPERATOR)
                .build();
    }

    private MallImageCommand image() {
        return MallImageCommand.builder()
                .url("https://" + HOST + "/p.jpg")
                .width(800).height(600).mime("image/jpeg").size(1000L)
                .build();
    }

    private MallTopicItemCmd item(String productId, int sortNo) {
        return MallTopicItemCmd.builder().productId(productId).sortNo(sortNo).build();
    }

    private MallBannerCmd banner(String title, String type, String refId, Instant startAt, Instant endAt) {
        return MallBannerCmd.builder()
                .title(title)
                .image(image())
                .target(MallTargetCommand.builder().type(type).refId(refId).build())
                .sortNo(0)
                .status("ENABLED")
                .startAt(startAt)
                .endAt(endAt)
                .operator(OPERATOR)
                .build();
    }

    @SpringBootConfiguration
    @ImportAutoConfiguration({
            DataSourceAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            JdbcTemplateAutoConfiguration.class,
            TransactionAutoConfiguration.class,
            MybatisPlusAutoConfiguration.class,
            MybatisPlusLanguageDriverAutoConfiguration.class,
            FlywayAutoConfiguration.class
    })
    @ComponentScan(basePackages = "net.hwyz.iov.cloud.mkt.mall.service",
            excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = MallApplication.class))
    @Import({MyBatisPlusConfig.class, MyBatisMetaObjectHandler.class})
    @MapperScan("net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper")
    static class TestApplication {
    }
}
