package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author by XYQ
 * @Classname RepayQueryResultHandlerService
 * @Description 支付结果查询服务
 * @Date 2022/7/07
 */
@RestFulHandler(name = "jingdongRepayResultQuery", describe = "【接口】支付结果查询服务")
public class JingdongRepayQueryResultHandlerService extends AbsRestFulHandlerService<RepayQueryRequest, RepayQueryResponse> {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private IUserService userService;

    @Override
    public void verifyParameter(RepayQueryRequest request) throws BizException {

    }

    @Override
    public RepayQueryResponse handle(RepayQueryRequest request) throws ServiceException {

        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
        HttpReqContextLocal.get().getArguments().put("serviceDataUserInfo",userInfo);
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }

        HttpReqContextLocal.get().getArguments().put("serviceDataUserInfo",userInfo);
        HttpReqContextLocal.get().getArguments().put("serviceDataRepayOrder",repayOrder);

        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        RepayQueryResponse response = new RepayQueryResponse();
        response.setUserId(request.getUserId());
        response.setThirdOrderNo(lendOrder.getSerial());
        response.setRepaymentId(request.getRepaymentId());
        response.setPeriodNos(repayOrder.getStages());
        response.setInnerSerial(repayOrder.getInnerSerial());
        response.setCreateTime(repayOrder.getCreatedAt().getTime());
        response.setRemark(repayOrder.getMessage());
        response.setRepayApplyResultResp(JSONObject.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class));
        if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus())||RepayOrderStatusEnum.CREATED.name().equals(repayOrder.getStatus())) {
            response.setResult(RespChannelCoreCode.STATUS_P.getCode());
        } else if (RepayOrderStatusEnum.SUBMIT_FAIL.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.REPAY_FAIL.name().equals(repayOrder.getStatus())) {
            response.setResult(RespChannelCoreCode.STATUS_F.getCode());
            response.setResultTime(repayOrder.getUpdatedAt().getTime());
            response.setReasonCode(ChannelBusinessErrorEnum.REPAY_FAIL.getCode());
            response.setReasonMsg(repayOrder.getMessage());
        } else {
            response.setResult(RespChannelCoreCode.STATUS_S.getCode());
            response.setResultTime(repayOrder.getUpdatedAt().getTime());
            //获取还款计划
            JSONArray stages = JSONArray.parseArray(repayOrder.getStages());
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
            HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan",orderInfoResp);
            List<OrderPlanResp> planRespList = orderInfoResp.getPlans()
                    .stream()
                    .filter(plan -> stages.contains(plan.getStageNo())).collect(Collectors.toList());
            String logJsonStr = JSON.toJSONString(planRespList);
            logger.info("本次还款包含的分期为：{}", logJsonStr);

            //遍历还款的具体期数，累加计算本次还款的金额数据
            if (CollectionUtils.isNotEmpty(planRespList)) {
                int amount = 0;
                int principal = 0;
                int fee = 0;
                int warrantyFee = 0;
                int interest = 0;
                int lateFee = 0;
                int prepaymentFee = 0;
                for (OrderPlanResp plan : planRespList) {
                    amount += plan.getAmount();
                    principal += plan.getPrincipal();
                    fee += plan.getFee();
                    warrantyFee += plan.getWarrantyFee();
                    interest += plan.getInterest();
                    lateFee += plan.getLateFee();
                    prepaymentFee += plan.getPrepaymentFee();
                }
                response.setAmount(amount);
                response.setPrincipal(principal);
                response.setFee(fee);
                response.setWarrantyFee(warrantyFee);
                response.setInterest(interest);
                response.setLateFee(lateFee);
                response.setPrepaymentFee(prepaymentFee);
                HttpReqContextLocal.get().getArguments().put("serviceDataPlan",planRespList);
            }
        }
        //将公共service响应放入threadLocal方便convert层取值
        HttpReqContextLocal.get().getArguments().put("serviceData",repayOrder.getInnerSerial());

        return response;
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
