package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallProductRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallPageView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductSummaryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallProductAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城商品管理。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/products")
public class MptMallProductController {

    private final MallProductAppService productAppService;

    /**
     * 商品分页（物理分页）
     *
     * @param status  上下架状态（可选）
     * @param keyword 标题/摘要关键字（可选）
     * @param page    页码（从 0 开始）
     * @param size    页大小
     * @return 商品摘要分页
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<MallPageView<MallProductSummaryView>> list(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(productAppService.search(status, keyword, page, size));
    }

    /**
     * 商品详情（编辑回显）
     *
     * @param productId 商品标识
     * @return 商品详情
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/{productId}")
    public ApiResponse<MallProductView> get(@PathVariable("productId") String productId) {
        return ApiResponse.ok(productAppService.get(productId));
    }

    /**
     * 新增商品（含多图与富文本详情）
     *
     * @param request 新增请求
     * @return 商品详情
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping
    public ApiResponse<MallProductView> create(@RequestBody @Valid MallProductRequest request) {
        return ApiResponse.ok(productAppService.create(
                MallWebAssembler.toCmd(null, request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改商品（乐观锁）
     *
     * @param productId 商品标识
     * @param request   修改请求
     * @return 商品详情
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{productId}")
    public ApiResponse<MallProductView> update(@PathVariable("productId") String productId,
                                               @RequestBody @Valid MallProductRequest request) {
        return ApiResponse.ok(productAppService.update(productId,
                MallWebAssembler.toCmd(productId, request, OperatorResolver.currentOperator())));
    }
}
