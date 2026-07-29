package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.bo.config.LogMonitorConfigBo;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.v2.req.repay.BankIncomeTrialReq;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.BankIncomeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialVirtuallyReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialVirtuallyRespV3;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogFlag;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author yinjiaqi
 * @Date 2020/5/8 19:15
 */
@RestController
@Slf4j
public class RepaymentTrialController {

    @Autowired
    private RepaymentTrialService repaymentTrialService;

    @Autowired
    private RepayTrialBizFlowService repayTrialBizFlowService;
    @Autowired
    private Configs configs;

    /**
     * 还款试算
     *
     * @param repaymentTrialReqV2
     * @return
     */
    @PostMapping(value = "/repaymentTrial/v2")
    @ApiOperation(value = "还款试算接口")
    public RepaymentTrialRespV2 repaymentTrial(@Valid @RequestBody RepaymentTrialReqV2 repaymentTrialReqV2) {
        return repaymentTrialService.repaymentTrialV2(repaymentTrialReqV2);
    }

    /**
     * 入账试算
     *
     * @param incomeTrialReqV2
     * @return
     */
    @PostMapping(value = "/repayIncomeTrial/v2")
    @ApiOperation(value = "入账试算接口")
    public IncomeTrialRespV2 incomeTrial(@Valid @RequestBody IncomeTrialReqV2 incomeTrialReqV2){
        return repaymentTrialService.incomeTrialV2(incomeTrialReqV2);
    }

    @PostMapping(value = "/refundTrial/v2")
    @ApiOperation(value = "退款试算")
    @FlowNode(nodeId = Constants.HEAVY_REFUND_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public RefundTrialRespV2 refundTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) @Valid @RequestBody RefundTrialReqV2 refundTrialReqV2) {
        return repaymentTrialService.refundTrial(refundTrialReqV2);
    }

    @PostMapping(value = "/repayIncomeTrial/bank")
    @ApiOperation(value = "资方入账试算接口")
    public BankIncomeTrialResp bankIncomeTrial(@Valid @RequestBody BankIncomeTrialReq bankIncomeTrialReq){
        return repaymentTrialService.bankIncomeTrial(bankIncomeTrialReq);
    }


    /**
     * 变动点
     * 1.试算金额统一改为试算单形式（格式和之前入账试算类似）
     * 2.入账最外层增加trialType字段，试算类型，
     * byAmount：根据传入的还款金额计算（还款提交后的试算），
     * byPlan:上游不用关心还款金额（还款提交前的试算）
     * 3.试算时溢缴款作为一个单独的还款单，并且还款单order为1（优先级最高），试算时有溢缴款的情况下传入
     * 4.试算改为每次只支持传入一个优惠券来试算，如有多个优惠券，调用多次接口
     * 5.响应结果以还款单维度，返回每个还款单实际还款金额，优惠券调减金额
     * 6.响应最外层增加订单信息，已订单号维度返回订单的每个分期、各个成分试算后应收、剩余待还、本次还款金额、优惠券调减金额
     * 7.大地、头条试算逻辑本次先不动
     * 8.内部调用loancore查询订单信息
     *
     * @param repaymentTrialReqV3
     * @return
     */
    @PostMapping(value = "/repaymentTrial/v3")
    @ApiOperation(value = "还款试算接口")
    @HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
    public RepaymentTrialRespV3 repayTrial(@Valid @RequestBody RepaymentTrialReqV3 repaymentTrialReqV3){
        RepaymentTrialRespV3 respV3 = repayTrialBizFlowService.orderRepayTrial(repaymentTrialReqV3);
        logRepay(respV3);
        return respV3;
    }

    private void logRepay(RepaymentTrialRespV3 respV3){
        try {
            LogFlag logFlag = configs.getLogFlag();
            boolean ok = respV3.getOrderResultMap().values().stream().anyMatch(it -> logCondition(logFlag, it));
            if (ok) {
                log.info("repayTrial {}", JSON.toJSON(respV3));
            }
        } catch (Exception e) {
            log.warn("logRepay error.");
        }
    }

    /**
     * 判断是否满足打印条件
     *
     * @param logFlag logFlag
     * @param orderResult orderResult
     * @return 是否打印日志
     */
    private boolean logCondition(LogFlag logFlag, RepaymentOrderResult orderResult){
        return  logFlag.getRepayLogOrders().contains(orderResult.getOrderNo())
                || logFlag.getRepayLogRepayTxnModel().contains(orderResult.getRepayTxnModel().name());
    }

    @PostMapping(value = "/repaymentTrial/bill/v3")
    @ApiOperation(value = "账期制还款试算接口")
    public BillRepaymentTrialResp billRepayTrial(@Valid @RequestBody BillRepaymentTrialReq billRepaymentTrialReq){
        return repayTrialBizFlowService.billRepayTrial(billRepaymentTrialReq);
    }

    @PostMapping(value = "/repaymentTrial/virtually/v3")
    @ApiOperation(value = "订单制虚拟还款试算")
    public RepaymentTrialVirtuallyRespV3 virtuallyRepayTrial(@Valid @RequestBody RepaymentTrialVirtuallyReqV3 virtuallyReqV3){
        return repayTrialBizFlowService.orderVirtuallyRepayTrial(virtuallyReqV3);
    }

}
