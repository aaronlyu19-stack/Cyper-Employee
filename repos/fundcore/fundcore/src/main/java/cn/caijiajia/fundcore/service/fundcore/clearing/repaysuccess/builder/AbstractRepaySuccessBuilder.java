package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清获取资方的还款计划
 **/
@Slf4j
public abstract class AbstractRepaySuccessBuilder implements ClearingRepaySuccessBuilder {

    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected ClearingCommonService clearingCommonService;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ClearingCheckHelper clearingCheckHelper;
    @Autowired
    private ClearingConfigs clearingConfigs;

    @Override
    public final List<RepayPlanItemBo> buildPlan(BuildItemBo buildItemBo) {
//        log.info("还款成功，二清数据构建,{}", JSON.toJSONString(buildItemBo));
        List<RepayPlanItemBo> repayPlanItemBoList = buildRepayPlanItemBo(buildItemBo);
        return repayPlanItemBoList;
    }

    public String buildExtraComponent(RepayPlanItemBo itemBo, StagePlan stagePlan, BuildItemBo buildItemBo) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        clearingExtraComponentBo.setActualAmount(stagePlan.getActualAmount());
        clearingExtraComponentBo.setHbPreStatus(Optional.ofNullable(clearingExtraComponentBo.getHbPreStatus()).orElse(stagePlan.getHbPreStatus()));
        AtomicReference<String> repayLifeToken = new AtomicReference<>();
        Optional.ofNullable(buildItemBo.getRepayTransBo()).ifPresent(v -> {
            RepayReq repayReq = v.getRepayReq();
            repayLifeToken.set(repayReq == null ? null : repayReq.getRepayLiftToken());
        });

        // 已存在资方扣款切 同一个流程中，则不更新扩张字段
        if (itemBo.getFund().equals(clearingExtraComponentBo.getDeductChannel())) {
            return JSON.toJSONString(clearingExtraComponentBo);
        }
        // 存在扣款渠道，且未设置过扣款渠道
        if (StringUtils.isNotBlank(buildItemBo.getDeductChannel()) && StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
            clearingExtraComponentBo.setDeductChannel(itemBo.getFund().equals(buildItemBo.getDeductChannel()) ? itemBo.getFund() : RepayChannelEnum.PAYMENT.name());
            // 联合贷扣款渠道设置为小贷
            if (BooleanUtils.isTrue(buildItemBo.getRepayTransBo().getJointLoan())) {
                clearingExtraComponentBo.setDeductChannel(buildItemBo.getRepayTransBo().getLeadBank().equals(buildItemBo.getDeductChannel()) ? buildItemBo.getDeductChannel() : RepayChannelEnum.PAYMENT.name());
            }
        }

        // 获取本次更新最小的期数
        Integer minStage = Optional.ofNullable(buildItemBo.getRStageList() == null ? null : Collections.min(buildItemBo.getRStageList())).orElse(itemBo.getStageNo());
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        if (repayTransBo == null || itemBo.getStageNo().intValue() != minStage.intValue()) {
            return JSON.toJSONString(clearingExtraComponentBo);
        }

        // 计算数禾担保费 和资方金额
        setShuheAmount(clearingExtraComponentBo, repayTransBo, itemBo);

        //分账资方金额更新在首期
        //三方分账数禾扣已分资方金额repaidBankAmount塞值处理
        if ((minStage.intValue() == itemBo.getStageNo().intValue()) && buildItemBo.getRepaidBankAmount() != null) {
            clearingExtraComponentBo.setRepaidBankAmount(buildItemBo.getRepaidBankAmount());
            log.info(repayTransBo.getBizSerial() + "数禾扣款三方分账已分金额扩展字段塞值为" + buildItemBo.getRepaidBankAmount());
        }
        //三方分账数禾扣已分数禾金额repaidShuHeAmount塞值处理
        if ((minStage.intValue() == itemBo.getStageNo().intValue()) && buildItemBo.getRepaidShuHeAmount() != null) {
            clearingExtraComponentBo.setRepaidShuHeAmount(buildItemBo.getRepaidShuHeAmount());
            log.info(repayTransBo.getBizSerial() + "数禾扣款三方分账已分金额扩展字段塞值为" + buildItemBo.getRepaidShuHeAmount());
        }

        return JSON.toJSONString(clearingExtraComponentBo);
    }

    protected void setShuheAmount(ClearingExtraComponentBo clearingExtraComponentBo, RepayTransBo repayTransBo, RepayPlanItemBo itemBo) {
        if (Optional.ofNullable(clearingExtraComponentBo.getShuheAmount()).orElse(0) > 0) {
            return;
        }
        boolean ifRecordShuheAmount = false;
        if (StringUtils.isNotBlank(repayTransBo.getBizSerial())) {
            TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
            //扩宽渠道为资方扣，或者小贷扣，则记录数禾金额
            ifRecordShuheAmount = Objects.equals(itemBo.getFund(), transLog.getDeductChannel());
            // 联合贷线上扣渠道为资方扣
            if (BooleanUtils.isTrue(repayTransBo.getJointLoan())) {
                ifRecordShuheAmount = repayTransBo.getLeadBank() != null && Objects.equals(repayTransBo.getLeadBank(), transLog.getDeductChannel());
            }
        }
        if (clearingConfigs.getFundSubAccountBanks().contains(itemBo.getFund())) {
            ifRecordShuheAmount = true;
        }
        // 存在还款试算
        if (repayTransBo.getRepayTrialResp() != null && repayTransBo.getRepayReq() != null && ifRecordShuheAmount) {
            // 如果存在还款试算结果和还款请求，且未资方扣款，则获取对应担保费和资方金额
            // 资方扣款，纪录拓展参数
            Integer repayTotal = Optional.ofNullable(repayTransBo.getRepayReq().getRepayTotal()).orElse(0);
            Integer trialAmount = Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).orElse(BigDecimal.ZERO).intValue();
            if (trialAmount >= 0) {
                clearingExtraComponentBo.setBankAmount(trialAmount);
                clearingExtraComponentBo.setRepaidBankAmount(trialAmount);
                clearingExtraComponentBo.setShuheAmount(subtract(repayTotal, clearingExtraComponentBo.getBankAmount()));
                clearingExtraComponentBo.setRepaidShuHeAmount(subtract(repayTotal, clearingExtraComponentBo.getBankAmount()));
                return;
            }
        }

        // 从还款结果的成分中获取
        if (repayTransBo.getRepayResult() != null && CollectionUtils.isNotEmpty(repayTransBo.getRepayResult().getComponents())) {
            Integer bankAmount = repayTransBo.getRepayResult().getComponents().stream()
                    .filter(item -> !ComponentsEnum.WARRANTY_FEE.name().equals(item.getType()))
                    .mapToInt(item -> Optional.ofNullable(item.getAmount()).orElse(0))
                    .sum();
            clearingExtraComponentBo.setBankAmount(bankAmount);
            clearingExtraComponentBo.setRepaidBankAmount(bankAmount);
            int repayAmount = Optional.ofNullable(repayTransBo.getRepayResult().getRepayAmount()).orElse(0L).intValue();
            clearingExtraComponentBo.setShuheAmount(subtract(repayAmount, bankAmount));
            clearingExtraComponentBo.setRepaidShuHeAmount(subtract(repayAmount, bankAmount));
            return;
        }

        // 正常还款
        if (repayTransBo.getRepayReq() != null && ifRecordShuheAmount) {
            Integer repayTotal = Optional.ofNullable(repayTransBo.getRepayReq().getRepayTotal()).orElse(0);

            clearingExtraComponentBo.setBankAmount(itemBo.getDueTotalAmount());
            clearingExtraComponentBo.setRepaidBankAmount(itemBo.getDueTotalAmount());
            clearingExtraComponentBo.setShuheAmount(subtract(repayTotal, clearingExtraComponentBo.getBankAmount()));
            clearingExtraComponentBo.setRepaidShuHeAmount(subtract(repayTotal, clearingExtraComponentBo.getBankAmount()));
        }

    }


    /**
     * 构建还款计划相关信息
     *
     * @param buildItemBo
     * @return
     */
    abstract List<RepayPlanItemBo> buildRepayPlanItemBo(BuildItemBo buildItemBo);

    /**
     * 检查还款计划并根据某些条件重置对应的指标
     *
     * @param repayPlanItemBo
     * @param origRepayPlanItemBo
     * @param buildItemBo
     */
    protected void checkAndResetItemBo(RepayPlanItemBo repayPlanItemBo, RepayPlanItemBo origRepayPlanItemBo, BuildItemBo buildItemBo) {

    }

    /**
     * 获取本次还款的期数集
     *
     * @param repayTransBo
     * @return
     */
    protected List<Integer> stageList(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo == null ? null : repayTransBo.getRepayReq();
        if (repayReq == null) {
            return null;
        }

        String bizSerial = repayReq.getBizSerial();
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        if (transLog == null) {
            return null;
        }
        List<Integer> stageList = new ArrayList<>();

        if (transLog.getBeginStage() == null || transLog.getEndStage() == null) {

            List<RepayReq.StagePlanBo> stagePlans = repayReq.getStagePlans();
            if (CollectionUtils.isEmpty(stagePlans)) {
                return null;
            }
            stageList = stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
            return stageList;
        }

        int beginStage = transLog.getBeginStage();
        int endStage = transLog.getEndStage();
        int i = beginStage;
        while (true) {
            stageList.add(i);
            ++i;
            if (i > endStage) {
                break;
            }
        }
        return stageList;
    }

    /**
     * 检查是否提前还款
     *
     * @param stageOrder
     * @param lastStagePlan
     * @param repayPlanItemBo
     * @return
     */
    protected boolean checkEarlyRepay(StageOrder stageOrder, StagePlan lastStagePlan, RepayPlanItemBo repayPlanItemBo) {
        return clearingCheckHelper.checkEarlyRepay(stageOrder, lastStagePlan, repayPlanItemBo);
    }

    @Override
    public boolean supportInterfaceSettlement(StageOrder stageOrder) {
        return clearingCheckHelper.supportInterfaceSettlement(stageOrder);
    }

    protected static Integer subtract(Integer left, Integer right) {
        return checkAmount(IntegerMathUtil.minus(left, right));
    }

    protected static Integer checkAmount(Integer amount) {
        return Optional.ofNullable(amount).orElse(0) > 0 ? amount : 0;
    }

    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }
}
