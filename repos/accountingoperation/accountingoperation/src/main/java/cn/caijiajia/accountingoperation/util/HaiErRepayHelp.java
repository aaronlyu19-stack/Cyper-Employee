package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;

import java.util.List;

import static cn.caijiajia.accountingoperation.common.constants.Constants.Error.Client.*;

/**
 * 海尔消金还款
 *
 * @author GengZhuozhuo
 * @date 2019-04-28
 */
public class HaiErRepayHelp {

    /**
     * 单期还款限制
     *
     * @param stageOrder
     * @param currentStagePlan
     * @param externalConfigs
     * @return
     */
    public static void signRepayLimit(OrderInfo stageOrder, OrderInfo.PlanInfo currentStagePlan, Configs externalConfigs) {

        if (currentStagePlan == null) {
            // 当前分期不存在

            throw new CjjClientException(2003, PLAN_INFO_NOT_EXIST);
        }

        if (!canSignEarlySettle(currentStagePlan, stageOrder, externalConfigs) &&
                new DateTime(currentStagePlan.getRepaymentDate()).withTimeAtStartOfDay().minusDays(externalConfigs.getSignRepayLimit()).isAfterNow()) {
            // 不能提前结清 或者 海尔消金还款日 - 单期可提前结清天数限制 <= 当前时间 (提前结清时间限制未通过)

            throw new CjjClientException(2004, CURRENT_STAGE_NOT_ARRIVEDREPAY_TIME);
        }

    }

    /**
     * 单期能提前结清
     *
     * @param currentStagePlan
     * @param stageOrder
     * @param externalConfigs
     * @return
     */
    private static Boolean canSignEarlySettle(OrderInfo.PlanInfo currentStagePlan, OrderInfo stageOrder, Configs externalConfigs) {

        // 当前分期是此订单第几期
        Integer currentStageNo = currentStagePlan.getStageNo();
        if (!stageOrder.getStage().equals(currentStageNo)) {
            // 非最后一期
            return false;
        }

        if (externalConfigs.getLastStageEarlySettleConfigSwitch() != null &&
                externalConfigs.getLastStageEarlySettleConfigSwitch().equals(1)) {
            // 最后一期提前结清开关，打开

            return true;
        }

        List<String> lastStageEarlySettleStageOrderNos = externalConfigs.getLastStageEarlySettleStageOrderNos();
        return !CollectionUtils.isEmpty(lastStageEarlySettleStageOrderNos) && lastStageEarlySettleStageOrderNos.contains(stageOrder.getOrderNo());
    }

    /**
     * 多笔分期是否能够提前还款
     *
     * @param stageOrder
     * @param externalConfigs
     * @return
     */
    public static void canRepay(OrderInfo stageOrder, Configs externalConfigs) {

        // 海尔消金多期提前还款，每期可提前时间限制
        Integer repayLimitDay = externalConfigs.getRepayLimitDay();

        for (OrderInfo.PlanInfo currentPlanInfo : stageOrder.getPlanInfoList()) {

            DateTime nowDateTime = DateTime.now().withTimeAtStartOfDay();
            // 分期还款时间
            DateTime repaymentDateTime = new DateTime(currentPlanInfo.getRepaymentDate()).withTimeAtStartOfDay();
            // 可提前还款时间
            DateTime limitRepaymentDateTime = new DateTime(currentPlanInfo.getRepaymentDate()).minusDays(repayLimitDay).withTimeAtStartOfDay();

            if (!repaymentDateTime.isBefore(nowDateTime) && !limitRepaymentDateTime.isAfter(nowDateTime)) {
                // 提前n天内不让结清

                String info = String.format("距还款日，提前%d天内不让结清", repayLimitDay);
                throw new CjjClientException(2005, info);
            }

            if (StageOrderStatusEnum.PAY_OFF.toString().equals(currentPlanInfo.getLendStatus())) {
                // 已还清

                throw new CjjClientException(2006, EXIST_PAYOFF_STAGE);
            }

        }

    }

}
