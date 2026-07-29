package cn.caijiajia.channelcore.difference.fql.handle.loan;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.repay.RepayStateEnum;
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
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_FORMAT;

/**
 * @author wuxiaoxing
 * @date 2022/11/7 16:50
 */
@RestFulHandler(name = "todayRepayAmount", describe = "【接口】当前需还金额")
public class FqlTodayRepayAmountHandler extends AbsRestFulHandlerService<FqlTodayRepayAmountRequest, FqlTodayRepayAmountResponse> {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;


    @Override
    public void verifyParameter(FqlTodayRepayAmountRequest request) throws BizException {
        return;
    }

    @Override
    public FqlTodayRepayAmountResponse handle(FqlTodayRepayAmountRequest request) throws ServiceException {
        List<LendOrder> lendOrderList = lendBasicService.queryUnPayOffOrdersByCuidAndChannel(request.getOpenId(), FQL_ROUTENAME);
        if (CollectionUtils.isEmpty(lendOrderList)) {
            return null;
        }
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendOrderList.get(0).getUid(), null,
                lendOrderList.stream().map(LendOrder::getOrderNo).collect(Collectors.toList()), true);
        List<PlanInfo> planInfoList = new ArrayList<>();
        stageOrderInfoResp.getOrdersInfoList().forEach(ordersInfo -> {
            PlanInfo planInfo = ordersInfo.getPlanInfoList().stream()
                    .filter(e -> !"PAY_OFF".equals(e.getLendStatus()))
                    .min(Comparator.comparing(PlanInfo::getRepaymentDate))
                    .orElse(null);
            if (Objects.nonNull(planInfo)) {
                planInfoList.add(planInfo);
            }
        });

        if (CollectionUtils.isEmpty(planInfoList)) {
            return null;
        }
        Map<String, List<PlanInfo>> dateListMap = planInfoList.stream()
                .collect(Collectors.groupingBy(e -> DateUtil.convert2Str(e.getRepaymentDate(), STANDARD_DATE_FORMAT)));
        String repayDate = dateListMap.keySet().stream().min(Comparator.comparing(Function.identity())).orElse(null);
        List<PlanInfo> todayRepayAmountList = dateListMap.get(repayDate);
        int overdueDays = DateUtil.getDiffDays(DateUtil.convert2Date(repayDate, STANDARD_DATE_FORMAT), new Date());

        return FqlTodayRepayAmountResponse.builder()
                .current(FqlTodayRepayAmountResponse.Current.builder()
                        .repayState(overdueDays > 0 ? RepayStateEnum.EXCEED.getCode() : RepayStateEnum.LENDING.getCode())
                        .repayAmount(NumberUtil.fen2YuanDouble(todayRepayAmountList.stream().mapToInt(PlanInfo::getLeftAmount).sum()))
                        .repayDate(repayDate)
                        .overdueDate(overdueDays > 0 ? repayDate : null)
                        .overdueDays(overdueDays > 0 ? overdueDays : null)
                        .build())
                .build();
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
