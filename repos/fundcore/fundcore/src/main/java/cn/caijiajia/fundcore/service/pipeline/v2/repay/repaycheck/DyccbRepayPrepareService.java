package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;


/**
 * Created by hubiao
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DYCCB)
public class DyccbRepayPrepareService extends AbstractRepayPrepareService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {


        List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        Date now = repayTransBo.getRepayDate() != null ? repayTransBo.getRepayDate() : new Date();
        //区分incomenotify接口请求数据是线上还是线下
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andTransTypeEqualTo(TransType.INCOME.toString())
                .andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogList)) {
            Integer minStageNo = stageNoList.stream().min(Integer::compareTo).get();
            Integer maxStageNo = stageNoList.stream().max(Integer::compareTo).get();
            TransLog stageLog = transLogList.stream().filter(transLog -> transLog.getBeginStage() <= minStageNo && transLog.getEndStage() >= maxStageNo).findAny().orElse(null);
            if (stageLog != null) {
                repayTransBo.setOnline(stageLog.getSubTransType().equals(RepayTypeEnum.ONLINE.name()) ? true : false);
            }
        }
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        StagePlan stagePlan = stagePlans.get(0);
        //是否提前结清
        boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
        repayTransBo.setStagePlans(stagePlans);
        if (settle) {
            repayTransBo.setSettle(true);
            //宽限期内的分期不能提前结清
            if (now.after(stagePlan.getRepayDate())) {
                return AbstractBizFlowProcess.createPausedProcessResult("存在宽限期内的分期，不可以提前结清");
            }

            //提前结清需要等之前期数清分
            List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(stageNoList));
            if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
                return AbstractBizFlowProcess.createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }
            log.info("当前订单进行还款试算:{}", repayTransBo.getBizSerial());
            //提前结清试算
            Integer amount = repayTrialCustomFactory.execute(repayTransBo.getOrderNo(), repayTransBo.getBank());
            if (amount == null) {
                return AbstractBizFlowProcess.createPausedProcessResult("还款试算失败，重新试算");
            }
            //保存结清总本金
            repayTransBo.setPrincipal(stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum());
            //本次还款为结清
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            repayTransBo.setStageNoList(stageNoList);
            repayTransBo.setAmount(amount);
            return createSuccessProcessResult();
        }


        if (now.after(stagePlan.getRepayDate())) {
            repayTransBo.setSettle(false);
            repayTransBo.setStageNoList(Collections.singletonList(stagePlan.getStageNo()));
            repayTransBo.setAmount(stagePlan.getTotalAmount());
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }
        //提前还款不通知资方
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        return createSuccessProcessResult();

    }
}

