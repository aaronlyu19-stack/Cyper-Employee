package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.dict.DictPoxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.OrderStatusUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 15:16
 */
@Slf4j
@Component("repaySubmitCheckProcess001")
public class RepaySubmitCheckProcess001 extends BaseChannelProcess {

    @Resource
    private IUserService userService;

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private DictPoxy dictPoxy;
    @Autowired
    private OrderStatusUtils orderStatusUtils;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        // todo-gzz: error check api用户信息
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        // todo-gzz: error 根据渠道交易号和channel查询借款订单
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
        // todo-gzz: error 根据渠道交易号和channel查询借款订单日志信息
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (Objects.isNull(lendOrder)) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            log.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        // todo-gzz:error 幂等
        RepayOrder repayOrderOld = repayBasicService.queryBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel, lendOrder.getOrderNo());
        if (Objects.nonNull(repayOrderOld) && !RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrderOld.getStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY.getCode(),
                    ChannelBusinessErrorEnum.REPEAT_REPAY.getMsg());
        }

        //获取还款计划
        // todo-gzz:error loancore 取还呗体系订单信息，小贷侧是否需要？？
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build());
        // 订单是否已出让
        boolean isSold = orderStatusUtils.isOrderStatusSold(channel, SwitchEnum.ORDER_SOLD_SWITCH, orderInfoResp.getLendStatus());
        if (isSold) {
            // 从字典获取订单出让话术
            log.info("订单 = {}, lendStatus ={}， 已出让", orderInfoResp.getOrderNo(), orderInfoResp.getLendStatus());
            String itemCode = String.format("%s_%s", channel, orderInfoResp.getLendStatus());
            dictPoxy.getDictErrorMsgThrow(CommonConsts.API_ORDER_SOLD_REPAY_CODE, itemCode,
                    ChannelBusinessErrorEnum.REPAY_ORDER_SOLD_ERROR, orderInfoResp.getSoldTo());
        }

        processContext.getRequestParam().setLendOrder(lendOrder);
        processContext.getRequestParam().setLendOrderExt(lendOrderExt);
        processContext.getFacts().put(BizFact.PROCESS_HANDLE_SOURCE.getCode(), "BIZFLOW");
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款校验";
    }
}
