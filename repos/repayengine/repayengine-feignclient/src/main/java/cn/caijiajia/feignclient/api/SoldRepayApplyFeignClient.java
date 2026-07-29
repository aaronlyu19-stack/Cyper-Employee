package cn.caijiajia.feignclient.api;

import cn.caijiajia.repayengine.common.api.constant.ServiceConstant;
import cn.caijiajia.repayengine.common.req.SoldRepayListReq;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.common.resp.SoldRepayRecordResp;
import cn.caijiajia.repayengine.common.resp.SoldRepayResultResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySubmitResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySuccessAmountResp;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 出让订单还款 FeignClient
 *
 * @author Claude Code
 * @date 2026-03-19
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL + "/sold/repay")
public interface SoldRepayApplyFeignClient {

    /**
     * 提交出让订单还款申请
     *
     * @param req 还款申请请求
     * @return 还款申请响应
     */
    @ApiOperation("提交出让订单还款申请")
    @PostMapping(value = "/submit")
    SoldRepaySubmitResp submitRepay(@Valid @RequestBody SoldRepaySubmitReq req);

    /**
     * 查询还款结果
     *
     * @param uid          用户ID
     * @param repayApplyNo 还款申请编号
     * @return 还款结果
     */
    @ApiOperation("查询出让订单还款结果")
    @GetMapping(value = "/result")
    SoldRepayResultResp queryResult(
            @ApiParam(value = "用户ID", required = true)
            @Valid @NotBlank(message = "用户ID不能为空")
            @RequestParam(value = "uid") String uid,

            @ApiParam(value = "还款申请编号", required = true)
            @Valid @NotBlank(message = "还款申请编号不能为空")
            @RequestParam(value = "repayApplyNo") String repayApplyNo);

    /**
     * 分页查询还款记录列表
     *
     * @param req 查询请求
     * @return 分页结果
     */
    @ApiOperation("分页查询出让订单还款记录")
    @PostMapping(value = "/list")
    PagingResult<SoldRepayRecordResp> queryList(@Valid @RequestBody SoldRepayListReq req);

    /**
     * 查询出让订单还款成功总金额
     *
     * @param uid     用户ID
     * @param orderNo 订单号
     * @return 还款成功总金额响应
     */
    @ApiOperation("查询出让订单还款成功总金额")
    @GetMapping(value = "/successAmount")
    SoldRepaySuccessAmountResp querySuccessAmount(
            @ApiParam(value = "用户ID", required = true)
            @Valid @NotBlank(message = "用户ID不能为空")
            @RequestParam(value = "uid") String uid,

            @ApiParam(value = "订单号", required = true)
            @Valid @NotBlank(message = "订单号不能为空")
            @RequestParam(value = "orderNo") String orderNo);
}