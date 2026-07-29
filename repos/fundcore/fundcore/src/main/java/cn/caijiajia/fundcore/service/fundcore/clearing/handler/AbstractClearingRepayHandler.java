package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/12
 * @desc 二清 还款计划处理类
 **/
@Slf4j
@Component
public abstract class AbstractClearingRepayHandler<T extends ClearingContext> implements IClearingBizType {

    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    protected ClearingSyncPlanService clearingSyncPlanService;
    @Autowired
    protected ClearingCommonService clearingCommonService;
    @Autowired
    protected ClearingCheckHelper clearingCheckHelper;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;
    @Autowired
    protected RepaySparklingRepayPlanService repaySparklingRepayPlanService;

    /**
     * 处理二清对应的业务逻辑
     *
     * @param t
     */
    public abstract void handle(T t);

    protected boolean supportBank(String bank) {
        return clearingCheckHelper.supportBank(bank);
    }

    protected boolean notSupportQueryPlan(String bank, String assetId) {
        return clearingCheckHelper.ifFetchLocalPlan(bank, assetId);
    }

    /**
     * 检查还款计划并根据某些条件重置对应的指标
     *
     * @param repayPlanItemBoList
     * @param stageOrder
     */
    protected void checkAndResetItemBo(List<RepayPlanItemBo> repayPlanItemBoList, StageOrder stageOrder) {
        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBoList) {
            checkAndResetItemBo(repayPlanItemBo, stageOrder);
        }
    }

    /**
     * 检查还款计划并根据某些条件重置对应的指标
     *
     * @param repayPlanItemBo
     * @param stageOrder
     */
    protected void checkAndResetItemBo(RepayPlanItemBo repayPlanItemBo, StageOrder stageOrder) {
        if (ifLightAsset(stageOrder)) {
            repayPlanItemBo.setFundStatus(setLightFundStatus(repayPlanItemBo));
            repayPlanItemBo.setHbStatus(repayPlanItemBo.getFundStatus());
            repayPlanItemBo.setHbRepaidTime(repayPlanItemBo.getFundRepaidTime());
            if (StringUtils.isBlank(repayPlanItemBo.getLastActualRepaidDate())) {
                repayPlanItemBo.setLastActualRepaidDate(
                        DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
            }
        }
    }

    private static Byte setLightFundStatus(RepayPlanItemBo itemBo) {
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == itemBo.getFundStatus()) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        if (itemBo.getUnpaidTotalAmount().equals(itemBo.getDueTotalAmount())) {
            return ClearingRepayPlanStatusEnum.NOT_REPAY.getCode();
        }
        if (itemBo.getUnpaidTotalAmount().intValue() <= 0 && itemBo.getFundRepaidTime() != null) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
    }

    protected boolean ifLightAsset(StageOrder stageOrder) {
        return clearingCheckHelper.ifLightAsset(stageOrder);
    }

    protected String lockKey(String bank, String stageOrderNo) {
        return ClearingCommonHelper.lockKey(bank, stageOrderNo);
    }

    protected static ClearingExtraComponentBo getExtraComponent(RepayPlanItemBo itemBo) {
        return ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
    }

    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }

}
