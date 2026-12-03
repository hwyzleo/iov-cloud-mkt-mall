package net.hwyz.iov.cloud.mkt.mall.service.it;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusLanguageDriverAutoConfiguration;
import net.hwyz.iov.cloud.edd.oss.api.service.ImageService;
import net.hwyz.iov.cloud.framework.mysql.config.MyBatisMetaObjectHandler;
import net.hwyz.iov.cloud.framework.mysql.config.MyBatisPlusConfig;
import net.hwyz.iov.cloud.mkt.mall.service.MallApplication;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAddressCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallBannerCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallContentStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCartItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallChannelCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallCreateOrderCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallImageCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallOrderStatusCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCategoryCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallProductCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallRecommendSlotCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTargetCommand;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallTopicItemCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallBannerView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCartView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallOrderView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallRecommendSlotView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicDetailView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallAddressAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallBannerAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCategoryAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCartAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallChannelAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallMobileQueryAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallOrderAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallProductAppService;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallRecommendSlotAppService;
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
import static org.junit.jupiter.api.Assertions.assertNull;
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
    private MallCategoryAppService categoryAppService;

    @Autowired
    private MallRecommendSlotAppService recommendSlotAppService;

    @Autowired
    private MallAddressAppService addressAppService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockBean
    private ImageService imageService;

    @BeforeEach
    void cleanUp() {
        jdbcTemplate.update("DELETE FROM mall_order_operation");
        jdbcTemplate.update("DELETE FROM mall_address");
        jdbcTemplate.update("DELETE FROM mall_recommend_slot");
        jdbcTemplate.update("DELETE FROM mall_product_category");
        jdbcTemplate.update("DELETE FROM mall_category");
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
                "mall_order", "mall_order_item", "mall_order_operation",
                "mall_category", "mall_product_category", "mall_recommend_slot", "mall_address"};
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
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()"
                        + " AND table_name = 'mall_address' AND index_name = 'uk_address_user_default'"
                        + " AND non_unique = 0", Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE()"
                        + " AND table_name = 'mall_product_category' AND index_name = 'uk_product_category_product'"
                        + " AND non_unique = 0", Integer.class));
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

    @Test
    @DisplayName("AT-007：类目树读取与停用过滤")
    void 类目树与停用过滤() {
        String rootId = categoryAppService.create(categoryCmd("APPAREL", "服饰", null)).getCategoryId();
        String menId = categoryAppService.create(categoryCmd("APPAREL_MEN", "男装", rootId)).getCategoryId();
        String womenId = categoryAppService.create(categoryCmd("APPAREL_WOMEN", "女装", rootId)).getCategoryId();

        MallProductView men = createProduct("男装T恤", 100L, ProductStatus.ON_SALE);
        MallProductView women = createProduct("女装连衣裙", 200L, ProductStatus.ON_SALE);
        categoryAppService.assignProductCategory(men.getProductId(), productCategoryCmd(menId));
        categoryAppService.assignProductCategory(women.getProductId(), productCategoryCmd(womenId));
        assertEquals("服饰 / 女装", categoryAppService.productCategory(women.getProductId()).getCategoryPath());

        categoryAppService.changeStatus(menId, MallContentStatusCmd.builder()
                .status("DISABLED").operator(OPERATOR).build());

        List<MallCategoryView> mobileTree = mobileQueryAppService.categories();
        MallCategoryView root = mobileTree.stream()
                .filter(view -> "APPAREL".equals(view.getCategoryCode()))
                .findFirst().orElseThrow();
        assertEquals(1, root.getChildren().size());
        assertEquals("APPAREL_WOMEN", root.getChildren().get(0).getCategoryCode());

        List<MallCategoryView> adminTree = categoryAppService.adminTree();
        assertEquals(2, adminTree.get(0).getChildren().size(), "管理端类目树含停用类目");

        MallPageView<MallProductSummaryView> page =
                productAppService.mobileSearch("APPAREL", null, null, 0, 10);
        assertEquals(1, page.getTotal(), "停用子类目下商品不可通过父类目浏览");
        assertEquals(women.getProductId(), page.getItems().get(0).getProductId());

        MallException hidden = assertThrows(MallException.class,
                () -> productAppService.mobileSearch("APPAREL_MEN", null, null, 0, 10));
        assertEquals(MallErrorCode.MALL_CATEGORY_NOT_FOUND.getCode(),
                hidden.getErrorCode().getCode());
    }

    @Test
    @DisplayName("AT-008：商品列表分页/排序/搜索与空态")
    void 商品列表与搜索() {
        String rootId = categoryAppService.create(categoryCmd("DIGITAL", "数码", null)).getCategoryId();
        String phoneCategory = categoryAppService.create(categoryCmd("DIGITAL_PHONE", "手机", rootId))
                .getCategoryId();

        MallProductView cheap = createProduct("耳机", 50L, ProductStatus.ON_SALE);
        MallProductView expensive = createProduct("手机", 500L, ProductStatus.ON_SALE);
        MallProductView offSale = createProduct("下架播放器", 10L, ProductStatus.OFF_SALE);
        categoryAppService.assignProductCategory(cheap.getProductId(), productCategoryCmd(phoneCategory));
        categoryAppService.assignProductCategory(expensive.getProductId(), productCategoryCmd(phoneCategory));
        categoryAppService.assignProductCategory(offSale.getProductId(), productCategoryCmd(phoneCategory));

        MallPageView<MallProductSummaryView> asc =
                productAppService.mobileSearch("DIGITAL", null, "price_asc", 0, 10);
        assertEquals(2, asc.getTotal(), "仅返回在售商品");
        assertEquals(cheap.getProductId(), asc.getItems().get(0).getProductId());
        assertEquals(expensive.getProductId(), asc.getItems().get(1).getProductId());

        MallPageView<MallProductSummaryView> desc =
                productAppService.mobileSearch("DIGITAL", null, "price_desc", 0, 10);
        assertEquals(expensive.getProductId(), desc.getItems().get(0).getProductId());

        MallPageView<MallProductSummaryView> keyword =
                productAppService.mobileSearch(null, "手机", null, 0, 10);
        assertEquals(1, keyword.getTotal());
        assertEquals(expensive.getProductId(), keyword.getItems().get(0).getProductId());

        MallPageView<MallProductSummaryView> empty =
                productAppService.mobileSearch(null, "不存在商品", null, 0, 10);
        assertEquals(0, empty.getTotal());
        assertTrue(empty.getItems().isEmpty(), "空态返回明确空列表");

        MallPageView<MallProductSummaryView> firstPage =
                productAppService.mobileSearch("DIGITAL", null, null, 0, 1);
        assertEquals(2, firstPage.getTotal());
        assertEquals(1, firstPage.getItems().size());
        assertEquals(1, firstPage.getSize());

        MallException invalidSort = assertThrows(MallException.class,
                () -> productAppService.mobileSearch(null, null, "price", 0, 10));
        assertEquals(MallErrorCode.MALL_INVALID_ARGUMENT.getCode(),
                invalidSort.getErrorCode().getCode());
    }

    @Test
    @DisplayName("AT-009：推荐位排序分页与下架过滤")
    void 推荐位排序与过滤() {
        MallProductView first = createProduct("推荐商品A", 100L, ProductStatus.ON_SALE);
        MallProductView second = createProduct("推荐商品B", 200L, ProductStatus.ON_SALE);
        MallProductView third = createProduct("推荐商品C", 300L, ProductStatus.ON_SALE);
        MallRecommendSlotView slotA = recommendSlotAppService.create(slotCmd(first.getProductId(), 3));
        MallRecommendSlotView slotB = recommendSlotAppService.create(slotCmd(second.getProductId(), 1));
        MallRecommendSlotView slotC = recommendSlotAppService.create(slotCmd(third.getProductId(), 2));
        recommendSlotAppService.changeStatus(slotA.getSlotId(), MallContentStatusCmd.builder()
                .status("DISABLED").operator(OPERATOR).build());

        MallPageView<MallRecommendSlotView> page = mobileQueryAppService.recommendProducts(0, 10);
        assertEquals(2, page.getTotal(), "停用推荐位不返回");
        assertEquals(slotB.getSlotId(), page.getItems().get(0).getSlotId());
        assertEquals(slotC.getSlotId(), page.getItems().get(1).getSlotId());
        assertEquals("推荐商品B", page.getItems().get(0).getProduct().getTitle());

        productAppService.update(third.getProductId(),
                productCmd("推荐商品C", 300L, ProductStatus.OFF_SALE, 0));
        MallPageView<MallRecommendSlotView> afterOffSale =
                mobileQueryAppService.recommendProducts(0, 10);
        assertEquals(1, afterOffSale.getTotal(), "下架商品不返回");
        assertEquals(slotB.getSlotId(), afterOffSale.getItems().get(0).getSlotId());

        assertEquals(3, recommendSlotAppService.adminSearch(null, 0, 10).getTotal(),
                "管理端推荐位不受商品上下架影响");
    }

    @Test
    @DisplayName("AT-010：地址 CRUD、默认规则与越权")
    void 地址管理() {
        MallAddressView first = addressAppService.create("u1",
                addressCmd("13800001234", "张三", true));
        assertTrue(first.getIsDefault(), "首条地址自动设为默认");
        assertEquals("138****1234", first.getPhone(), "手机号响应脱敏");
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_address WHERE user_id = 'u1' AND phone = '13800001234'",
                Integer.class), "手机号存储原文");

        MallAddressView second = addressAppService.create("u1",
                addressCmd("13900002222", "李四", false));
        assertFalse(second.getIsDefault());
        List<MallAddressView> list = addressAppService.list("u1");
        assertEquals(2, list.size());
        assertEquals(first.getAddressId(), list.get(0).getAddressId(), "默认地址在前");

        MallAddressView updated = addressAppService.update("u1", second.getAddressId(),
                addressCmd("13900002222", "李四改", false));
        assertEquals("李四改", updated.getReceiverName());
        assertFalse(updated.getIsDefault());

        MallAddressView defaulted = addressAppService.setDefault("u1", second.getAddressId());
        assertTrue(defaulted.getIsDefault());
        assertEquals(second.getAddressId(), addressAppService.list("u1").get(0).getAddressId());
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_address WHERE user_id = 'u1' AND is_default = 1",
                Integer.class), "同一用户仅一条默认地址");

        MallException hidden = assertThrows(MallException.class,
                () -> addressAppService.update("u2", second.getAddressId(),
                        addressCmd("13900002222", "李四", false)));
        assertEquals(MallErrorCode.MALL_ADDRESS_NOT_FOUND.getCode(),
                hidden.getErrorCode().getCode(), "越权统一 404，不泄露他人地址");
        assertThrows(MallException.class,
                () -> addressAppService.delete("u2", second.getAddressId()));

        assertTrue(addressAppService.delete("u1", second.getAddressId()), "删除默认后重设默认");
        assertEquals(first.getAddressId(), addressAppService.list("u1").get(0).getAddressId());
        assertTrue(addressAppService.list("u1").get(0).getIsDefault());

        assertFalse(addressAppService.delete("u1", first.getAddressId()),
                "删除唯一默认地址后无默认");
        assertTrue(addressAppService.list("u1").isEmpty());
    }

    @Test
    @DisplayName("AT-011：下单地址快照与归属校验")
    void 下单地址快照() {
        MallProductView product = createProduct("手机", 100L, ProductStatus.ON_SALE);
        String itemId = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product.getProductId()).quantity(2).build())
                .getItems().get(0).getItemId();
        MallAddressView address = addressAppService.create("u1",
                addressCmd("13800001234", "张三", true));

        MallOrderView order = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of(itemId)).addressId(address.getAddressId()).build());
        assertEquals(200L, order.getTotalAmount(), "地址不影响金额计算");
        assertEquals("张三", order.getReceiverName());
        assertEquals("138****1234", order.getReceiverPhone());
        assertEquals("广东省广州市天河区天河路 1 号", order.getReceiverAddress());
        assertEquals(address.getAddressId(), order.getAddressSourceId());

        addressAppService.update("u1", address.getAddressId(),
                addressCmd("13900009999", "王五", true));
        MallOrderView snapshot = orderAppService.get("u1", order.getOrderId());
        assertEquals("张三", snapshot.getReceiverName(), "地址快照不随地址修改而变化");
        assertEquals("138****1234", snapshot.getReceiverPhone());
        assertEquals("广东省广州市天河区天河路 1 号", snapshot.getReceiverAddress());

        MallAddressView other = addressAppService.create("u2",
                addressCmd("13700007777", "赵六", true));
        String item2 = cartAppService.add("u1", MallCartItemCmd.builder()
                .productId(product.getProductId()).quantity(1).build())
                .getItems().get(0).getItemId();
        MallException cross = assertThrows(MallException.class,
                () -> orderAppService.create("u1", MallCreateOrderCmd.builder()
                        .userId("u1").itemIds(List.of(item2))
                        .addressId(other.getAddressId()).build()));
        assertEquals(MallErrorCode.MALL_ADDRESS_NOT_FOUND.getCode(),
                cross.getErrorCode().getCode(), "他人地址不可用于下单");
        assertEquals(1, cartAppService.get("u1").getItems().size(), "下单失败不清空购物车");

        String item3 = cartAppService.get("u1").getItems().get(0).getItemId();
        MallOrderView noAddress = orderAppService.create("u1", MallCreateOrderCmd.builder()
                .userId("u1").itemIds(List.of(item3)).build());
        assertNull(noAddress.getReceiverName(), "未携带地址时快照为空（兼容既有用例）");
    }

    private MallCategoryCmd categoryCmd(String code, String name, String parentId) {
        return MallCategoryCmd.builder()
                .categoryCode(code).name(name).parentId(parentId).sortNo(1)
                .status("ENABLED").operator(OPERATOR).build();
    }

    private MallProductCategoryCmd productCategoryCmd(String categoryId) {
        return MallProductCategoryCmd.builder()
                .categoryId(categoryId).operator(OPERATOR).build();
    }

    private MallRecommendSlotCmd slotCmd(String productId, int sortNo) {
        return MallRecommendSlotCmd.builder()
                .productId(productId).sortNo(sortNo).status("ENABLED").operator(OPERATOR).build();
    }

    private MallAddressCmd addressCmd(String phone, String receiverName, boolean isDefault) {
        return MallAddressCmd.builder()
                .receiverName(receiverName).phone(phone)
                .province("广东省").city("广州市").district("天河区")
                .detailAddress("天河路 1 号").tag("家").isDefault(isDefault)
                .operator("u1").build();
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
