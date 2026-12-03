package net.hwyz.iov.cloud.mkt.mall.service.adapter.web.controller.mpt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.framework.common.bean.ApiResponse;
import net.hwyz.iov.cloud.framework.security.annotation.RequiresPermissions;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.assembler.MallWebAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.support.OperatorResolver;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallChannelCreateRequest;
import net.hwyz.iov.cloud.mkt.mall.service.adapter.web.vo.request.MallChannelUpdateRequest;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallChannelView;
import net.hwyz.iov.cloud.mkt.mall.service.application.service.MallChannelAppService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商城频道管理。
 *
 * @author hwyz_leo
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mpt/mall/v1/channels")
public class MptMallChannelController {

    private final MallChannelAppService channelAppService;

    /**
     * 查询全部频道
     *
     * @return 频道列表
     */
    @RequiresPermissions("mkt:mall:query")
    @GetMapping
    public ApiResponse<List<MallChannelView>> list() {
        return ApiResponse.ok(channelAppService.list());
    }

    /**
     * 新增频道（编码创建后不可变）
     *
     * @param request 新增请求
     * @return 频道视图
     */
    @RequiresPermissions("mkt:mall:add")
    @PostMapping
    public ApiResponse<MallChannelView> create(@RequestBody @Valid MallChannelCreateRequest request) {
        return ApiResponse.ok(channelAppService.create(
                MallWebAssembler.toCreateCmd(request, OperatorResolver.currentOperator())));
    }

    /**
     * 修改频道
     *
     * @param channelCode 频道编码
     * @param request     修改请求
     * @return 频道视图
     */
    @RequiresPermissions("mkt:mall:edit")
    @PutMapping("/{channelCode}")
    public ApiResponse<MallChannelView> update(@PathVariable("channelCode") String channelCode,
                                               @RequestBody @Valid MallChannelUpdateRequest request) {
        return ApiResponse.ok(channelAppService.update(channelCode,
                MallWebAssembler.toUpdateCmd(channelCode, request, OperatorResolver.currentOperator())));
    }
}
