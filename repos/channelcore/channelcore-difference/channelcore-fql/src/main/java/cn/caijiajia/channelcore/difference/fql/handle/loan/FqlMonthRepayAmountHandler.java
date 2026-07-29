package cn.caijiajia.channelcore.difference.fql.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlMonthRepayAmountResponse;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlTodayRepayAmountRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.loan.FqlTodayRepayAmountResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.OrdersInfo.PlanInfo;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "monthRepayAmount", describe = "【接口】月账单")
public class FqlMonthRepayAmountHandler extends AbsRestFulHandlerService<FqlMonthRepayAmountRequest, FqlMonthRepayAmountResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;


    @Override
    public void verifyParameter(FqlMonthRepayAmountRequest request) throws BizException {
        return;
    }

    @Override
    public FqlMonthRepayAmountResponse handle(FqlMonthRepayAmountRequest request) throws ServiceException {
        List<LendOrder> lendOrderList = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME);
        if (CollectionUtils.isEmpty(lendOrderList)) {
            return null;
        }
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrderList.get(0).getUid(), null,
                lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList()), true);

        String queryMonth = request.getYear() + "-" + (request.getMonth() < 10 ? "0" + request.getMonth() : request.getMonth());
        Map<String, List<OrdersInfo.PlanInfo>> planInfoListMap = Maps.newHashMap();
        stageOrderInfoResp.getOrdersInfoList().forEach(ordersInfo -> {
            List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();
            ordersInfo.getPlanInfoList().forEach(planInfo -> {
                String repayMonth = StringUtils.substring(DateUtil.convert2Str(planInfo.getRepaymentDate(), STANDARD_DATE_FORMAT), 0, 7);
                if (queryMonth.equals(repayMonth)) {
                    planInfoList.add(planInfo);
                }
            });
            if (CollectionUtils.isNotEmpty(planInfoList)) {
                planInfoListMap.put(ordersInfo.getOrderNo(), planInfoList);
            }
        });

        if (MapUtils.isEmpty(planInfoListMap)) {
            return null;
        }
        Map<String, OrdersInfo> ordersInfoMap = stageOrderInfoResp.getOrdersInfoList().stream().collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
        Map<String, LendOrder> lendOrderMap = lendOrderList.stream().collect(Collectors.toMap(LendOrder::getOrderNo, Function.identity()));
        List<FqlMonthRepayAmountResponse.Item> itemList = Lists.newArrayList();
        int repayAmount = 0;
        int paidAmount = 0;
        for (Map.Entry<String, List<PlanInfo>> listEntry : planInfoListMap.entrySet()) {
            LendOrder lendOrder = lendOrderMap.get(listEntry.getKey());
            OrdersInfo ordersInfo = ordersInfoMap.get(listEntry.getKey());
            for (PlanInfo planInfo : listEntry.getValue()) {
                FqlMonthRepayAmountResponse.Item item = FqlMonthRepayAmountResponse.Item.builder()
                        .fqIndex(planInfo.getStageNo())
                        .fqlOrderId(lendOrder.getSerial())
                        .partnerOrderId("H" + lendOrder.getSerial())
                        .repayId(planInfo.getStagePlanNo())
                        .fqNum(lendOrder.getStage())
                        .yearRate(ordersInfo.getAnnualFeeRate().multiply(new BigDecimal(100)).intValue())
                        .repayDate(DateUtil.convert2Str(planInfo.getRepaymentDate(), STANDARD_DATE_FORMAT))
                        .realRepayDate(StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus()) ? DateUtil.convert2Str(planInfo.getRepaidAt(), STANDARD_DATE_FORMAT) : null)
                        .monPay(NumberUtil.fen2YuanDouble(planInfo.getAmount()))
                        .dueAmount(NumberUtil.fen2YuanDouble(planInfo.getAmount()))
                        .repayAmount(NumberUtil.fen2YuanDouble(planInfo.getLeftAmount()))
                        .capitalAmount(NumberUtil.fen2YuanDouble(planInfo.getPrincipal()))
                        .feeAmount(NumberUtil.fen2YuanDouble(planInfo.getFee() + planInfo.getWarrantyFee() + planInfo.getPrepaymentFee()))
                        .serviceFee(NumberUtil.fen2YuanDouble(planInfo.getFee()))
                        .guaranteeFee(NumberUtil.fen2YuanDouble(planInfo.getWarrantyFee()))
                        .penaltyAmount(NumberUtil.fen2YuanDouble(planInfo.getLateFee() + planInfo.getInterest()))
                        .paidAmount(NumberUtil.fen2YuanDouble(planInfo.getAmount() - planInfo.getLeftAmount()))
                        .allowRepayState(new Date().after(new DateTime(planInfo.getRepaymentDate()).withTimeAtStartOfDay().toDate()) ? 1 : 2)
                        .ldAmount(NumberUtil.fen2YuanDouble(planInfo.getPrepaymentFee()))
                        .build();
                convertRepayState(planInfo, item);
                repayAmount += planInfo.getLeftAmount();
                paidAmount += planInfo.getAmount() - planInfo.getLeftAmount();
                itemList.add(item);
            }
        }

        FqlMonthRepayAmountResponse.Item item = itemList.stream()
                .filter(e -> RepayStateEnum.EXCEED.getCode().equals(e.getRepayState()))
                .max(Comparator.comparing(FqlMonthRepayAmountResponse.Item::getOverdueDays))
                .orElse(null);
        if (Objects.isNull(item)) {
            item = itemList.stream()
                    .filter(e -> RepayStateEnum.LENDING.getCode().equals(e.getRepayState()))
                    .min(Comparator.comparing(FqlMonthRepayAmountResponse.Item::getRepayDate))
                    .orElse(null);
        }
        if (Objects.isNull(item)) {
            item = itemList.stream()
                    .filter(e -> RepayStateEnum.PAY_OFF.getCode().equals(e.getRepayState()))
                    .min(Comparator.comparing(FqlMonthRepayAmountResponse.Item::getRepayDate))
                    .orElse(null);
        }
        if (Objects.isNull(item)) {
            return null;
        }

        return FqlMonthRepayAmountResponse.builder()
                .repayState(item.getRepayState())
                .repayAmount(NumberUtil.fen2YuanDouble(repayAmount))
                .paidAmount(NumberUtil.fen2YuanDouble(paidAmount))
                .dueAmount(NumberUtil.fen2YuanDouble(repayAmount + paidAmount))
                .repayDate(item.getRepayDate())
                .overdueDate(item.getOverdueDate())
                .overdueDays(item.getOverdueDays())
                .repayDetailList(itemList.stream().sorted(Comparator.comparing(FqlMonthRepayAmountResponse.Item::getRepayDate)).collect(Collectors.toList()))
                .build();
    }

    private void convertRepayState(PlanInfo planInfo, FqlMonthRepayAmountResponse.Item item) {
        if ("PAY_OFF".equals(planInfo.getLendStatus())) {
            item.setRepayState(RepayStateEnum.PAY_OFF.getCode());
        } else {
            int overdueDays = DateUtil.getDiffDays(planInfo.getRepaymentDate(), new Date());
            if (overdueDays > 0) {
                item.setRepayState(RepayStateEnum.EXCEED.getCode());
                item.setOverdueDate(DateUtil.convert2Str(planInfo.getRepaymentDate(), STANDARD_DATE_FORMAT));
                item.setOverdueDays(overdueDays);
            } else {
                item.setRepayState(RepayStateEnum.LENDING.getCode());
            }
        }
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
