package cn.caijiajia.repayengine.controller;

import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.service.refund.RefundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 通用退款接口
 *
 * @author wangtaotao
 * @date 2026/03/31
 */
@Slf4j
@RestController
@RequestMapping("/refund")
@Api("通用退款相关操作")
@Validated
public class RefundController {

    @Autowired
    private RefundService refundService;

    /**
     * 退款申请
     *
     * @param req 请求对象
     * @return 响应对象
     */
    @ApiOperation("退款申请")
    @PostMapping(value = "/apply")
    public RefundApplyResp refundApply(@Valid @RequestBody RefundApplyReq req) {
        return refundService.refundApply(req);
    }

    @ApiOperation("批量退款申请")
    @PostMapping(value = "/batchApply")
    public BatchRefundApplyResp batchRefundApply(@Valid @RequestBody BatchRefundApplyReq req) {
        return refundService.batchRefundApply(req);
    }
}