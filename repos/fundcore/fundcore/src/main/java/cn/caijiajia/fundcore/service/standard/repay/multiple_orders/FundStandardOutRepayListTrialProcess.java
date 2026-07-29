package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * @author huchen
 * <p>
 * <p>
 * 百信DCP试算用
 */
@Slf4j
@Service
public class FundStandardOutRepayListTrialProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;

    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        List<RepayTrialResp> repayTrialResps = new LinkedList<>();
        try {

            repayListTransBo.getDataJson().put("loanNoPlanDataList", buildLoanNoPlanDataList(repayListTransBo));

            // 需要兼容，资方支持批量试算的接口
            BankInfoConfig batchRepayTrialBank = bankInfoConfigs.getBankInfoConfig().get(repayListTransBo.getBank());
            if (batchRepayTrialBank != null && batchRepayTrialBank.isSupportBatchRepayTrial()) {
                batchRepayTrial(repayTrialResps, repayListTransBo);
            } else {
                singleRepayTrial(repayTrialResps, repayListTransBo);
            }

            if (repayTrialResps.isEmpty()) {
                return createPausedProcessResult("还款试算结果为空，待重试");
            }

            sumRepayTrialResultAmount(repayListTransBo, repayTrialResps);

            return createSuccessProcessResult();
        } catch (CjjClientException e) {
            // 试算校验抛CjjClientException异常，认为试算失败
            return Objects.equals(repayListTransBo.getTransType(), TransType.INCOME.name())
                    ? createPausedProcessResult("入账还款试算校验失败，待重试")
                    : repayTrialFailCheckResp(repayListTransBo, processContext, e.getMessage());
        } catch (Exception e) {
            log.warn("还款试算异常,bizSerial={}", repayListTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款试算异常");
        }
    }

    /**
     * 汇总所有试算的本金利息
     *
     * @param repayListTransBo
     * @param repayTrialResps
     */
    private void sumRepayTrialResultAmount(RepayListTransBo repayListTransBo, List<RepayTrialResp> repayTrialResps) {
        if (repayListTransBo.getRepayTrialResp() != null) {
            return;
        }

        BigDecimal trialAmount = sumAmount(repayTrialResps, RepayTrialResp::getTrialAmount);
        BigDecimal principal = sumAmount(repayTrialResps, RepayTrialResp::getPrincipal);
        BigDecimal interest = sumAmount(repayTrialResps, RepayTrialResp::getInterest);

        // 汇总一个试算结果
        repayListTransBo.setRepayTrialResp(RepayTrialResp.builder()
                .trialAmount(trialAmount)
                .principal(principal)
                .interest(interest)
                .build());

    }

    private BigDecimal sumAmount(List<RepayTrialResp> list, Function<RepayTrialResp, BigDecimal> mapper) {
        return list.stream()
                .filter(Objects::nonNull)
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 资方提供了批量调用接口的
     *
     * @param repayTrialResps
     * @param repayListTransBo
     */
    private void batchRepayTrial(List<RepayTrialResp> repayTrialResps, RepayListTransBo repayListTransBo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.REQUEST_NO, getRepayTrialApplyNo(repayListTransBo.getBank()));
        dataJson.put(GwParamKeyConstant.ASSET_ID, repayListTransBo.getAssetId());
        dataJson.put(GwParamKeyConstant.APPLY_DATE, repayListTransBo.getRepayListsReq().getExt().getDate("repayApplyDate"));
        dataJson.put(GwParamKeyConstant.DATA_JSON, repayListTransBo.getDataJson());
        RepayTrialResp repayTrialResp = sendFundgwRepayTrial(repayListTransBo.getBank(), dataJson.toJSONString());
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBank(repayListTransBo.getBank());
        repayTransBo.setAssetId(repayListTransBo.getAssetId());
        repayTransBo.setRepayReq(RepayReq.builder()
                .repayTotal(repayListTransBo.getRepayListsReq().getRepayTotal())
                .build());
        repayTransBo.setRepayTrialResp(repayTrialResp);
        repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);
        // 试算后，走试算校验，校验异常会抛错处理
        fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
        repayListTransBo.setRepayTrialResp(repayTrialResp);
        repayTrialResps.add(repayTrialResp);
    }

    private JSONObject buildLoanNoPlanDataList(RepayListTransBo repayListTransBo) {
        Map<String, List<RepayListsReq.StagePlanBo>> stagePlanListsMap = repayListTransBo.getRepayListsReq().getStagePlanListsMap();
        JSONObject loanNoStagePlanMap = new JSONObject();
        // 转换下map，key为资方借据号，value是具体分期信息
        repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> {
            String orderNo = repayTransBo.getOrderNo();
            List<RepayListsReq.StagePlanBo> stagePlanBos = stagePlanListsMap.get(orderNo);
            String loanNo = repayTransBo.getLoanNo();
            loanNoStagePlanMap.put(loanNo, stagePlanBos);
        });
        return loanNoStagePlanMap;
    }

    private RepayTrialResp sendFundgwRepayTrial(String bank, String requestParam) {
        return fundGatewayAdaptor.sendMsg(bank,
                TransCodeEnum.REPAY_TRIAL,
                requestParam,
                RepayTrialResp.class);
    }

    /**
     * 针对账单制的资方，需笔笔分开调用试算的
     *
     * @param repayTrialResps
     * @param repayListTransBo
     */
    private void singleRepayTrial(List<RepayTrialResp> repayTrialResps, RepayListTransBo repayListTransBo) {
        for (RepayTransBo repayTransBo : repayListTransBo.getRepayTransBoList()) {
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayListTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), repayTransBo.getStageNoList());
            repayTransBo.setStagePlans(stagePlans);
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayListTransBo.getBank(),
                    TransCodeEnum.REPAY_TRIAL,
                    JSON.toJSONString(repayTransBo),
                    RepayTrialResp.class);
            repayTransBo.setRepayTrialResp(repayTrialResp);
            repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);

            // 扣款才走试算校验
            if (Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())
                    && (repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId()))) {
                // 试算后，走试算校验，校验异常会抛错处理
                fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
            } else {
                IRepayTrialCheckService repayTrialCheckService = repayTrialCustomFactory.findRepayTrialCheckService(repayListTransBo.getBank());
                if (!repayTrialCheckService.repayTrialCheck(repayTransBo, repayTrialResp)) {
                    log.info("还款试算金额检查不通过，bizSerial:{}", repayListTransBo.getBizSerial());
                    throw CommonExceptionFactory.repayAmountLessFundTrialAmountException;
                }
            }
            repayTrialResps.add(repayTrialResp);
        }


        if (Boolean.FALSE.equals(checkTrialAmount(repayListTransBo, repayTrialResps))) {
            throw CommonExceptionFactory.repayAmountLessFundTrialAmountException;
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private ProcessResult repayTrialFailCheckResp(RepayListTransBo repayListTransBo,
                                                  ProcessContext<RepayListTransBo> processContext, String retMsg) {
        RepayResult result = RepayResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        repayListTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }

    /**
     * 校验上游推的总金额 是否大于资方试算的金额和
     *
     * @param repayListTransBo
     * @param repayTrialResps
     * @return
     */
    private Boolean checkTrialAmount(RepayListTransBo repayListTransBo, List<RepayTrialResp> repayTrialResps) {
        BigDecimal trialAmount = repayTrialResps.stream().
                map(RepayTrialResp::getTrialAmount).reduce(BigDecimal::add).orElse(new BigDecimal(0));

        // 新分众小贷校验
        if (BankEnum.FOCUS_LOAN_XD.name().equals(repayListTransBo.getBank())) {
            return repayListTransBo.getRepayListsReq().getRepayTotal() >= trialAmount.intValue();
        }

        return repayListTransBo.getRepayListsReq().getRepayTotal() > trialAmount.intValue();
    }

    private String getRepayTrialApplyNo(String bank) {
        return sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY_TRIAL);
    }
}

