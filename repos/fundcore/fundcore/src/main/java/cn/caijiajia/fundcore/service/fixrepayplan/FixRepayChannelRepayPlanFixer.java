package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.LocalDate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @desc ：修复还款渠道
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRepayChannelRepayPlanFixer implements IRepayPlanFixer <FixRepayPlanBo>{

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingDataFixService clearingDataFixService;

    @Override
    public void fix(FixRepayPlanContext<FixRepayPlanBo> context) {
        try {
            FixRepayPlanBo fixRepayPlanBo = context.getBizData();
            TransLogExample transLogExample = new TransLogExample();
            if (!CollectionUtils.isEmpty(fixRepayPlanBo.getOrderNos())) {
                transLogExample.createCriteria()
                        .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                        .andStageOrderNoIn(fixRepayPlanBo.getOrderNos())
                        .andTransTypeEqualTo(TransType.REPAY.name())
                        .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                ;

            } else {
                Date execDate = DateUtils.stringToDate(fixRepayPlanBo.getBizDate(), DateStyle.YYYYMMDD);
                LocalDate localDate = LocalDate.fromDateFields(execDate);
                transLogExample.createCriteria()
                        .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                        .andMerchDateBetween(localDate.toDate(), localDate.plusDays(1).toDate())
                        .andTransTypeEqualTo(TransType.REPAY.name())
                        .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                ;
            }
            List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);

            for (TransLog transLog : transLogs) {
                fixRepayPlanByTransLog(transLog, fixRepayPlanBo);
            }

        } catch (Exception e) {
            log.warn("FixRepayChannelRepayPlanFixer错误", e);
        }

    }

    private void fixRepayPlanByTransLog(TransLog transLog, FixRepayPlanBo fixRepayPlanBo) {

        if (!transLog.getBank().equals(transLog.getDeductChannel())) {
            return;
        }
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(transLog.getStageOrderNo(), transLog.getBank());

        Integer beginStage = transLog.getBeginStage();
        Integer endStage = transLog.getEndStage();
        List<Integer> stageNoList = IntStream.rangeClosed(beginStage, endStage)
                .boxed().collect(Collectors.toList());

        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        if (beginStage == endStage) {
            RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(beginStage);

            int shuheAmount = transLog.getAmount() - repayPlanItemBo.getActualRepaidTotalAmount();
            fixRepayPlanBo(repayPlanItemBoMap.get(beginStage),repayPlanItemBo.getActualRepaidTotalAmount(), shuheAmount);
        } else {
            for (Integer stageNo : stageNoList) {
                RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(stageNo);
                if (beginStage == stageNo) {
                    Integer actualTotalAmount = repayPlanItemBos.stream().filter(v -> stageNoList.contains(v.getStageNo())).map(RepayPlanItemBo::getActualRepaidTotalAmount).reduce(Integer::sum).orElse(0);
                    int shuheAmount = transLog.getAmount() - actualTotalAmount;
                    fixRepayPlanBo(repayPlanItemBo,actualTotalAmount, shuheAmount);

                } else {
                    fixRepayPlanBo(repayPlanItemBo,null, null);

                }
            }
        }
    }

    private void fixRepayPlanBo(RepayPlanItemBo repayPlanItemBo,Integer bankAmount, Integer shuheAmount) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
        if (repayPlanItemBo.getFund().equals(clearingExtraComponentBo.getDeductChannel())){
            return;
        }
            FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
        findRepayPlanReq.setBank(repayPlanItemBo.getFund());
        findRepayPlanReq.setStageOrderNo(repayPlanItemBo.getStageOrderNo());
        findRepayPlanReq.setStageNo(repayPlanItemBo.getStageNo());
        FindRepayPlanResp repayPlanResp = clearingRepayQueryService.findRepayPlan(findRepayPlanReq);
        List<FindRepayPlanResp.FindRepayPlanBo> findRepayPlanBoList = repayPlanResp.getFindRepayPlanBoList();
        if (CollectionUtils.isEmpty(findRepayPlanBoList)) {
            log.info("FixRepayChannelRepayPlanFixer查询失败，bank:{}, stageOrderNo:{}, stageNo:{}", findRepayPlanReq.getBank(), findRepayPlanReq.getStageOrderNo(), findRepayPlanReq.getStageNo());
            return;
        }
        FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = findRepayPlanBoList.get(0);
        FixRepayPlanReq fixRepayPlanReq = new FixRepayPlanReq();
        BeanUtils.copyProperties(findRepayPlanBo, fixRepayPlanReq);

        fixRepayPlanReq.setBank(repayPlanItemBo.getFund());
        fixRepayPlanReq.setStageOrderNo(repayPlanItemBo.getStageOrderNo());
        fixRepayPlanReq.setDeductChannel(repayPlanItemBo.getFund());
        fixRepayPlanReq.setRepayMode(RepayModeEnum.ONLINE.name());
        fixRepayPlanReq.setBankAmount(bankAmount);
        fixRepayPlanReq.setShuheAmount(shuheAmount);
        clearingDataFixService.fixRepayPlan(fixRepayPlanReq);
    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.REPAY_CHANNEL_REPAY.equals(context.getFixRepayPlanScene());
    }
}
