package cn.caijiajia.fundcore.service.jointloan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.clearing.jointloan.ClearingSubLoanRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.JointLoanIncomeDetailBO;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanRepayTrialBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.jointloan.ClearingSubLoanRepaySuccessService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.FundStandardRepaySuccessServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptRepository;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.result.AbstractRepayResultService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 联合贷还款服务类，提供联合贷还款试算和还款成功处理的相关功能
 *
 * @author 黄士民
 * @date 2025/6/1 17:06
 */
@Service
public class JointLoanRepayService extends AbstractRepayResultService {


    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ClearingSubLoanRepaySuccessService clearingSubLoanRepaySuccess;

    @Autowired
    private CreditLimitService creditLimitService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SubLoanReceiptRepository subLoanReceiptRepository;
    @Autowired
    private JointLoanService jointLoanService;
    private static final String JOINT_ASSET = "jointAssetId";



    /**
     * 联合贷还款试算方法
     *
     * @param repayTransBo 还款交易业务对象
     */
    public void jointLoanRepayTrial(RepayTransBo repayTransBo) {
        // 调用资金网关适配器发送还款试算请求
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getLeadBank(),
                TransCodeEnum.REPAY_TRIAL,
                JSON.toJSONString(repayTransBo),
                RepayTrialResp.class);
        // 将还款试算响应设置到还款交易业务对象中
        repayTransBo.setRepayTrialResp(repayTrialResp);
        // 从还款试算响应中获取试算金额并设置到还款交易业务对象中
        repayTransBo.setAmount(repayTrialResp != null && repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);
        // 试算后，进行试算校验，校验异常会抛错处理，包含校验两个子借据试算总额  = 总借据试算总额
        fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
    }

    /**
     * 还款成功处理方法，使用事务管理，发生异常时回滚
     *
     * @param successResult 交易结果
     * @param repayTransBo  还款交易业务对象
     * @return 处理状态枚举
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public StatusEnum fundStandardHandleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo) {
        // 查询联合贷子借据分账明细
//        RepayPlanStoreResult jointLoanRepayPlanResult = fundGatewayAdaptor.sendMsg(repayTransBo.getLeadBank(),
//                TransCodeEnum.PAYMENT_QUERY,
//                JSON.toJSONString(repayTransBo),
//                RepayPlanStoreResult.class);


        // 从还款交易业务对象中获取还款结果
        RepayResult repayResult = repayTransBo.getRepayResult();
        // 获取还款计划编号列表，若还款结果中没有则从还款请求的分期计划中获取
        List<Integer> planNos = Optional.ofNullable(repayResult.getPlanNos())
                .orElse(Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        // 从还款请求中获取订单编号
        String orderNo = repayTransBo.getRepayReq().getOrderNo();

        try {
            // 判断分期是否已结清，若未结清则更新分期计划、分期订单和还款计划
            if (!stagePlanService.isStagePlanFundPayOff(orderNo, planNos)) {
                // 更新 stagePlan, stageOrder, repayPlan
                fundStandardRepaySuccessService.updateStagePlanFundStatus(repayResult, repayTransBo);
            }
            // 通过二清还款处理器工厂找到还款成功处理器并处理二清还款成功上下文
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
            // 构建联合贷子借据二清还款成功上下文
            // 根据订单编号获取分期订单信息，包含大字段数据
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
            ClearingSubLoanRepaySuccessContext subLoanRepaySuccessContext = ClearingSubLoanRepaySuccessContext.builder()
                    .repayTransBo(repayTransBo).stageOrder(stageOrder).build();
            if (stageOrder.getFundStatus().equals(StagePlanStatusEnum.PAY_OFF.name())) {
                subLoanReceiptRepository.updateFundStatus2PayOff(stageOrder);
            }

            // 资方联合贷，返回的拆分明细不为空，则设置试算结果
            if (jointLoanService.isOtherJointLoan(stageOrder.getFund(), stageOrder.getUid(), stageOrder.getAssetId())
                    && CollectionUtils.isNotEmpty(repayResult.getFundJointLoanSplitInfos())) {
                fundRepayTrialRespBuilder(repayResult, repayTransBo);
            }

            // 处理联合贷子借据二清还款成功
            clearingSubLoanRepaySuccess.clearingSubLoanRepaySuccess(subLoanRepaySuccessContext);
            // 还款成功后通过事件刷新可用额度
            creditLimitService.updateCreditLimitByEventListener(repayTransBo.getBank(), repayTransBo.getUid(), "handleFundSuccess", repayTransBo.getAssetId());
        } catch (Exception e) {
            // 捕获异常后重新抛出
            throw e;
        }

        return StatusEnum.SUCCESS;
    }

    /**
     * 处理资方联合贷子借据分账信息
     * @param repayResult 还款结果
     */
    private void fundRepayTrialRespBuilder(RepayResult repayResult, RepayTransBo repayTransBo) {
        List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList = new ArrayList<>();
        List<RepayResult.SplitInfo> fundJointLoanSplitInfos = repayResult.getFundJointLoanSplitInfos();
        for (RepayResult.SplitInfo fundJointLoanSplitInfo : fundJointLoanSplitInfos) {
            SubLoanRepayTrialBo subLoanRepayTrialBo = SubLoanRepayTrialBo.builder()
                    .subFund(fundJointLoanSplitInfo.getSubFund())
                    .subAssetId(fundJointLoanSplitInfo.getSubAssetId())
                    .subLoanReceiptNo(fundJointLoanSplitInfo.getSubLoanNo())
                    .trialAmount(BigDecimal.valueOf(fundJointLoanSplitInfo.getSplitAmount())).build();
            jointLoanSubLoanRepayTrialList.add(subLoanRepayTrialBo);
        }

        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        if (repayTrialResp != null) {
            repayTrialResp.setJointLoanSubLoanRepayTrialList(jointLoanSubLoanRepayTrialList);
        } else {
            // 使用子试算结果汇总
            BigDecimal totalAmt = jointLoanSubLoanRepayTrialList.stream().map(SubLoanRepayTrialBo::getTrialAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            repayTransBo.setRepayTrialResp(RepayTrialResp.builder()
                    .status(StatusEnum.SUCCESS)
                    .loanNo(repayTransBo.getLoanNo())
                    .totalAmt(totalAmt)
                    .trialAmount(totalAmt)
                    .jointLoanSubLoanRepayTrialList(jointLoanSubLoanRepayTrialList).build());
        }
    }

    @Override
    public void recordRepayListLog(ProcessContext<RepayListTransBo> processContext, RepayTransBo repayTransBo) {

    }


    @Override
    public StatusEnum handleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo) {
        return null;
    }

    @Override
    public StatusEnum handleFundSuccessV3(RepayResult successResult, RepayTransBo repayTransBo) {
        return null;
    }

    @Override
    public void recordRepayLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        TransLog transLog = new TransLog();
        // 只有result是状态才更新，避免非中间态也更新
        if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)
                && !Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
            throw new CjjServerException(10000, "result status is not success or fail");
        }

        if (result.getStatus() == StatusEnum.SUCCESS) {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        } else {
            transLog.setResult(TransResultStatus.FAILED.toString());
            // 还款默认内部拒绝，只有在还款查询接口资方返回失败设置了 还款外部拒绝
            transLog.setRejectPhase(StringUtils.isBlank(repayTransBo.getRejectPhase()) ? RejectPhaseEnum.REPAY_FAILED_IN.name() : repayTransBo.getRejectPhase());
        }
        // 数禾兜底扣款的时候上游传的第三方支付流水号保存入库
        result.setThidPartSerial(repayTransBo.getThidPartSerial());
        // 数禾兜底扣款的时候上游传的清算交易编号入库
        result.setSettlementSerial(Optional.ofNullable(repayTransBo.getRepayResult().getSettlementSerial()).orElse(repayTransBo.getSettlementSerial()));
        result.setRepayWay(repayTransBo.getRepayWay());
        transLog.setRespInfo(JSON.toJSONString(result));
        transLog.setUid(repayTransBo.getUid());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        // 支付流水号
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        transLog.setMerchDate(merchDate);
        //如果repayTransBo的amount经过前置逻辑处理结果为0的情况下,更新为上游请求结果
        if (Optional.ofNullable(repayTransBo.getAmount()).filter(i -> i == 0).isPresent() && repayTransBo.getRepayReq() != null) {
            repayTransBo.setAmount(repayTransBo.getRepayReq().getRepayTotal());
        }
        Integer repayAmount = (result.getRepayAmount() != null && result.getRepayAmount() != 0L) ? Integer.valueOf(result.getRepayAmount().intValue()) : repayTransBo.getAmount();
        Optional.ofNullable(repayAmount).ifPresent(transLog::setAmount);

        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());

        // 发送还款结果消息
        sendRepayResultMqMsg(repayTransBo.getBizSerial(), repayTransBo);

        // 更新扣款记录
        fundDeductionRecordService.updateFundDeductionRecord(repayTransBo);
    }

    @Override
    public void recordJointLoanFundIncomeLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

    }

    /**
     * 查询联合还贷计划结果
     *
     * @param repayTransBo repayTransBo
     * @return {@link RepayPlanStoreResult }
     */
    public JointLoanIncomeDetailBO queryJointLoanRepayPlanResult(RepayTransBo repayTransBo) {
        JointLoanIncomeDetailBO jointLoanIncomeDetailBO = fundGatewayAdaptor.sendMsg(repayTransBo.getLeadBank(),
                TransCodeEnum.PAYMENT_QUERY,
                JSON.toJSONString(repayTransBo),
                JointLoanIncomeDetailBO.class);
        // 设置联合行标识
        setJointLoanFlag(jointLoanIncomeDetailBO, repayTransBo);
        return jointLoanIncomeDetailBO;
    }

    /**
     * 设置联合贷款标志
     *
     * @param jointLoanIncomeDetailBO 联合贷款收入明细bo
     * @param repayTransBo 偿还trans bo
     */
    public void setJointLoanFlag(JointLoanIncomeDetailBO jointLoanIncomeDetailBO, RepayTransBo repayTransBo) {
        if (jointLoanIncomeDetailBO != null && org.apache.commons.collections.CollectionUtils.isNotEmpty(jointLoanIncomeDetailBO.getSubLoanIncomeDetails())) {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayTransBo.getOrderNo());
            JSONObject extend = JSON.parseObject(stageOrder.getExtend());
            jointLoanIncomeDetailBO.getSubLoanIncomeDetails().forEach(
                    incomeDetail -> {
                        if (Objects.equals(extend.getString(JOINT_ASSET), incomeDetail.getSubAssetId())) {
                            incomeDetail.setJointFund(Boolean.TRUE);
                        }
                    }
            );
        }
    }

    @Override
    public boolean support(RepayTransBo repayTransBo) {
        return BooleanUtils.isTrue(repayTransBo.getJointLoan());
    }
}
