package cn.caijiajia.channelcore.difference.fql.service.notify;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.constants.lend.OrderStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepaySubStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlLendResultNotify;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlLoanStatusNotify;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlRepayResultNotify;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2023/3/30 17:33
 */
@Service
public class NotifyService {

    @Resource
    private CommonService commonService;

    @Resource
    private ILendQueryService lendQueryService;


    /**
     * 还款单状态变更回调
     *
     * @param fqlRepayResultNotify
     */
    public void repayResultNotify(FqlRepayResultNotify fqlRepayResultNotify) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.payStateChange");
        commonService.egressPost(FQL_ROUTENAME, "repayResultNotify", fqlRepayResultNotify, null, null);
    }

    /**
     * 交易订单状态变动回调
     *
     * @param lendOrder
     */
    public void lendNotify(LendOrder lendOrder) {
        FqlLendResultNotify fqlLendResultNotify = FqlLendResultNotify.builder()
                .openId(lendOrder.getCuid())
                .fqlOrderId(lendOrder.getSerial())
                .partnerOrderId("H" + lendOrder.getSerial())
                .orderState(convertOrderState(lendOrder.getLoanStatus()))
                .reason(lendOrder.getMessage())
                .paymentTime(Objects.nonNull(lendOrder.getLentTime())?DateUtil.convert2Str(lendOrder.getLentTime(), STANDARD_DATE_TIME_FORMAT):null)
                .fundProvider("还呗合作持牌机构")
                .loanPlatform("还呗")
                .build();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.orderStateChange");
        commonService.egressPost(SystemConstant.FQL_ROUTENAME, "lendResultNotify", fqlLendResultNotify, null, null);
    }

    private String convertOrderState(String loanStatus) {
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(loanStatus);
        switch (lendOrderStatusEnum) {
            case LEND_SUCCESS:
            case EXCEED:
                return OrderStateEnum.SUCCESS.getCode().toString();
            case LEND_FAIL:
            case SUBMIT_FAIL:
                return OrderStateEnum.FAIL.getCode().toString();
            case PAY_OFF:
                return OrderStateEnum.PAYOFF.getCode().toString();
            default:
                return OrderStateEnum.APPROVING.getCode().toString();
        }
    }

    /**
     * 账单信息回调
     *
     * @param lendOrder
     * @param stagePlanNoList
     */
    public void loanNotify(LendOrder lendOrder, List<String> stagePlanNoList) {
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);

        ordersInfo.getPlanInfoList().forEach(e -> {
            if (CollectionUtils.isEmpty(stagePlanNoList) || stagePlanNoList.contains(e.getStagePlanNo())) {
                FqlLoanStatusNotify fqlLoanStatusNotify = FqlLoanStatusNotify.builder()
                        .openId(lendOrder.getCuid())
                        .partnerRepayId(e.getStagePlanNo())
                        .fqlOrderId(lendOrder.getSerial())
                        .partnerOrderId("H" + lendOrder.getSerial())
                        .fqIndex(e.getStageNo())
                        .fqNum(lendOrder.getStage())
                        .paidAmount(NumberUtil.fen2YuanDouble(e.getPaidAmount()))
                        .realRepayDate(Objects.nonNull(e.getRepaidAt()) ? DateUtil.convert2Str(e.getRepaidAt(), STANDARD_DATE_FORMAT) : null)
                        .dueAmount(NumberUtil.fen2YuanDouble(e.getAmount()))
                        .monPay(NumberUtil.fen2YuanDouble(e.getAmount()))
                        .capitalAmount(NumberUtil.fen2YuanDouble(e.getPrincipal()))
                        .feeAmount(NumberUtil.fen2YuanDouble(e.getFee() + e.getWarrantyFee() + e.getPrepaymentFee()))
                        .serviceFee(NumberUtil.fen2YuanDouble(e.getFee()))
                        .guaranteeFee(NumberUtil.fen2YuanDouble(e.getWarrantyFee()))
                        .penaltyAmount(NumberUtil.fen2YuanDouble(e.getLateFee() + e.getInterest()))
                        .repayDate(DateUtil.convert2Str(e.getRepaymentDate(), STANDARD_DATE_FORMAT))
                        .ldAmount(NumberUtil.fen2YuanDouble(e.getPrepaymentFee()))
                        .build();
                convertRepayState(fqlLoanStatusNotify, e);
                HttpReqContextLocal.creation();
                HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.billStateChange");
                commonService.egressPost(SystemConstant.FQL_ROUTENAME, "stageStatusNotify", fqlLoanStatusNotify, null, null);
            }
        });
    }

    private void convertRepayState(FqlLoanStatusNotify fqlLoanStatusNotify, OrdersInfo.PlanInfo planInfo) {
        if ("PAY_OFF".equals(planInfo.getLendStatus())) {
            fqlLoanStatusNotify.setRepayState(RepayStateEnum.PAY_OFF.getCode());
            if (planInfo.getRepaidAt().before(planInfo.getRepaymentDate())) {
                fqlLoanStatusNotify.setRepaySubstate(RepaySubStateEnum.EARLY_PAY_OFF.getCode());
            } else if (planInfo.getRepaidAt().after(new DateTime(planInfo.getRepaymentDate()).plusDays(1).withTimeAtStartOfDay().toDate())) {
                fqlLoanStatusNotify.setRepaySubstate(RepaySubStateEnum.EXCEED_PAY_OFF.getCode());
                fqlLoanStatusNotify.setOverdueDate(DateUtil.convert2Str(planInfo.getRepaymentDate(), STANDARD_DATE_FORMAT));
            } else {
                fqlLoanStatusNotify.setRepaySubstate(RepaySubStateEnum.PAY_OFF.getCode());
            }
        } else {
            if (new Date().before(new DateTime(planInfo.getRepaymentDate()).plusDays(1).withTimeAtStartOfDay().toDate())) {
                fqlLoanStatusNotify.setRepayState(RepayStateEnum.LENDING.getCode());
            } else {
                fqlLoanStatusNotify.setRepayState(RepayStateEnum.EXCEED.getCode());
                fqlLoanStatusNotify.setOverdueDate(DateUtil.convert2Str(planInfo.getRepaymentDate(), STANDARD_DATE_FORMAT));
            }
        }
    }
}
