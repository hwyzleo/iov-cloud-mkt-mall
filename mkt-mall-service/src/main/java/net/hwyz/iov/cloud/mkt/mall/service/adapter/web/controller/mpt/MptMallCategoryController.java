package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallCategoryRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallContentStatusRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallProductCategoryRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallProductCategoryView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallCategoryAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商城类目与商品类目归属管理。
 * <p>
 * MKT-MALL-DSN-CR-002 §5：类目树维护、启停与排序；商品归属唯一末级类目。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1")
public class MptMallCategoryController {

    private final MallCategoryAppService categoryAppService;

    /**
     * 类目树（含停用，一级在前）
     *
     * @return 类目树
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/categories")
    public ApiResponse<List<MallCategoryView>> tree() {
        return ApiResponse.ok(categoryAppService.adminTree());
    }

    /**
     * 新增类目（编码与父级创建后不可变）
     *
     * @param request 新增请求
     * @return 类目视图
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping("/categories")
    public ApiResponse<MallCategoryView> create(@RequestBody @Valid MallCategoryRequest request) {
        return ApiResponse.ok(categoryAppService.create(
                MallWebAssembler.toCmd(null, request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改类目（名称/排序/状态）
     *
     * @param categoryId 类目标识
     * @param request    修改请求
     * @return 类目视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/categories/{categoryId}")
    public ApiResponse<MallCategoryView> update(@PathVariable("categoryId") String categoryId,
                                                @RequestBody @Valid MallCategoryRequest request) {
        return ApiResponse.ok(categoryAppService.update(categoryId,
                MallWebAssembler.toCmd(categoryId, request, OperatorResolver.currentOperator())));
    }

    /**
     * 类目启停
     *
     * @param categoryId 类目标识
     * @param request    状态请求
     * @return 类目视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/categories/{categoryId}/status")
    public ApiResponse<MallCategoryView> changeStatus(@PathVariable("categoryId") String categoryId,
                                                      @RequestBody @Valid MallContentStatusRequest request) {
        return ApiResponse.ok(categoryAppService.changeStatus(categoryId,
                MallWebAssembler.toCmd(categoryId, request.getStatus(), OperatorResolver.currentOperator())));
    }

    /**
     * 商品类目归属（编辑回显）
     *
     * @param productId 商品标识
     * @return 类目归属
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/products/{productId}/category")
    public ApiResponse<MallProductCategoryView> productCategory(@PathVariable("productId") String productId) {
        return ApiResponse.ok(categoryAppService.productCategory(productId));
    }

    /**
     * 设置商品类目归属（唯一末级类目）
     *
     * @param productId 商品标识
     * @param request   归属请求
     * @return 类目归属
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/products/{productId}/category")
    public ApiResponse<MallProductCategoryView> assignProductCategory(
            @PathVariable("productId") String productId,
            @RequestBody @Valid MallProductCategoryRequest request) {
        return ApiResponse.ok(categoryAppService.assignProductCategory(productId,
                MallWebAssembler.toCmd(productId, request, OperatorResolver.currentOperator())));
    }
}
