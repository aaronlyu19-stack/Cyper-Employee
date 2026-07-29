package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * 还款结果查询Process
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 15:32
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayQueryV2Process extends RepayAutoNameProcess {

    @Autowired
    private Configs configs;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    /**
     * 还款结果查询
     *
     * @param context
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcessInternal(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {

        if (repayService.alreadyPayOffNotInvokeFund(repayTransBo)) {
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        //秦农8:30之后停止代偿信息流推送
        if (BankEnum.QINNOBANK.toString().equals(repayTransBo.getBank()) && repayTransBo.getIsMargin() != null && repayTransBo.getIsMargin()) {
            Integer marginHour = (Integer) configs.getBankProperties().get(repayTransBo.getBank()).get("marginHour");
            Integer marginMinute = (Integer) configs.getBankProperties().get(repayTransBo.getBank()).get("marginMinute");
            if (LocalTime.now().getHour() > marginHour || (LocalTime.now().getHour() == marginHour && LocalTime.now().getMinute() >= marginMinute)) {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL)
                        .retMsg("资方已代偿").build());
                return createSuccessProcessResult();
            }
        }

        RepayResult result = redisSerivce.getResultByCache(repayTransBo.getBank(), BizSupportEnum.REPAY_NOTIFY, repayTransBo.getBizSerial(), RepayResult.class);
        if (result == null) {
            if (CollectionUtils.isEmpty(configs.getNoNeedPaused()) || !configs.getNoNeedPaused().contains(repayTransBo.getBank())) {
                //减轻资方系统压力，给他们一点反应时间，先等待
                if (StringUtils.isNotBlank(redisSerivce.get(repayTransBo.getRepayPausedRedisKey())) && !configs.getNoNeedPaused().contains(repayTransBo.getBank())) {
                    return createPausedProcessResult("Please wait a moment and repay check again");
                }
            }
        }
        String bank = repayTransBo.getBank();

        if (BankEnum.SHTRUST.toString().equals(repayTransBo.getBank())) {
            if (commonService.isDarkness(bank)) {
                return pause(bank + "资方黑暗期，暂停业务");
            }
        }

        if (fundLimitRateService.ifLimit(repayTransBo.getBank(), repayTransBo.getBizSupport())) {
            return createPausedProcessResult(repayTransBo.getBank() + "资方限流，稍后执行");
        }

        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            String accessToken = commonService.getAccessToken(bank);
            if (StringUtils.isNotBlank(accessToken)) {
                repayTransBo.setAccessToken(accessToken);
            } else {
                return createPausedProcessResult("Token not obtained");
            }
        }

        try {
            if (result == null) {
                result = repayService.repayQuery(repayTransBo);
            }
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                String bizSerial = repayTransBo.getBizSerial();
                if (repayTransBo.getBank().equals(BankEnum.AIBANK.name())) {
                    List<Integer> stageNoList = repayTransBo.getStageNoList();
                    int endNo = stageNoList.size() - 1;
                    bizSerial = StringUtils.join(bizSerial, "-", stageNoList.get(endNo), stageNoList.get(endNo), "-", "_aibank_repay");
                }

                final boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(bizSerial, getName(), context.getFacts(), null);
                if (isOverTimeLimit) {
                    result.setStatus(StatusEnum.FAIL);
                    result.setRetMsg("还款信息不存在");
                }
                repayTransBo.setRepayResult(result);
            }
            // 根据结果设置fact
            if (result.getStatus() == StatusEnum.SUCCESS || result.getStatus() == StatusEnum.FAIL) {
                repayTransBo.setRepayResult(result);
                Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
                if (result.getStatus() == StatusEnum.FAIL) {
                    repayTransBo.setRejectPhase(RejectPhaseEnum.REPAY_FAILED_OUT.name());
                }
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
                return createSuccessProcessResult();
            }
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("No repayment result was found");
        } catch (Exception e) {
            log.warn("还款结果查询异常", e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("Failed to check repayment result");
        }
    }
}
