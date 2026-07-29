package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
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
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author by LZB
 * @Classname RepayQueryHandlerService
 * @Description 还款查询处理类
 * @Date 2020/7/20 14:37
 */
@RestFulHandler(name = "repayQuery", describe = "【接口】还款查询服务")
public class RepayQueryHandlerService extends AbsRestFulHandlerService<RepayQueryRequest, RepayQueryResponse> {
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
        // 检查并获取用户信息
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        HttpReqContextLocal.get().getArguments().put("serviceDataUserInfo", userInfo);
        // 检查并获取还款订单信息
        RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), channel);
        if (repayOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("serviceDataUserInfo", userInfo);
        HttpReqContextLocal.get().getArguments().put("serviceDataRepayOrder", repayOrder);
        // 检查并获取借款订单
        LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("serviceDataLendOrder", lendOrder);
        // 构建还款结果
        RepayQueryResponse response = new RepayQueryResponse();
        response.setUserId(request.getUserId());
        response.setThirdOrderNo(lendOrder.getSerial());
        response.setOrderNo(lendOrder.getOrderNo());
        response.setRepaymentId(request.getRepaymentId());
        response.setPeriodNos(repayOrder.getStages());
        response.setInnerSerial(repayOrder.getInnerSerial());
        response.setCreateTime(repayOrder.getCreatedAt().getTime());
        response.setRemark(repayOrder.getMessage());
        response.setStatus(repayOrder.getStatus());
        response.setRepayWay(RepayWay.MANUAL_REPAY);
        // 查询客户账还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
        HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan", orderInfoResp);
        response.setOrderInfoResp(orderInfoResp);
        Map<String, Integer> stageNoMap = Maps.newHashMap();
        for (OrderPlanResp plan : orderInfoResp.getPlans()) {
            stageNoMap.put(plan.getStagePlanNo(), plan.getStageNo());
        }
        // 转换还款结果
        if (StringUtils.isNotBlank(repayOrder.getResultInfo())) {
            RepayApplyResultResp repayApplyResultResp = JSONObject.parseObject(repayOrder.getResultInfo(), RepayApplyResultResp.class);
            response.setRepayApplyResultResp(repayApplyResultResp);
            response.setSuccessAmount(repayApplyResultResp.getSuccessAmount());
            response.setFailAmount(response.getFailAmount());
            Integer successPrincipal = 0;
            Integer successFee = 0;
            Integer successWarrantyFee = 0;
            Integer successInterest = 0;
            Integer successLateFee = 0;
            Integer successPrepaymentFee = 0;

            List<RepayQueryResponse.RepayDetail> repayDetailList = Lists.newArrayList();
            if(CollectionUtils.isNotEmpty(repayApplyResultResp.getRepayDetailList())){
                for (StagePlanVo stagePlanVo : repayApplyResultResp.getRepayDetailList()) {
                    if(DeductStatus.DEDUCT_SUCCESS.equals(stagePlanVo.getDeductStatus()) || DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus())){
                        successPrincipal += stagePlanVo.getPrinciple();
                        successFee += stagePlanVo.getFee();
                        successWarrantyFee += stagePlanVo.getWarrantyFee();
                        successInterest += stagePlanVo.getInterest();
                        successLateFee += stagePlanVo.getLateFee();
                        successPrepaymentFee += stagePlanVo.getEarlySettleFee();

                        repayDetailList.add(RepayQueryResponse.RepayDetail.builder()
                                .stage(stageNoMap.get(stagePlanVo.getStagePlanNo()))
                                .repayAmount(stagePlanVo.getRepayAmount())
                                .principle(stagePlanVo.getPrinciple())
                                .fee(stagePlanVo.getFee())
                                .lateFee(stagePlanVo.getLateFee())
                                .interest(stagePlanVo.getInterest())
                                .warrantyFee(stagePlanVo.getWarrantyFee())
                                .earlySettleFee(stagePlanVo.getEarlySettleFee())
                                .resultTime(repayOrder.getUpdatedAt().getTime())
                                .build());
                    }
                }
            }
            response.setRepayDetailList(repayDetailList);
            response.setSuccessPrincipal(successPrincipal);
            response.setSuccessFee(successFee);
            response.setSuccessWarrantyFee(successWarrantyFee);
            response.setSuccessInterest(successInterest);
            response.setSuccessLateFee(successLateFee);
            response.setSuccessPrepaymentFee(successPrepaymentFee);
        }
        // 按还款状态赋值响应结果
        if (RepayOrderStatusEnum.PROCESSING.name().equals(repayOrder.getStatus()) || RepayOrderStatusEnum.CREATED.name().equals(repayOrder.getStatus())) {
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
                HttpReqContextLocal.get().getArguments().put("serviceDataPlan", planRespList);
            }
        }
        //将公共service响应放入threadLocal方便convert层取值
        HttpReqContextLocal.get().getArguments().put("serviceData", repayOrder.getInnerSerial());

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
