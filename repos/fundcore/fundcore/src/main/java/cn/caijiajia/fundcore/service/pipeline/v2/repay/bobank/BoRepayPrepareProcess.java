package cn.caijiajia.fundcore.service.pipeline.v2.repay.bobank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2019-08-04.
 */
@Slf4j
@Component
public class BoRepayPrepareProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private TransLogMapper transLogMapper;

    /**
     * 1.若存在还款日、逾期、代偿分期未结清的分期，则暂停当前biz_flow;
     * 2.若是还款日提前结清，则暂停当前biz_flow;
     * 3.重新构建需要提前结清的分期
     *  3.1.若无待提前结清分期则结束当前biz_flow;
     *  3.2.若存在提前结清分期则开始执行biz_flow;
     * 4.更新trans_log中还款启始、结束分期
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        // 获取该订单的所有分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());

        // 查找出所有资方状态是lending的分期
        List<StagePlan> stagePlanList = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString()))
                .collect(Collectors.toList());
        Iterator<StagePlan> iterator = stagePlanList.iterator();
        // 如果有还呗的状态是payoff的，但是资方状态是lending的，并且还呗的还款时间是在还款日（还款日还款、逾期还款、代偿分期）
        while (iterator.hasNext()) {
            StagePlan stagePlan = iterator.next();
            Date repayDate = stagePlan.getRepayDate();
            String hbStatus = stagePlan.getHbStatus();
            String fundStatus = stagePlan.getFundStatus();
            if (hbStatus.equals(StagePlanStatusEnum.PAY_OFF.name())
                    && fundStatus.equals(StagePlanStatusEnum.LENDING.name())
                    && DateUtils.compareDate(repayDate, stagePlan.getHbRepaidTime()) <= 0) {
                return createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }

            // 蓝海的每一期还款日都不允许做结清，所以加个判断，hold住
            if (DateUtils.compareDate(new DateTime().toDate(), stagePlan.getRepayDate()) == 0) {
                return createPausedProcessResult("当前时间是还款日，不允许结清");
            }
        }

        //todo bobank-repay-bugfix-2
        // 提前结清的分期号
        List<Integer> earlySettleStageNos = stagePlanList.stream()
                .filter(stagePlan -> DateUtils.compareDate(stagePlan.getRepayDate(), stagePlan.getHbRepaidTime()) > 0)
                .filter(stagePlan -> DateUtils.compareDate(stagePlan.getRepayDate(), new Date()) > 0)
                .map(StagePlan::getStageNo)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(earlySettleStageNos)) {
            // 提前结清分期为空，结束当前biz_serial

            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            updateRepayTransLog(earlySettleStageNos, repayTransBo.getOrderNo());
            return createSuccessProcessResult();
        }

        // 提前还款的分期（排除还款日、逾期、代偿的分期）
        List<RepayReq.StagePlanBo> earlySettleStagePlans = repayTransBo.getRepayReq().getStagePlans().stream()
                .filter(stagePlanBo -> earlySettleStageNos.contains(stagePlanBo.getStage()))
                .collect(Collectors.toList());
        repayTransBo.getRepayReq().setStagePlans(earlySettleStagePlans);
        repayTransBo.setStageNoList(earlySettleStageNos);

        // 更新translog中开始分期结束分期
        updateRepayTransLog(earlySettleStageNos, repayTransBo.getOrderNo());

        return createSuccessProcessResult();
    }

    /**
     * 中信创建提前结清transLog
     *
     * @param stagePlanNos
     * @param stageOrderNo
     */
    private void updateRepayTransLog(List<Integer> stagePlanNos, String stageOrderNo) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBizSerialEqualTo(stageOrderNo + "_earlySettle");
        TransLog updateRecord = new TransLog();
        if (CollectionUtils.isEmpty(stagePlanNos)) {
            updateRecord.setBeginStage(0);
            updateRecord.setEndStage(0);
        } else {
            updateRecord.setBeginStage(Collections.min(stagePlanNos));
            updateRecord.setEndStage(Collections.max(stagePlanNos));
        }
        this.transLogMapper.updateByExampleSelective(updateRecord, example);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
