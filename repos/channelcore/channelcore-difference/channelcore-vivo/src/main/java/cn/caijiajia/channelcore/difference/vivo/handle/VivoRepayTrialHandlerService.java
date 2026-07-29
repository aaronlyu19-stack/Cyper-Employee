package cn.caijiajia.channelcore.difference.vivo.handle;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialReq;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.repay.*;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayTrialService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestFulHandler(name = "repayTrialOrderInfo", describe = "【接口】还款试算借据信息服务")
public class VivoRepayTrialHandlerService extends AbsRestFulHandlerService<VivoRepayTrialReq, VivoRepayTrialResp> implements InitializingBean {
    private static final Map<String, IRepayTrialService> repayTrialServiceMap = new HashMap<String, IRepayTrialService>();
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private IUserService userService;

    @Autowired
    private ApplicationContext applicationContext;

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE = "含本金%s元，手续费%s元，罚息&滞纳金%s元";

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, IRepayTrialService> repayTrialServices = applicationContext.getBeansOfType(IRepayTrialService.class);
        repayTrialServices.forEach((k, v) -> repayTrialServiceMap.put(v.repayMode().name(), v));
    }

    @Override
    public void verifyParameter(VivoRepayTrialReq request) throws BizException {

    }

    @Override
    public VivoRepayTrialResp handle(VivoRepayTrialReq request) throws ServiceException {
        List<VivoRepayTrialResp.RepayTrialResponseInfo> repayTrialResponseInfoList=new ArrayList<>();
        String channel = HttpReqContextLocal.getChannel();
        List<VivoRepayTrialReq.RepayTrialRequestInfo> repayTrialRequestInfos=request.getRepayTrialRequestInfos();
        for(VivoRepayTrialReq.RepayTrialRequestInfo repayTrialRequestInfo:repayTrialRequestInfos){
            repayTrialResponseInfoList.add(this.handleRepayTrial(repayTrialRequestInfo,channel));
        }
        //
        logger.info("vivo handle repayTrialResponseInfoList={}", JSONObject.toJSONString(repayTrialResponseInfoList));
        VivoRepayTrialResp repayTrialResponse=new VivoRepayTrialResp();
        repayTrialResponse.setRepayTrialResponseInfoList(repayTrialResponseInfoList);
        return repayTrialResponse;
    }

    private VivoRepayTrialResp.RepayTrialResponseInfo  handleRepayTrial(VivoRepayTrialReq.RepayTrialRequestInfo request, String channel){
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(userInfo).map(UserInfo::getUid).orElse(""));
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder"+request.getThirdOrderNo(), lendOrder);
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }

        //获取还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build());
        HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan"+request.getThirdOrderNo(), orderInfoResp);
        List<Integer> stages = Lists.newArrayList();
        RepayModeEnum repayMode = null;
        RepayTrialTotalResp repayTrialTotalResp = new RepayTrialTotalResp();
        VivoRepayTrialResp.RepayTrialResponseInfo response = new VivoRepayTrialResp.RepayTrialResponseInfo();

        response.setUserId(request.getUserId());
        response.setThirdOrderNo(request.getThirdOrderNo());
//        response.setResult(RespChannelCoreCode.STATUS_S.getCode());

        List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
        if ("all".equals(request.getPeriodNos())) {
            //提前结清走还款试算获取具体金额
            repayMode = RepayModeEnum.PAYOFF;
            Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                    .stream()
                    .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                            && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                    .findFirst();
            if (exceedPlanOption.isPresent()) {
                throw new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(),
                        ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getMsg());
            }
            stages = orderPlanList.stream()
                    .filter(plan -> "LENDING".equalsIgnoreCase(plan.getLendStatus()))
                    .map(OrderPlanResp::getStageNo)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(stages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }

            //调用公共还款试算逻辑
            try {
                RepayTrialReq repayTrialReq = new RepayTrialReq();
                repayTrialReq.setRepayMode(repayMode);
                repayTrialReq.setStages(stages);
                repayTrialReq.setThirdOrderNo(request.getThirdOrderNo());
                repayTrialReq.setChannel(channel);
                IRepayTrialService repayTrialService = repayTrialServiceMap.get(repayMode.name());
                if (null != repayTrialService) {
                    repayTrialTotalResp = repayTrialService.repayTrial(repayTrialReq);
                    //将公共service响应放入threadLocal方便convert层取值
                    HttpReqContextLocal.get().getArguments().put("serviceData", repayTrialTotalResp);
                } else {
                    throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
                }
            } catch (ServiceException e) {
                logger.warn("还款试算结果获取失败", e);
                throw e;
            } catch (Exception e) {
                logger.warn("还款试算结果获取失败", e);
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getMsg());
            }

            response.setAmount(repayTrialTotalResp.getRepayAmount());
            response.setPrincipal(repayTrialTotalResp.getTotalPrincipal());
            response.setFee(repayTrialTotalResp.getTotalFee());
            response.setWarrantyFee(repayTrialTotalResp.getTotalWarrantyFee());
            response.setInterest(repayTrialTotalResp.getTotalInterest());
            response.setLateFee(repayTrialTotalResp.getTotalLateFee());
            response.setPrepaymentFee(repayTrialTotalResp.getTotalEarlySettleFee());
            response.setRemark(String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
                    PriceFormatUtils.getStringFormatValue(response.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(response.getFee() + response.getPrepaymentFee() + response.getWarrantyFee(), true),
                    PriceFormatUtils.getStringFormatValue(response.getInterest() + response.getLateFee(), true)));

        } else if (request.getPeriodNos().split(",").length >= 1) {
            //所有未还金额累加
            List<OrderPlanResp> notPayOffPlans = orderPlanList
                    .stream()
                    .filter(plan -> Arrays.asList(request.getPeriodNos().split(",")).contains(plan.getStageNo()+""))
                    .collect(Collectors.toList());

            for (OrderPlanResp notPayOffPlan : notPayOffPlans) {
                repayTrialTotalResp.setTotalAmount(formatMoney(repayTrialTotalResp.getTotalAmount()) + formatMoney(notPayOffPlan.getAmount()));
                repayTrialTotalResp.setTotalPrincipal(formatMoney(repayTrialTotalResp.getTotalPrincipal()) + formatMoney(notPayOffPlan.getPrincipal()));
                repayTrialTotalResp.setTotalFee(formatMoney(repayTrialTotalResp.getTotalFee()) + formatMoney(notPayOffPlan.getFee()));
                repayTrialTotalResp.setTotalWarrantyFee(formatMoney(repayTrialTotalResp.getTotalWarrantyFee()) + formatMoney(notPayOffPlan.getWarrantyFee()));
                repayTrialTotalResp.setTotalLateFee(formatMoney(repayTrialTotalResp.getTotalLateFee()) + formatMoney(notPayOffPlan.getLateFee()));
                repayTrialTotalResp.setTotalInterest(formatMoney(repayTrialTotalResp.getTotalInterest()) + formatMoney(notPayOffPlan.getInterest()));
                repayTrialTotalResp.setTotalEarlySettleFee(formatMoney(repayTrialTotalResp.getTotalEarlySettleFee()) + formatMoney(notPayOffPlan.getPrepaymentFee()));
            }
            response.setAmount(formatMoney(repayTrialTotalResp.getTotalAmount()));
            response.setPrincipal(formatMoney(repayTrialTotalResp.getTotalPrincipal()));
            response.setFee(formatMoney(repayTrialTotalResp.getTotalFee()));
            response.setWarrantyFee(formatMoney(repayTrialTotalResp.getTotalWarrantyFee()));
            response.setInterest(formatMoney(repayTrialTotalResp.getTotalInterest()));
            response.setLateFee(formatMoney(repayTrialTotalResp.getTotalLateFee()));
            response.setPrepaymentFee(formatMoney(repayTrialTotalResp.getTotalEarlySettleFee()));
            response.setRemark(String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
                    PriceFormatUtils.getStringFormatValue(response.getPrincipal(), true),
                    PriceFormatUtils.getStringFormatValue(response.getFee() + response.getPrepaymentFee() + response.getWarrantyFee(), true),
                    PriceFormatUtils.getStringFormatValue(response.getInterest() + response.getLateFee(), true)));
        }
        return response;
    }

    private Integer formatMoney(Integer amount) {
        if (amount == null) {
            return 0;
        } else {
            return amount;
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
