package cn.caijiajia.channelcore.difference.tckj.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanDetailRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanDetailResponse;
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
import cn.caijiajia.channelcore.service.common.user.IUserService;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 14:03
 */
@RestFulHandler(name = "repayPlanDetail", describe = "【接口】还款详情服务")
public class TckjRepayPlanDetailHandler extends AbsRestFulHandlerService<TckjRepayPlanDetailRequest, TckjRepayPlanDetailResponse> {

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public void verifyParameter(TckjRepayPlanDetailRequest request) throws BizException {

    }

    @Override
    public TckjRepayPlanDetailResponse handle(TckjRepayPlanDetailRequest request) throws ServiceException {
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getOpenId(), HttpReqContextLocal.getChannel());
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }

        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getOrderId().toString(),
                HttpReqContextLocal.getChannel());
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }
        //调用公共还款计划逻辑
        OrderInfoResp orderInfoResp = null;
        try {
            RepayPlanReq req = RepayPlanReq.builder().serial(request.getOrderId().toString())
                    .channel(HttpReqContextLocal.getChannel()).build();
            orderInfoResp = repayPlanService.getRepayPlan(req);
            //将公共service响应放入threadLocal方便convert层取值
            HttpReqContextLocal.get().getArguments().put("serviceData", orderInfoResp);
        } catch (ServiceException e) {
            logger.warn("还款计划获取失败", e);
            throw e;
        } catch (Exception e) {
            logger.warn("还款计划获取失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(),
                    ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }

        TckjRepayPlanDetailResponse response = new TckjRepayPlanDetailResponse();

        Integer term = Integer.valueOf(request.getTerm());

        if (-1 == term) {
            orderInfoResp.getPlans()
                    .forEach(planResp -> convertResponse(response,planResp));
        } else {
            orderInfoResp.getPlans().stream()
                    .filter(e -> term.equals(e.getStageNo()))
                    .forEach(planResp -> convertResponse(response,planResp));
        }
        return response;
    }

    private void convertResponse(TckjRepayPlanDetailResponse response, OrderPlanResp planResp) {
        response.setAmount(response.getAmount() + planResp.getLeftAmount());
        response.setPrincipal(response.getPrincipal() + planResp.getLeftPrincipal());
        response.setInterest(response.getInterest() + planResp.getLeftFee());

        Integer overdue = response.getOverdueFee() + planResp.getLeftInterest();
        response.setOverdueFee(overdue);
        JSONObject overdueFeeDetail = new JSONObject();
        overdueFeeDetail.put("罚息", overdue);
        response.setOverdueFeeName("罚息");
        response.setOverdueFeeDetail(overdueFeeDetail);

        Integer serviceFee = response.getServiceFee() + planResp.getLeftWarrantyFee();
        response.setServiceFee(serviceFee);
        JSONObject serviceFeeDetail = new JSONObject();
        serviceFeeDetail.put("担保费", serviceFee);
        response.setServiceFeeName("担保费");
        response.setServiceFeeDetail(serviceFeeDetail);

        if (planResp.getRepaymentDate().after(new Date())) {
            response.setAdvancePrincipal(response.getAdvancePrincipal() + planResp.getLeftPrincipal());
            response.setPenalty(response.getPenalty() + planResp.getLeftPrepaymentFee());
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
