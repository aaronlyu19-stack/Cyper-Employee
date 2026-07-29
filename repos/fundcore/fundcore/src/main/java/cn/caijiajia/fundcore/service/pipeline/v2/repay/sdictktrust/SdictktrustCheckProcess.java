package cn.caijiajia.fundcore.service.pipeline.v2.repay.sdictktrust;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.service.fundcore.repay.check.channel.SdictktrustRepayChannelCustom.HINT_PAYMENT_ASSET_ID;

/**
 * @description: 国投回购校验，还款卡是否邦卡校验
 * @author: mjc
 * @date: 2020-03-20 15:19
 **/
@Slf4j
@Component
public class SdictktrustCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        String stageOrderNo = repayTransBo.getOrderNo();

        int minStage = repayTransBo.getStageNoList().stream().mapToInt(Integer::intValue).min().orElse(1);
        if (minStage > 1) {
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo()).andStageNoLessThan(minStage);
            List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
            boolean hasStageNotPayOff = stagePlans.stream().anyMatch(stagePlan -> !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()));
            List<TransLog> transLogList = transLogService.getLogByOrderNoAndTypeAndResult(repayTransBo.getOrderNo(), TransType.DEBT_REPAY.name(), TransResultStatus.UNKNOWN.name(), null);
            boolean hasDebtRepayUnknown = transLogList.stream().anyMatch(log -> log.getBeginStage() < minStage);
            if (hasStageNotPayOff || hasDebtRepayUnknown) {
                String msg = hasStageNotPayOff ? "存在结清之前没有清分的期数，先hold住" : "存在推送资方没有成功的业务，先hold住";
                log.info("{} biz_serial:{}", msg, repayTransBo.getBizSerial());
                return createPausedProcessResult(msg);
            }
        }

        if (isHintPayment(stageOrderNo)) {
            repayTransBo.setRepayResult(RepayResult.builder().orderNo(repayTransBo.getOrderNo()).repayTime(new Date()).retCode("0000").retMsg("已切payment扣款").status(StatusEnum.SUCCESS).build());
            processContext.addFact(DecisionInputConstant.FACT_IS_NOTIFY_BANK, YesNoEnum.NO);

            repayResultHandlerFactory.getRepayResultService(repayTransBo).handleFundSuccess(repayTransBo.getRepayResult(), repayTransBo);

            return createSuccessProcessResult();
        }


        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        if (!CollectionUtils.isEmpty(stagePlanList)) {
            Optional<StagePlan> optionalStagePlan =
                    stagePlanList.stream()
                            .filter(stagePlan -> StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) && BuybackTagEnum.BUYBACK.name().equals(stagePlan.getFundPreStatus()))
                            .findAny();
            if (optionalStagePlan.isPresent()) {
                repayTransBo.setRepayResult(RepayResult.builder().orderNo(repayTransBo.getOrderNo()).repayTime(new Date()).retCode("0000").retMsg("已回购").status(StatusEnum.SUCCESS).build());
                processContext.addFact(DecisionInputConstant.FACT_IS_NOTIFY_BANK, YesNoEnum.NO);
                return createSuccessProcessResult();
            }
        }

        if (RepayTypeEnum.OFFLINE.equals(repayTransBo.getRepayReq().getRepayTypeEnum())) {
            log.info("biz_serial:{},线下还款不校验卡信息", repayTransBo.getBizSerial());
            processContext.addFact(DecisionInputConstant.FACT_IS_NOTIFY_BANK, YesNoEnum.YES);
            return createSuccessProcessResult();
        }

        //检查还款卡是否绑卡校验
        ValidationLog vLog = validationLogService.querySuccessValidationLog(repayTransBo.getRepayReq().getUid(), repayTransBo.getRepayReq().getCardNo());
        if (null == vLog || !ValidationLogStatus.SUCCESS.name().equals(vLog.getStatus())) {
            repayTransBo.setRepayResult(RepayResult.builder().orderNo(repayTransBo.getOrderNo()).repayTime(new Date()).retMsg("还款卡未查询到绑卡记录或绑卡不成功").status(StatusEnum.FAIL).build());
            processContext.addFact(DecisionInputConstant.FACT_IS_NOTIFY_BANK, YesNoEnum.NO);
            return createSuccessProcessResult();
        }
        processContext.addFact(DecisionInputConstant.FACT_IS_NOTIFY_BANK, YesNoEnum.YES);
        return createSuccessProcessResult();
    }

    /**
     * 是否强制走payment，对于信托而言，存在某个时间点之后的某个信托计划，全部切为payment扣款
     *
     * @param stageOrderNo
     * @return
     */
    private boolean isHintPayment(String stageOrderNo) {

        try {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (HINT_PAYMENT_ASSET_ID.contains(order.getAssetId()) && DateUtils.compareDate(new Date(), DateUtils.parseDate("2021-05-10")) > 0) {
                return true;
            }
            return false;
        } catch (ParseException e) {
            log.warn("日期转换异常，{}", stageOrderNo);
            return false;
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
