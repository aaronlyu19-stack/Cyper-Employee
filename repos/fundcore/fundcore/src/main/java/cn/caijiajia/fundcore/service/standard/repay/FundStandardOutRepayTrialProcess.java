package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK;

/**
 * 还款试算
 *
 * @author liuchenglong
 * @date 2021/12/29 下午3:48
 */
@Slf4j
@Service
public class FundStandardOutRepayTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    private static final String REPAY_TRIAL_MSG = "试算失败，重新试算";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;

    @Autowired
    private BankTokenService bankTokenService;

    @Autowired
    private CommonRepayService commonRepayService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        return commonRepayTrialCheck(processContext, repayTransBo);
    }

    /**
     * 还款试算
     *
     * @param processContext 流程上下文参数
     * @param repayTransBo   还款参数
     * @return 还款试算结果
     */
    public ProcessResult commonRepayTrialCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {

            commonRepayService.putStagePlansIfAbsent(repayTransBo);

            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));

            repayTransBo.setAccessToken(bankTokenService.getBankToken(repayTransBo.getBank()));
            TransCodeEnum transCode = getTransCode(repayTransBo);
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    transCode,
                    JSON.toJSONString(repayTransBo),
                    RepayTrialResp.class);
            repayTransBo.setRepayTrialResp(repayTrialResp);
            repayTransBo.setAmount(repayTrialResp != null && repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);

            // 只有扣款才走试算后的校验流程
            if (Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())
                    && (repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId()))) {
                // 试算后，走试算校验，校验异常会抛错处理
                fundConfigRepayTrialCheckService.repayTrialCheck(repayTransBo);
            } else {
                IRepayTrialCheckService repayTrialCheckService = repayTrialCustomFactory.findRepayTrialCheckService(repayTransBo.getBank());
                if (!repayTrialCheckService.repayTrialCheck(repayTransBo, repayTrialResp)) {
                    log.info("还款试算检查不通过，bizSerial:{}", repayTransBo.getBizSerial());
                    return repayTrialFailCheckResp(repayTransBo, processContext, String.valueOf(repayTrialResp.getExtraParam().get(FACT_TRIAL_AMOUNT_CHECK)));
                }
            }

            return Objects.nonNull(repayTrialResp) ? checkRepayTrialStatus(repayTransBo, repayTrialResp, processContext) : createPausedProcessResult(REPAY_TRIAL_MSG);
        } catch (CjjClientException e) {
            // 试算校验抛CjjClientException异常，认为试算失败
            return Objects.equals(repayTransBo.getTransType(), TransType.INCOME.name())
                    ? createPausedProcessResult("入账还款试算校验失败，待重试")
                    : repayTrialFailCheckResp(repayTransBo, processContext, e.getMessage());
        } catch (Exception e) {
            log.warn("还款试算异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款试算异常");
        }
    }

    private TransCodeEnum getTransCode(RepayTransBo repayTransBo) {
        TransCodeEnum repayTrial = TransCodeEnum.REPAY_TRIAL;
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        if (resultMap != null && 1 != Optional.ofNullable(resultMap.get(RepayCheckEnum.SETTLE_ADVANCE.name())).orElse(0)) {
            if (fundGatewayAdaptor.containsFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.SINGLE_REPAY_TRIAL)) {
                repayTrial = TransCodeEnum.SINGLE_REPAY_TRIAL;
            }
        }
        //非逾期结清的逾期场景走特殊试算逻辑接口,例如新南京逾期试算
        if (repayTransBo.getDataJson() != null && repayTransBo.getDataJson().containsKey("repayScene") && "OVERDUE".equals(repayTransBo.getDataJson().getString("repayScene"))) {
            if (fundGatewayAdaptor.containsFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.OVER_REPAY_TRIAL)) {
                repayTrial = TransCodeEnum.OVER_REPAY_TRIAL;
            }
        }
        return repayTrial;
    }

    private ProcessResult repayTrialFailCheckResp(RepayTransBo repayTransBo,
                                                  ProcessContext<RepayTransBo> processContext,
                                                  String retMsg) {
        RepayResult result = RepayResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }

    private ProcessResult checkRepayTrialStatus(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp, ProcessContext<RepayTransBo> processContext) {
        ProcessResult processResult = createSuccessProcessResult();
        if (!Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            processResult = createPausedProcessResult(REPAY_TRIAL_MSG);
            if (configs.getRepayTrialFailFund().contains(repayTransBo.getBank()) && Objects.equals(StatusEnum.FAIL, repayTrialResp.getStatus())) {
                RepayResult result = RepayResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(repayTrialResp.getRetMsg())
                        .build();
                repayTransBo.setRepayResult(result);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                processResult = createSuccessProcessResult();
            }
        }

        repayTransBo.setRepayTrialResp(repayTrialResp);

        repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);
        Optional.ofNullable(repayTrialResp.getDeductAmount()).ifPresent(repayTransBo::setDeductAmount);
        Optional.ofNullable(repayTrialResp.getShareAmount()).ifPresent(repayTransBo::setShareAmount);

        return processResult;

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
