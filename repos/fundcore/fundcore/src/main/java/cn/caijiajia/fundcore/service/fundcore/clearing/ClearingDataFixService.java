package cn.caijiajia.fundcore.service.fundcore.clearing;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FixRepayPlanResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingSparklingRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingFixType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingSparklingRepayPlanHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCopyHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author MJC
 * @create 2022/6/1
 * @desc 清结算 数据修复
 **/
@Slf4j
@Service
public class ClearingDataFixService {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private ClearingSparklingRepayPlanHandler clearingSparklingRepayPlanHandler;

    public FixRepayPlanResp fixRepayPlan(FixRepayPlanReq req) {
        FixRepayPlanResp resp = new FixRepayPlanResp();
        RepayPlanItemBo repayPlanItemBo = repayPlanService.getRepayPlanByOrderNo(req.getStageOrderNo(), req.getStageNo());

        checkData(req, repayPlanItemBo);
        String lockKey = lockKey(req.getBank(), req.getStageOrderNo());
        try {
            distributedLock.lock(lockKey);

            RepayPlanItemBo fixRepayPlanBo = convertRepayPlanBo(req, repayPlanItemBo);
            Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = new HashMap<>();
            currRepayPlanItemBoMap.put(repayPlanItemBo.getStageNo(), repayPlanItemBo);

            clearingRepayRepository.updateRepayPlanByDueAdjust(Arrays.asList(fixRepayPlanBo), currRepayPlanItemBoMap);

            updateStagePlan(fixRepayPlanBo);

            changeRepaidAmount(repayPlanItemBo, fixRepayPlanBo);

            updateStageOrder(fixRepayPlanBo);
        } catch (Exception e) {
            log.warn("ClearingDataFixService,数据修复异常，{}", JSON.toJSONString(req), e);
        } finally {
            distributedLock.unlock(lockKey);
        }
        return resp;

    }

    private void changeRepaidAmount(RepayPlanItemBo repayPlanItemBo, RepayPlanItemBo fixRepayPlanBo) {
        if (Optional.ofNullable(fixRepayPlanBo.getActualRepaidTotalAmount()).orElse(0) == 0 ||
                StringUtils.isBlank(fixRepayPlanBo.getActualLabel()) || StringUtils.isBlank(fixRepayPlanBo.getLastActualRepaidDate())) {
            return;
        }
        boolean actualChange = ClearingCompareHelper.checkActualChange(fixRepayPlanBo, repayPlanItemBo);
        if (actualChange) {
            SparklingRepayPlanDto repayPlanDto = new SparklingRepayPlanDto();
            repayPlanDto.setBank(fixRepayPlanBo.getFund());
            repayPlanDto.setAssetId(fixRepayPlanBo.getAssetId());
            repayPlanDto.setDueLabel(fixRepayPlanBo.getActualLabel());
            repayPlanDto.setStageOrderNo(fixRepayPlanBo.getStageOrderNo());
            SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo amountItemBo = new SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo();
            amountItemBo.setStageNo(fixRepayPlanBo.getStageNo());
            amountItemBo.setPrincipal(fixRepayPlanBo.getActualRepaidPrincipal());
            amountItemBo.setInterest(fixRepayPlanBo.getActualRepaidInterest());
            amountItemBo.setPenalty(fixRepayPlanBo.getActualRepaidPenalty());
            amountItemBo.setBreachOverdue(fixRepayPlanBo.getActualRepaidBreachOverdue());
            amountItemBo.setBreachEarlySettle(fixRepayPlanBo.getActualRepaidBreachEarlySettle());
            amountItemBo.setFee(fixRepayPlanBo.getActualRepaidFee());
            amountItemBo.setCharge(fixRepayPlanBo.getActualRepaidCharge());
            amountItemBo.setRepaidDate(fixRepayPlanBo.getLastActualRepaidDate());
            repayPlanDto.setAmountItemBos(Arrays.asList(amountItemBo));
            clearingSparklingRepayPlanHandler.handle(ClearingSparklingRepayPlanContext.builder().repayPlanDto(repayPlanDto).build());
        }
    }

    private void updateStageOrder(RepayPlanItemBo fixRepayPlanBo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(fixRepayPlanBo.getStageOrderNo());

        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        // hb 存在未结清的
        boolean hbNotAllRepay = repayPlanItemBoList.stream().anyMatch(repayPlanItemBo1 -> ClearingRepayPlanStatusEnum.
                ALL_REPAY.getCode() != repayPlanItemBo1.getHbStatus());
        // fund 存在未结清的
        boolean fundNotAllRepay = repayPlanItemBoList.stream().anyMatch(repayPlanItemBo1 -> ClearingRepayPlanStatusEnum.
                ALL_REPAY.getCode() != repayPlanItemBo1.getFundStatus());

        boolean change = false;
        StageOrder changeStageOrder = new StageOrder();
        changeStageOrder.setId(stageOrder.getId());
        changeStageOrder.setStageOrderNo(stageOrder.getStageOrderNo());
        if (hbNotAllRepay && !StageOrderStatus.LENDING.name().equals(stageOrder.getHbStatus())) {
            change = true;
        }
        if (fundNotAllRepay && !StageOrderStatus.LENDING.name().equals(stageOrder.getFundStatus())) {
            change = true;
        }
        // 不存在变更
        if (!change) {
            return;
        }
        changeStageOrder.setHbStatus(hbNotAllRepay ? StagePlanStatusEnum.LENDING.name() : StagePlanStatusEnum.PAY_OFF.name());
        changeStageOrder.setFundStatus(fundNotAllRepay ? StagePlanStatusEnum.LENDING.name() : StagePlanStatusEnum.PAY_OFF.name());
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoList.stream().filter(v -> v.getStageNo().equals(stageOrder.getTotalStage())).findFirst().get();
        changeStageOrder.setSettleUpAt(hbNotAllRepay ? null : repayPlanItemBo.getHbRepaidTime());
        changeStageOrder.setFundRepayTime(fundNotAllRepay ? null : repayPlanItemBo.getFundRepaidTime());

        stageOrderService.updateByPrimaryKeySelective(changeStageOrder);
    }

    private void updateStagePlan(RepayPlanItemBo fixRepayPlanBo) {
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(fixRepayPlanBo.getStageOrderNo(), fixRepayPlanBo.getStageNo());
        StagePlan changeStagePlan = new StagePlan();
        changeStagePlan.setId(stagePlan.getId());
        changeStagePlan.setActualAmount(fixRepayPlanBo.getActualRepaidTotalAmount());
        changeStagePlan.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == fixRepayPlanBo.getFundStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
        changeStagePlan.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == fixRepayPlanBo.getHbStatus() ? StagePlanStatusEnum.PAY_OFF.name() : StagePlanStatusEnum.LENDING.name());
        changeStagePlan.setHbRepaidTime(fixRepayPlanBo.getHbRepaidTime());
        changeStagePlan.setFundRepaidTime(fixRepayPlanBo.getFundRepaidTime());
        stagePlanService.updateByPrimaryKeySelective(changeStagePlan);
    }

    private void checkData(FixRepayPlanReq req, RepayPlanItemBo repayPlanItemBo) {
        if (StringUtils.isEmpty(req.getStageOrderNo()) || req.getStageNo() == null) {
            throw new RuntimeException("未指定期数");
        }
        if (req.getFundStatus() != null && ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() != req.getFundStatus().byteValue() && StringUtils.isEmpty(req.getFundRepaidTime())) {
            throw new RuntimeException("资方状态非未还，缺少资方还款时间");
        }
        if (req.getHbStatus() != null && ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() != req.getHbStatus().byteValue() && StringUtils.isEmpty(req.getHbRepaidTime())) {
            throw new RuntimeException("资方状态非未还，缺少资方还款时间");
        }
        if (Optional.ofNullable(repayPlanItemBo.getActualRepaidTotalAmount()).orElse(0) > 0) {
            if (req.getActualLabel() == null || req.getFundRepaidTime() == null || req.getDeductChannel() == null) {
                throw new RuntimeException("资方已结算，排查实打标or资方还款时间 or 扣款渠道!");
            }
            if (req.getActualRepaidPrincipal() == null && req.getActualRepaidPenalty() == null && req.getActualRepaidInterest() == null && req.getActualRepaidBreachOverdue() == null &&
                    req.getActualRepaidBreachEarlySettle() == null && req.getActualRepaidFee() == null && req.getActualRepaidCharge() == null) {
                throw new RuntimeException("资方已结算，排查实结金额不能为空");
            }
        }
    }

    private RepayPlanItemBo convertRepayPlanBo(FixRepayPlanReq req, RepayPlanItemBo repayPlanItemBo) {
        RepayPlanItemBo result = new RepayPlanItemBo();
        BeanUtils.copyProperties(repayPlanItemBo, result);
        ClearingCopyHelper.copy(result, req);
        result.setAgreedRepayDate(DateUtils.stringToDate(req.getAgreedRepayDate(), DateStyle.YYYY_MM_DD));
        result.setFundStatus(req.getFundStatus().byteValue());
        result.setHbStatus(req.getHbStatus().byteValue());
        result.setFundRepaidTime(DateUtils.stringToDate(req.getFundRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        result.setHbRepaidTime(DateUtils.stringToDate(req.getHbRepaidTime(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        result.setLastActualRepaidDate(DateUtils.dateToString(result.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        result.setAheadStatus(Optional.ofNullable(req.getAheadStatus()).orElse(0) > 0 ? true : false);
        result.setRepayMode(req.getRepayMode());
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
        clearingExtraComponentBo.setShuheAmount(req.getShuheAmount());
        clearingExtraComponentBo.setBankAmount(req.getBankAmount());
        clearingExtraComponentBo.setRepaidShuHeAmount(req.getShuheAmount());
        clearingExtraComponentBo.setRepaidBankAmount(req.getBankAmount());
        clearingExtraComponentBo.setDeductChannel(req.getDeductChannel());
        result.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));

        // 总费用
        int dueTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(result.getDuePrincipal(), result.getDueBreachOverdue(), result.getDueBreachEarlySettle(),
                result.getDueFee(), result.getDueCharge(), result.getDuePenalty(), result.getDueInterest()), result.getDueReduAmount());
        result.setDueTotalAmount(dueTotalAmount);
        int actualTotalAmount = IntegerMathUtil.add(result.getActualRepaidPrincipal(), result.getActualRepaidPenalty(), result.getActualRepaidInterest(), result.getActualRepaidBreachOverdue(),
                result.getActualRepaidBreachEarlySettle(), result.getActualRepaidFee(), result.getActualRepaidCharge());
        result.setActualRepaidTotalAmount(actualTotalAmount);
        buildUnpaidAmount(result);
        return result;
    }

    /**
     * 构建未还本金成分
     *
     * @param buildBo
     */
    protected void buildUnpaidAmount(RepayPlanItemBo buildBo) {

        // 更新对应未还信息
        buildBo.setUnpaidPrincipal(IntegerMathUtil.minus(buildBo.getDuePrincipal(), buildBo.getActualRepaidPrincipal()));
        buildBo.setUnpaidInterest(IntegerMathUtil.minus(buildBo.getDueInterest(), buildBo.getActualRepaidInterest()));
        buildBo.setUnpaidPenalty(IntegerMathUtil.minus(buildBo.getDuePenalty(), buildBo.getActualRepaidPenalty()));
        buildBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(buildBo.getDueBreachOverdue(), buildBo.getActualRepaidBreachOverdue()));
        buildBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(buildBo.getDueBreachEarlySettle(), buildBo.getActualRepaidBreachEarlySettle()));
        buildBo.setUnpaidFee(IntegerMathUtil.minus(buildBo.getDueFee(), buildBo.getActualRepaidFee()));
        buildBo.setUnpaidCharge(IntegerMathUtil.minus(buildBo.getDueCharge(), buildBo.getActualRepaidCharge()));
        buildBo.setUnpaidReduAmount(buildBo.getDueReduAmount());
        int unpaidTotalAmount = IntegerMathUtil.add(buildBo.getUnpaidPrincipal(), buildBo.getUnpaidPenalty(), buildBo.getUnpaidInterest(), buildBo.getUnpaidBreachOverdue(),
                buildBo.getUnpaidBreachEarlySettle(), buildBo.getUnpaidFee(), buildBo.getUnpaidCharge()) - buildBo.getDueReduAmount();
        buildBo.setUnpaidTotalAmount(unpaidTotalAmount);

    }

    private String lockKey(String bank, String stageOrderNo) {
        return ClearingCommonHelper.lockKey(bank, stageOrderNo);
    }

}
