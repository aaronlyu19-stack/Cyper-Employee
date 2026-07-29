package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.CurrentBillRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.CurrentBillResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author by LZB
 * @Classname RepayPlanHandlerService
 * @Description 还款计划处理类
 * @Date 2020/7/20 14:37
 */
@RestFulHandler(name = "currentBill", describe = "【接口】当前账期服务")
public class CurrentBillHandlerService extends AbsRestFulHandlerService<CurrentBillRequest, CurrentBillResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(CurrentBillRequest request) throws BizException {

    }

    @Override
    public CurrentBillResponse handle(CurrentBillRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();

        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder", lendOrder);
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.EXCEED.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        //调用公共还款计划逻辑
        OrderInfoResp orderInfoResp = null;
        try {
            RepayPlanReq req = RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build();
            orderInfoResp = repayPlanService.getRepayPlan(req);
            //将公共service响应放入threadLocal方便convert层取值
            HttpReqContextLocal.get().getArguments().put("serviceData", orderInfoResp);
        } catch (ServiceException e) {
            logger.warn("还款计划获取失败", e);
            throw e;
        } catch (Exception e) {
            logger.warn("还款计划获取失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }

        Date currentDate = new Date();
        List<OrderPlanResp> orderPlanRespList = orderInfoResp.getPlans().stream()
                .filter(e -> currentDate.after(e.getRepaymentDate()))
                .sorted(Comparator.comparing(OrderPlanResp::getStageNo))
                .collect(Collectors.toList());

        int totalLeftAmount = orderPlanRespList.stream()
                .filter(e -> !StagePlanStatus.PAY_OFF.name().equals(e.getLendStatus()))
                .mapToInt(OrderPlanResp::getLeftAmount).sum();

        OrderPlanResp currentPlanResp = CollectionUtils.isNotEmpty(orderPlanRespList) ?
                orderPlanRespList.get(orderPlanRespList.size() - 1) : orderInfoResp.getPlans().get(0);

        CurrentBillResponse currentBillResponse = new CurrentBillResponse();
        currentBillResponse.setUserId(lendOrder.getCuid());
        currentBillResponse.setThirdOrderNo(lendOrder.getSerial());
        currentBillResponse.setTotalStage(lendOrder.getStage());
        currentBillResponse.setTotalPrincipal(lendOrder.getAmount().intValue());
        currentBillResponse.setCurrentPeriod(currentPlanResp.getStageNo());
        currentBillResponse.setStagePlanStatus(currentPlanResp.getLendStatus());
        currentBillResponse.setExceedStatus(currentPlanResp.getExceedStatus());
        currentBillResponse.setLeftAmount(currentPlanResp.getLeftAmount());
        currentBillResponse.setRepaymentDate(currentPlanResp.getRepaymentDate().getTime());
        currentBillResponse.setTotalLeftAmount(totalLeftAmount);
        currentBillResponse.setIsCanRepay(canRepay(currentDate,currentPlanResp,channel));
        currentBillResponse.setHasOverdue(totalLeftAmount>currentPlanResp.getLeftAmount()?1:0);

        return currentBillResponse;
    }

    public Integer canRepay(Date currentDate,OrderPlanResp currentPlanResp,String channel){
        RepayConfig repayConfig = configsUtil.fetchChannelConfigGray(channel).getRepayConfig();
        int isCanRepay = 0;
        if ("PAY_OFF".equals(currentPlanResp.getLendStatus())) {
            isCanRepay = 0;
        } else {
            // 未到期
            if (currentDate.before(currentPlanResp.getRepaymentDate())) {
                isCanRepay = BooleanUtils.isTrue(repayConfig.getEarlyRepay()) ? 1 : 0;
            }
            // 逾期
            if (currentDate.after(DateUtil.getDateAddN(currentPlanResp.getRepaymentDate(), 1))) {
                isCanRepay = BooleanUtils.isTrue(repayConfig.getExceedRepay()) ? 1 : 0;
            }
            // 到期
            if (currentDate.after(currentPlanResp.getRepaymentDate()) &&
                    currentDate.before(DateUtil.getDateAddN(currentPlanResp.getRepaymentDate(), 1))) {
                isCanRepay = BooleanUtils.isTrue(repayConfig.getExpireRepay()) ? 1 : 0;

            }
        }
        return isCanRepay;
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
