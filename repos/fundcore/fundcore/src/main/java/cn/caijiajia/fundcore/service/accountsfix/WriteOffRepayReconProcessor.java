package cn.caijiajia.fundcore.service.accountsfix;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.WriteOffRepayReconReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.*;
import cn.caijiajia.fundrecon.service.reconv2.service.FundRepayReconService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：冲销 还款对账
 * @auth ：majc
 * @date ：2024/3/4
 **/
@Slf4j
@Component
public class WriteOffRepayReconProcessor {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundRepayReconService fundRepayReconService;


    @Transactional(rollbackFor = Exception.class)
    public BaseAccountsFixResp process(WriteOffRepayReconReq req) {

        try {

            TransLog transLog = getTransLog(req);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
            List<RepayReconBo> repayReconBoList = getRepayReconBo(req);
            RepayReconBo mergeRepayReconBo = getMergeRepayReconBo(repayReconBoList);
            List<RepayPlanItemBo> repayPlanItemBos = getRepayPlanItemBos(stageOrder, req, mergeRepayReconBo);

            updateRepayRecon(repayReconBoList);
            updateRepayPlanItem(repayPlanItemBos, mergeRepayReconBo);
            updateTransLog(transLog);
            updateStageOrder(stageOrder, mergeRepayReconBo);
        } catch (Exception e) {
            log.warn("WriteOffAccountsProcessor,异常:{}", JSONObject.toJSONString(req), e);
        }
        return new BaseAccountsFixResp();

    }

    private void updateRepayPlanItem(List<RepayPlanItemBo> repayPlanItemBos, RepayReconBo mergeRepayReconBo) {
        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBos) {
            writeOff(repayPlanItemBo, mergeRepayReconBo);

        }
    }

    private void writeOff(RepayPlanItemBo oldItemBo, RepayReconBo mergeRepayReconBo) {
        RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(oldItemBo, changeItemBo);
        if (changeItemBo.getActualRepaidTotalAmount() > 0) {
            changeItemBo.setDuePrincipal(changeItemBo.getOrigDuePrincipal());
            changeItemBo.setDueInterest(changeItemBo.getOrigDueInterest());
            changeItemBo.setDuePenalty(0);
            changeItemBo.setDueCharge(0);
            changeItemBo.setDueBreachOverdue(0);
            changeItemBo.setDueBreachEarlySettle(0);
            changeItemBo.setDueReduAmount(0);
            changeItemBo.setDueFee(0);
            changeItemBo.setDueTotalAmount(IntegerMathUtil.add(changeItemBo.getDuePrincipal(), changeItemBo.getDueInterest()));

            // 实结
            changeItemBo.setActualRepaidPrincipal(0);
            changeItemBo.setActualRepaidInterest(0);
            changeItemBo.setActualRepaidPenalty(0);
            changeItemBo.setActualRepaidCharge(0);
            changeItemBo.setActualRepaidBreachOverdue(0);
            changeItemBo.setActualRepaidBreachEarlySettle(0);
            changeItemBo.setActualRepaidFee(0);
            changeItemBo.setActualRepaidTotalAmount(0);
            // 更新对应未还信息
            changeItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(changeItemBo.getDuePrincipal(), changeItemBo.getActualRepaidPrincipal()));
            changeItemBo.setUnpaidInterest(IntegerMathUtil.minus(changeItemBo.getDueInterest(), changeItemBo.getActualRepaidInterest()));
            changeItemBo.setUnpaidPenalty(IntegerMathUtil.minus(changeItemBo.getDuePenalty(), changeItemBo.getActualRepaidPenalty()));
            changeItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(changeItemBo.getDueBreachOverdue(), changeItemBo.getActualRepaidBreachOverdue()));
            changeItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(changeItemBo.getDueBreachEarlySettle(), changeItemBo.getActualRepaidBreachEarlySettle()));
            changeItemBo.setUnpaidFee(IntegerMathUtil.minus(changeItemBo.getDueFee(), changeItemBo.getActualRepaidFee()));
            changeItemBo.setUnpaidCharge(IntegerMathUtil.minus(changeItemBo.getDueCharge(), changeItemBo.getActualRepaidCharge()));
            changeItemBo.setUnpaidReduAmount(changeItemBo.getDueReduAmount());
            int unpaidTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getUnpaidPrincipal(), changeItemBo.getUnpaidPenalty(), changeItemBo.getUnpaidInterest(), changeItemBo.getUnpaidBreachOverdue(),
                    changeItemBo.getUnpaidBreachEarlySettle(), changeItemBo.getUnpaidFee(), changeItemBo.getUnpaidCharge()), changeItemBo.getDueReduAmount());
            changeItemBo.setUnpaidTotalAmount(unpaidTotalAmount);
            clearingRepayRepository.updateRepayPlanByDueAdjust(changeItemBo, oldItemBo);
        }

        RepayPlanItemBo secondItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(changeItemBo, secondItemBo);

        if (RepayReconSettleStatus.S.name().equals(mergeRepayReconBo.getSettleStatus())) {
            secondItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
            secondItemBo.setFundRepaidTime(null);
//            secondItemBo.setLastActualRepaidDate(null);
        }
        secondItemBo.setReconState(ReconResultStatus.UNRECON.name());
        clearingRepayRepository.updateRepayPlanByDueAdjust2NotSelective(secondItemBo, changeItemBo);

        updateStagePlan(secondItemBo);

    }

    private void updateStagePlan(RepayPlanItemBo fixRepayPlanBo) {
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(fixRepayPlanBo.getStageOrderNo(), fixRepayPlanBo.getStageNo());
        stagePlan.setActualAmount(fixRepayPlanBo.getActualRepaidTotalAmount());
        stagePlan.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == fixRepayPlanBo.getFundStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundRepaidTime(fixRepayPlanBo.getFundRepaidTime());
        if (fixRepayPlanBo.getActualLabel() == null) {
            stagePlan.setIsMargin(null);
        }
        stagePlan.setReconState(ReconResultStatus.UNRECON.name());
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andIdEqualTo(stagePlan.getId());
        stagePlanService.updateNotSelective(stagePlan, example);
    }

    private void updateRepayRecon(List<RepayReconBo> repayReconBoList) {
        for (RepayReconBo reconBo : repayReconBoList) {
            reconBo.setTransStatus(RepayReconTransStatus.F.name());
            reconBo.setReconResult(ReconResultType.BACK_RECON.name());
            fundRepayReconService.updateRepayRecon(reconBo);
        }
    }

    private RepayReconBo getMergeRepayReconBo(List<RepayReconBo> repayReconBoList) {
        RepayReconBo reconBo = new RepayReconBo();
        RepayReconBo firstRecon = repayReconBoList.get(0);
        BeanUtils.copyProperties(firstRecon, reconBo);
        // 将多个repayrecon合并到一个bo对象进行处理
        for (RepayReconBo repayReconBo : repayReconBoList) {
            // 已经copy的对象不处理
            if (repayReconBo.getReconId() == firstRecon.getReconId()) {
                continue;
            }
            reconBo.setTransTotalAmount(IntegerMathUtil.add(reconBo.getTransTotalAmount(), repayReconBo.getTransTotalAmount()));
            reconBo.setReduAmount(IntegerMathUtil.add(reconBo.getReduAmount(), repayReconBo.getReduAmount()));
            reconBo.setActualRepaidPrincipal(IntegerMathUtil.add(reconBo.getActualRepaidPrincipal(), repayReconBo.getActualRepaidPrincipal()));
            reconBo.setActualRepaidInterest(IntegerMathUtil.add(reconBo.getActualRepaidInterest(), repayReconBo.getActualRepaidInterest()));
            reconBo.setActualRepaidPenalty(IntegerMathUtil.add(reconBo.getActualRepaidPenalty(), repayReconBo.getActualRepaidPenalty()));
            reconBo.setActualRepaidFee(IntegerMathUtil.add(reconBo.getActualRepaidFee(), repayReconBo.getActualRepaidFee()));
            reconBo.setActualRepaidBreachEarlySettle(IntegerMathUtil.add(reconBo.getActualRepaidBreachEarlySettle(), repayReconBo.getActualRepaidBreachEarlySettle()));
            reconBo.setActualRepaidBreachOverdue(IntegerMathUtil.add(reconBo.getActualRepaidBreachOverdue(), repayReconBo.getActualRepaidBreachOverdue()));
            reconBo.setActualRepaidCharge(IntegerMathUtil.add(reconBo.getActualRepaidCharge(), repayReconBo.getActualRepaidCharge()));
        }
        return reconBo;
    }

    private List<RepayReconBo> getRepayReconBo(WriteOffRepayReconReq req) {
        List<RepayReconBo> reconBoList = fundRepayReconService.listRepayRecon(req.getBankTransNo(), req.getStageNo(), req.getBank());
        List<RepayReconBo> reconListByDate = reconBoList.stream()
                .filter(v -> RepayReconTransStatus.S.name().equals(v.getTransStatus())
                        && v.getReconDate().equals(DateUtils.stringToDate(req.getReconDate(), DateStyle.YYYYMMDD))
                        && (req.getBankRepayNo() == null || v.getBankRepayNo().equals(req.getBankRepayNo()))
                ).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(reconListByDate)) {
            throw new RuntimeException("获取不到对应的还款流水");
        }
        if (reconListByDate.stream().anyMatch(v -> !v.getFlowStatus().equals(ReconFlowStatus.S.name()))) {
            throw new RuntimeException("冲销入账近针对 S 的对账行");
        }
        return reconListByDate;
    }

    private List<RepayPlanItemBo> getRepayPlanItemBos(StageOrder stageOrder, WriteOffRepayReconReq req, RepayReconBo mergeRepayReconBo) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
        RepayPlanItemBo firstRepayPlanItemBo = repayPlanItemBos.stream().filter(v -> v.getStageNo().equals(req.getStageNo())).findFirst().get();

        // 如果对账文件本金为空，则依据 交易总金额进行金额校验
        if (mergeRepayReconBo.getActualRepaidPrincipal() == null || mergeRepayReconBo.getActualRepaidPrincipal().intValue() <= 0) {
            Integer transTotalAmount = mergeRepayReconBo.getTransTotalAmount();
            if (transTotalAmount.equals(firstRepayPlanItemBo.getActualRepaidTotalAmount())) {
                return Arrays.asList(firstRepayPlanItemBo);
            }
            List<RepayPlanItemBo> filterPlanItemList = repayPlanItemBos.stream().filter(v -> v.getStageNo() >= req.getStageNo()).collect(Collectors.toList());


            Integer sumTotalAmount = filterPlanItemList.stream().map(RepayPlanItemBo::getActualRepaidTotalAmount).reduce(Integer::sum).orElse(0);
            if (sumTotalAmount.intValue() != transTotalAmount) {
                throw new RuntimeException("缩期本金和对应期数之后的所有本金和不相等");
            }
            return filterPlanItemList;

        }
        if (mergeRepayReconBo.getActualRepaidPrincipal().equals(firstRepayPlanItemBo.getActualRepaidPrincipal())) {
            return Arrays.asList(firstRepayPlanItemBo);
        }
        List<RepayPlanItemBo> filterPlanItemList = repayPlanItemBos.stream().filter(v -> v.getStageNo() >= req.getStageNo()).collect(Collectors.toList());


        Integer sumPrincipal = filterPlanItemList.stream().map(RepayPlanItemBo::getActualRepaidPrincipal).reduce(Integer::sum).orElse(0);
        if (sumPrincipal.intValue() != mergeRepayReconBo.getActualRepaidPrincipal()) {
            throw new RuntimeException("缩期本金和对应期数之后的所有本金和不相等");
        }

        return filterPlanItemList;
    }


    private TransLog getTransLog(WriteOffRepayReconReq req) {
        TransLog transLog = transLogService.selectTransLogBySerialNoAndStageOrderNo(req.getBankRepayNo(), req.getStageOrderNo());

        if (transLog == null) {
            transLog = transLogService.selectTransLogByParentSerialAndStageOrderNo(req.getBankRepayNo(), req.getStageOrderNo());
        }
        if (transLog == null) {
            transLog = transLogService.selectTransLogByBizSerial(req.getBankRepayNo());
        }
        if (transLog == null) {
            List<TransLog> transLogs = transLogService.listTransLogByStageRange(req.getStageOrderNo(), req.getBank(), req.getStageNo());
            List<String> repayTransList = Arrays.asList(TransType.REPAY.name(), TransType.INCOME.name());
            transLog = transLogs.stream().filter(v -> repayTransList.contains(v.getTransType())).findFirst().get();
        }
        if (transLog == null) {
            log.warn("该对账行无法获取对应期数,{}", JSON.toJSONString(req));
            throw new RuntimeException("该对账行无法获取对应期数，请检查该对账行数据");
        }
        return transLog;
    }

    private void updateTransLog(TransLog transLog) {
        transLogService.updateRepayReconResult(transLog.getTransSerial(), ReconResultStatus.UNRECON);

    }

    private void updateStageOrder(StageOrder stageOrder, RepayReconBo mergeRepayReconBo) {
        if (!RepayReconSettleStatus.S.name().equals(mergeRepayReconBo.getSettleStatus())) {
            return;
        }
        StageOrder changeOrder = new StageOrder();
        changeOrder.setStageOrderNo(stageOrder.getStageOrderNo());
        changeOrder.setId(stageOrder.getId());
        changeOrder.setFundStatus(StageOrderStatus.LENDING.name());
        stageOrderService.updateByPrimaryKeySelective(changeOrder);

    }

}
