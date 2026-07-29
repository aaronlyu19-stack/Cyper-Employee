package cn.caijiajia.repayengine.controller;

import cn.caijiajia.repayengine.common.req.SoldRepayListReq;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.common.resp.SoldRepayRecordResp;
import cn.caijiajia.repayengine.common.resp.SoldRepayResultResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySubmitResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySuccessAmountResp;
import cn.caijiajia.repayengine.service.soldrepay.ISoldRepayApplyService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 出让订单还款控制器
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/sold/repay")
@Api("出让订单还款相关操作")
@Validated
public class SoldRepayApplyController {

    @Autowired
    private ISoldRepayApplyService soldRepayApplyService;

    /**
     * 提交出让订单还款申请
     *
     * @param req 还款申请请求
     * @return 还款申请响应
     */
    @ApiOperation("提交出让订单还款申请")
    @PostMapping(value = "/submit")
    public SoldRepaySubmitResp submitRepay(@Valid @RequestBody SoldRepaySubmitReq req) {
        return soldRepayApplyService.submitRepay(req);
    }

    /**
     * 查询还款结果
     *
     * @param uid          用户ID
     * @param repayApplyNo 还款申请编号
     * @return 还款结果
     */
    @ApiOperation("查询出让订单还款结果")
    @GetMapping(value = "/result")
    public SoldRepayResultResp queryResult(
            @ApiParam(value = "用户ID", required = true)
            @Valid @NotBlank(message = "用户ID不能为空")
            @RequestParam(value = "uid") String uid,

            @ApiParam(value = "还款申请编号", required = true)
            @Valid @NotBlank(message = "还款申请编号不能为空")
            @RequestParam(value = "repayApplyNo") String repayApplyNo) {

        return soldRepayApplyService.queryResult(uid, repayApplyNo);
    }

    /**
     * 分页查询还款记录列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @ApiOperation("分页查询出让订单还款记录")
    @PostMapping(value = "/list")
    public PagingResult<SoldRepayRecordResp> queryList(@Valid @RequestBody SoldRepayListReq req) {
        return soldRepayApplyService.queryList(req);
    }

    /**
     * 查询出让订单还款成功总金额
     *
     * @param uid     用户ID
     * @param orderNo 订单号
     * @return 还款成功总金额响应
     */
    @ApiOperation("查询出让订单还款成功总金额")
    @GetMapping(value = "/successAmount")
    public SoldRepaySuccessAmountResp querySuccessAmount(
            @ApiParam(value = "用户ID", required = true)
            @Valid @NotBlank(message = "用户ID不能为空")
            @RequestParam(value = "uid") String uid,

            @ApiParam(value = "订单号", required = true)
            @Valid @NotBlank(message = "订单号不能为空")
            @RequestParam(value = "orderNo") String orderNo) {

        return soldRepayApplyService.querySuccessAmount(uid, orderNo);
    }
}