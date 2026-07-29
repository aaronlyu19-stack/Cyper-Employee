package cn.caijiajia.channelcore.difference.defaults.handle.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.UserDebtQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.UserDebtQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户欠款信息查询
 */
@RestFulHandler(name = "userDebtQuery", describe = "【接口】用户欠款信息查询")
public class UserDebtQueryHandlerService extends AbsRestFulHandlerService<UserDebtQueryRequest, UserDebtQueryResponse> {

    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private LoanDelegator loanDelegator;

    /**
     * 校验
     * @param userDebtQueryRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(UserDebtQueryRequest userDebtQueryRequest) throws BizException {

    }

    /**
     * 处理用户债务查询请求。
     * 根据用户债务查询请求，通过调用相关服务，查询并组装用户的债务信息。
     * 如果提供了第三方订单号，将查询该订单的债务信息；
     * 否则，将查询用户所有已成功借贷的订单的债务信息。
     *
     * @param userDebtQueryRequest 用户债务查询请求对象，包含用户ID和第三方订单号等信息。
     * @return UserDebtQueryResponse 用户债务查询响应对象，包含用户的债务详情。
     * @throws ServiceException 如果查询过程中出现异常，将抛出服务异常。
     */
    @Override
    public UserDebtQueryResponse handle(UserDebtQueryRequest userDebtQueryRequest) throws ServiceException {
        // 获取当前渠道信息
        String channel = HttpReqContextLocal.getChannel();
        List<LendOrder> lendOrders = Lists.newArrayList();
        // 根据请求中是否包含第三方订单号，选择不同的查询逻辑
        if (StringUtils.isNotBlank(userDebtQueryRequest.getThirdOrderNo())) {
            // 根据第三方订单号和渠道查询借贷订
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(userDebtQueryRequest.getThirdOrderNo(), channel);
            if (Objects.nonNull(lendOrder) && LendOrderStatusEnum.isLendSuc(lendOrder.getLoanStatus())) {
                throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                        ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
            }
            lendOrders.add(lendOrder);
        } else {
            // 查询用户所有已成功借贷的订单
            lendOrders = lendBasicService.queryLendSuccessOrdersByCuidAndChannel(userDebtQueryRequest.getUserId(), channel);
        }

        List<OrdersInfo.PlanInfo> unPayOffPlanInfoList = Lists.newArrayList();

        Integer totalAmount = 0;
        Integer totalLeftAmount = 0;
        // 如果存在借贷订单，进一步查询订单的还款计划信息
        if (CollectionUtils.isNotEmpty(lendOrders)) {
            // 根据订单号列表查询还款计划
            StageOrdersResp stageOrdersResp = loanDelegator.getOrdersInfo(lendOrders.get(0).getUid(), null,
                    Lists.newArrayList(lendOrders.stream().map(LendOrder::getOrderNo).collect(Collectors.toList())), true);

            // 筛选出未还清且已逾期的还款计划
            for (OrdersInfo ordersInfo : stageOrdersResp.getOrdersInfoList()) {
                if (!StageOrderStatus.PAY_OFF.name().equals(ordersInfo.getLendStatus())) {
                    totalAmount += ordersInfo.getOrderAmount();
                    for (OrdersInfo.PlanInfo planInfo : ordersInfo.getPlanInfoList()) {
                        if (!StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                            totalLeftAmount += planInfo.getLeftAmount();
                            unPayOffPlanInfoList.add(planInfo);
                        }
                    }
                }
            }
        }

        // 初始化用户债务查询响应对象
        UserDebtQueryResponse userDebtQueryResponse = new UserDebtQueryResponse();
        // 如果存在逾期的还款计划，计算逾期天数和最早还款日期，并累加各金额
        if (CollectionUtils.isNotEmpty(unPayOffPlanInfoList)) {
            List<Integer> overDueDays = Lists.newArrayList();
            List<Date> repayDateList = unPayOffPlanInfoList.stream().map(OrdersInfo.PlanInfo::getRepaymentDate).collect(Collectors.toList());
            Date minDate = repayDateList.stream().min(Comparator.comparing(Function.identity())).orElse(null);
            // 逾期和到期
            List<OrdersInfo.PlanInfo> planInfoList = unPayOffPlanInfoList.stream()
                    .filter(planInfo -> planInfo.getRepaymentDate().before(new Date()))
                    .collect(Collectors.toList());
            if(CollectionUtils.isEmpty(planInfoList)){
                planInfoList = unPayOffPlanInfoList.stream()
                        .filter(planInfo -> DateUtil.isSameDay(planInfo.getRepaymentDate(), minDate))
                        .collect(Collectors.toList());
            }

            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                overDueDays.add(Math.max(0, DateUtil.getDiffDays(planInfo.getRepaymentDate(), new Date())));
                // 累加各项金额
                userDebtQueryResponse.setLeftAmount(userDebtQueryResponse.getLeftAmount() + planInfo.getLeftAmount());
                userDebtQueryResponse.setLeftPrincipal(userDebtQueryResponse.getLeftPrincipal() + planInfo.getLeftPrincipal());
                userDebtQueryResponse.setLeftFee(userDebtQueryResponse.getLeftFee() + planInfo.getLeftFee());
                userDebtQueryResponse.setLeftInterest(userDebtQueryResponse.getLeftInterest() + planInfo.getLeftInterest());
                userDebtQueryResponse.setLeftLateFee(userDebtQueryResponse.getLeftLateFee() + planInfo.getLeftLateFee());
                userDebtQueryResponse.setLeftWarrantyFee(userDebtQueryResponse.getLeftWarrantyFee() + planInfo.getLeftWarrantyFee());
                userDebtQueryResponse.setLeftPrepaymentFee(userDebtQueryResponse.getLeftPrepaymentFee() + planInfo.getLeftPrepaymentFee());
            }
            // 设置最逾期天数和最早还款日期
            userDebtQueryResponse.setAmount(totalAmount);
            userDebtQueryResponse.setTotalLeftAmount(totalLeftAmount);
            userDebtQueryResponse.setOverDueDays(CollectionUtils.isNotEmpty(overDueDays)?overDueDays.stream().max(Comparator.comparing(Function.identity())).orElse(0):0);
            userDebtQueryResponse.setRepayDate(minDate);
        }
        return userDebtQueryResponse;
    }

    /**
     * 请求转换
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
