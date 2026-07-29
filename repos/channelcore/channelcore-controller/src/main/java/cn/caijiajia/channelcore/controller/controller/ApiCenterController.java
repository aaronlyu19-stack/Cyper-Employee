package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.*;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 生成API用
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Api(value = "生成API用")
@RestController
public class ApiCenterController {

    /**
     * 获取还款计划列表
     *
     * @param request 请求参数
     * @return 还款计划列表
     */
    @PostMapping("/api/lend/planList")
    public RepayPlanResp getPlanList(@RequestBody @Valid GetLendResultRequest request) {
        return null;
    }

    /**
     * 借款试算
     * @param trialRequest 借款试算请求
     * @return 借款试算结果
     */
    @PostMapping("/api/lend/trial")
    public LendTrialResponse lendTrial(@RequestBody @Valid LendTrialRequest trialRequest) {
        return null;
    }

    /**
     * 借款申请
     * @param applyRequest 借款申请请求
     * @return 借款申请结果
     */
    @PostMapping("/api/lend/submit")
    public LendAuditResponse lendSubmit(@RequestBody @Valid LendApplyRequest applyRequest) {
        return null;
    }

    /**
     * 借款查询
     * @param applyRequest 借款查询请求
     * @return 借款查询结果
     */
    @PostMapping("/api/lend/query")
    public LendResultResponse lendSubmit(@RequestBody @Valid GetLendResultRequest applyRequest) {
        return null;
    }

    /**
     * 还款同步
     * @param repaySubmitRequest 还款同步请求
     * @return 还款同步结果
     */
    @PostMapping("/api/repay/sync")
    public RepayResultResponse repaySync(@RequestBody @Valid RepaySubmitRequest repaySubmitRequest) {
        return null;
    }

    /**
     * 账务同步
     * @param loanSyncRequest 账务同步请求
     * @return 账务同步结果
     */
    @PostMapping("/api/loan/sync")
    public LoanSyncResponse loanSync(@RequestBody @Valid LoanSyncRequest loanSyncRequest) {
        return null;
    }

}
