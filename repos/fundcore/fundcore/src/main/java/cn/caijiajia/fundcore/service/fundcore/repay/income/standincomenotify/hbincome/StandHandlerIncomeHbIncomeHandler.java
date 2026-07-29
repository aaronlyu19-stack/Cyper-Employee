package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene.DefaultHbIncomeSceneProcessor;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene.HbIncomeSceneProcessor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class StandHandlerIncomeHbIncomeHandler implements BaseStandIncomeNotifyHandler {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private List<HbIncomeSceneProcessor> hbIncomeSceneProcessors;
    @Autowired
    private DefaultHbIncomeSceneProcessor defaultHbIncomeSceneProcessor;
    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;
    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Autowired
    private IncomeNotifyPersonalizedServiceFactory incomeNotifyPersonalizedServiceFactory;

    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    /**
     * 标准入账-还呗入账
     * a. 更新分期、订单相关还呗状态金额等
     * b. 记录本次入账明细
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {

        incomeNotifyPersonalizedServiceFactory.beforeHbIncomeProcess(context, oriReq);

        // 更新 订单和分期状态相关字段
        updateStageStatus(context, oriReq);

        clearingRepayService.standRepayStatusAdjust(context);

        // 纪录入账信息
        fundStrandIncomeNotifyPusher.recordIncomeLog(oriReq);

    }


    /***
     * 修改stagePlan 和 stageOrder 状态数据
     *
     * @param incomeNotify 入账信息
     */
    public void updateStageStatus(StandIncomeNotifyContext context, IncomeNotify incomeNotify) {

        StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());

        if (CollectionUtils.isEmpty(context.getStageIncomeBos())) {
            return;
        }
        // 入账最后一期结清，认为订单维度结清
        boolean lastStagePayOff = context.getStageIncomeBos().stream().anyMatch(v -> v.getStageNo().equals(order.getTotalStage()));
        if (lastStagePayOff) {
            context.getSceneType().add(StandIncomeSceneType.LAST_STAGE_PAY_OFF);
        }

        /**
         * 分期计划，还呗相关数据变更
         * 业务场景：
         *     a. 默认场景，分期正常还款，订单最后一期结清
         *     b. HOLD场景，分期的提前还款（本息结清、正常结清）
         */
        HbIncomeSceneProcessor hbIncomeSceneProcessor = hbIncomeSceneProcessors.stream().sorted(Comparator.comparingInt(v -> v.scene().getSort())).filter(v -> v.support(context)).findFirst().orElse(defaultHbIncomeSceneProcessor);
        hbIncomeSceneProcessor.hand(context);

    }

    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.HB_INCOME;
    }
}
