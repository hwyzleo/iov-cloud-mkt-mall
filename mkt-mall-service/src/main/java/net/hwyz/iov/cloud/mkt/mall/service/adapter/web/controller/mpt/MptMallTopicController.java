package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallTopicRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallTopicView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallTopicAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品专题管理。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/topics")
public class MptMallTopicController {

    private final MallTopicAppService topicAppService;

    /**
     * 查询全部专题（含条目）
     *
     * @return 专题列表
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<List<MallTopicView>> list() {
        return ApiResponse.ok(topicAppService.list());
    }

    /**
     * 查询专题详情（编辑回显）
     *
     * @param topicId 专题标识
     * @return 专题视图
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping("/{topicId}")
    public ApiResponse<MallTopicView> get(@PathVariable("topicId") String topicId) {
        return ApiResponse.ok(topicAppService.get(topicId));
    }

    /**
     * 新增专题（含人工排序商品）
     *
     * @param request 新增请求
     * @return 专题视图
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping
    public ApiResponse<MallTopicView> create(@RequestBody @Valid MallTopicRequest request) {
        return ApiResponse.ok(topicAppService.create(
                MallWebAssembler.toCmd(null, request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改专题（全量替换条目）
     *
     * @param topicId 专题标识
     * @param request 修改请求
     * @return 专题视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{topicId}")
    public ApiResponse<MallTopicView> update(@PathVariable("topicId") String topicId,
                                             @RequestBody @Valid MallTopicRequest request) {
        return ApiResponse.ok(topicAppService.update(topicId,
                MallWebAssembler.toCmd(topicId, request, OperatorResolver.currentOperator())));
    }
}
