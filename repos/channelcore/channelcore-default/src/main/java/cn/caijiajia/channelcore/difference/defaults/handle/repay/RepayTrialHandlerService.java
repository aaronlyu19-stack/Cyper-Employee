package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.RepayTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.repay.*;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.dict.DictPoxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayTrialService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.OrderStatusUtils;
import cn.caijiajia.channelcore.utils.PriceFormatUtils;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author by LZB
 * @Classname RepayTrialHandlerService
 * @Description 还款试算处理类
 * @Date 2020/7/20 14:37
 */
@RestFulHandler(name = "repayTrial", describe = "【接口】还款试算服务")
public class RepayTrialHandlerService extends AbsRestFulHandlerService<RepayTrialRequest, RepayTrialResponse> implements InitializingBean {
    private static final Map<String, IRepayTrialService> repayTrialServiceMap = new HashMap<String, IRepayTrialService>();
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private IUserService userService;

    @Autowired
    private ApplicationContext applicationContext;
    @Resource
    RepayTrailLogMapper repayTrailLogMapper;
    @Autowired
    private DictPoxy dictPoxy;
    @Autowired
    private OrderStatusUtils orderStatusUtils;
    @Autowired
    private IRepayCheckService repayCheckService;

    @Autowired
    protected ChannelConfigService channelConfigService;

    public static final String TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE = "含本金%s元，手续费%s元，罚息&滞纳金%s元";

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, IRepayTrialService> repayTrialServices = applicationContext.getBeansOfType(IRepayTrialService.class);
        repayTrialServices.forEach((k, v) -> repayTrialServiceMap.put(v.repayMode().name(), v));
    }

    @Override
    public void verifyParameter(RepayTrialRequest request) throws BizException {
    }

    @Override
    public RepayTrialResponse handle(RepayTrialRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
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
        LendOrderExt lendOrderExt = lendBasicService
                .queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder", lendOrder);
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }

        //获取还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build());
        // 订单是否已出让
        boolean isSold = orderStatusUtils.isOrderStatusSold(channel, SwitchEnum.ORDER_SOLD_SWITCH, orderInfoResp.getLendStatus());
        if(isSold){
            // 从字典获取订单出让话术
            logger.info("订单 = {}, lendStatus ={}， 已出让", orderInfoResp.getOrderNo(), orderInfoResp.getLendStatus());
            String itemCode = String.format("%s_%s", channel, orderInfoResp.getLendStatus());
            dictPoxy.getDictErrorMsgThrow(CommonConsts.API_ORDER_SOLD_REPAY_CODE, itemCode,
                    ChannelBusinessErrorEnum.REPAY_ORDER_SOLD_ERROR, orderInfoResp.getSoldTo());
        }

        HttpReqContextLocal.get().getArguments().put("serviceDataOrderPlan",orderInfoResp);
        List<Integer> stages = Lists.newArrayList();
        RepayModeEnum repayMode = null;
        if ("all".equals(request.getPeriodNos())) {
            //提前结清走还款试算获取具体金额
            repayMode = RepayModeEnum.PAYOFF;
            List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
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

        } else if(request.getPeriodNos().split(",").length>1) {
        	////多期逾期打包还款
            repayMode = RepayModeEnum.MULTI;
            //过滤 PAY_OFF状态 ，排序
            List<OrderPlanResp> notPayoffPlans = orderInfoResp.getPlans()
                    .stream()
                    .filter(planBean -> ObjectUtils.notEqual("PAY_OFF", planBean.getLendStatus()))
                    .sorted((o1, o2) -> o1.getStageNo().compareTo(o2.getStageNo()))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(notPayoffPlans)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }
            List<String> notPayoffPlansNos = notPayoffPlans
                    .stream()
                    .map(plan -> plan.getStageNo() + "")
                    .collect(Collectors.toList());
            //提交的还款计划分割排序
            List<String> repayListRequest = Arrays.asList(request.getPeriodNos().split(","));
            List<String> repayStageNos = repayListRequest.stream()
                    .sorted(Comparator.comparing(Integer::valueOf))
                    .collect(Collectors.toList());
            //多期连续期数对比
            if(!repayStageNos.get(0).equals(notPayoffPlansNos.get(0))){
                throw new ServiceException(ChannelBusinessErrorEnum.SINGLE_REPAY_ORDER_ERROR.getCode(), ChannelBusinessErrorEnum.SINGLE_REPAY_ORDER_ERROR.getMsg());
            }
            if (!String.join(",", notPayoffPlansNos).contains(String.join(",", repayStageNos))) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getMsg());
            }
            stages = repayStageNos.stream().map(Integer::parseInt).collect(Collectors.toList());
        }else {

            repayMode = RepayModeEnum.SINGLE;
            Integer repayTerm = Integer.parseInt(request.getPeriodNos());
            Optional<OrderPlanResp> optional = orderInfoResp.getPlans()
                    .stream()
                    .filter(planBean -> ObjectUtils.equals(repayTerm, planBean.getStageNo()) && ObjectUtils.notEqual("PAY_OFF", planBean.getLendStatus()))
                    .findAny();

            if (!optional.isPresent()) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }
            stages.add(repayTerm);
        }

        String status = RepayTrialStatusEnum.SUCCESS.name();
        String message = RepayTrialStatusEnum.SUCCESS.getDescribe();
        //调用公共还款试算逻辑
        RepayTrialTotalResp repayTrialTotalResp = null;
        String serial = UUID.randomUUID().toString();
        try {
            // 还款校验
            repayCheck(channel, lendOrder, stages, orderInfoResp);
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
            status = RepayTrialStatusEnum.FAIL.name();
            message = e.getMessage();
            throw e;
        } catch (Exception e) {
            logger.warn("还款试算结果获取失败", e);
            status = RepayTrialStatusEnum.FAIL.name();
            message = e.getMessage();
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getMsg());
        } finally {
            // 记录还款试算日志
            RepayTrailLog repayTrailLog = new RepayTrailLog();
            repayTrailLog.setSerial(serial);
            repayTrailLog.setChannel(channel);
            repayTrailLog.setUid(userInfo.getUid());
            repayTrailLog.setCuid(userInfo.getCuid());
            repayTrailLog.setOrderNo(lendOrder.getOrderNo());
            repayTrailLog.setStages(JSON.toJSONString(stages));
            repayTrailLog.setRepayType(repayMode.name());
            repayTrailLog.setBankCardNo(request.getBankCardNo());
            repayTrailLog.setBank(lendOrderExt.getBank());
            repayTrailLog.setAssetId(lendOrderExt.getAssetId());
            repayTrailLog.setStatus(status);
            message= message.length()>500?message.substring(0,500):message;
            repayTrailLog.setMessage(message);
            repayTrailLogMapper.insertSelective(repayTrailLog);

        }


        RepayTrialResponse response = new RepayTrialResponse();
        response.setUserId(request.getUserId());
        response.setThirdOrderNo(request.getThirdOrderNo());
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setAmount(repayTrialTotalResp.getRepayAmount());
        response.setPrincipal(repayTrialTotalResp.getTotalPrincipal());
        response.setFee(repayTrialTotalResp.getTotalFee());
        response.setWarrantyFee(repayTrialTotalResp.getTotalWarrantyFee());
        response.setInterest(repayTrialTotalResp.getTotalInterest());
        response.setLateFee(repayTrialTotalResp.getTotalLateFee());
        response.setPrepaymentFee(repayTrialTotalResp.getTotalEarlySettleFee());
        response.setAmcFee(repayTrialTotalResp.getTotalAmcFee());
        response.setRemark(String.format(TEMPLATE_REPAY_DETAIL_REMARK_FULL_OVERDUE,
                PriceFormatUtils.getStringFormatValue(response.getPrincipal(), true),
                PriceFormatUtils.getStringFormatValue(response.getFee() + response.getPrepaymentFee() + response.getWarrantyFee(), true),
                PriceFormatUtils.getStringFormatValue(response.getInterest() + response.getLateFee(), true)));
        response.setPlanRepayTrialList(repayTrialTotalResp.getPlanRepayTrialList());
        response.setSerial(serial);
        return response;

    }

    /**
     * 渠道还款试算
     * @param channel 渠道名
     * @param lendOrder 订单
     * @param stages 分期
     * @param orderInfoResp 订单信息
     */
    public void repayCheck(String channel, LendOrder lendOrder, List<Integer> stages, OrderInfoResp orderInfoResp) {
        RepayConfig repayConfig = channelConfigService.getRepayConfigNotThrowException(channel);
        Indicator loanCheckTrialSwitch = Optional.ofNullable(repayConfig).map(RepayConfig::getLoanCheckTrialSwitch).orElse(Indicator.Y);
        if (Indicator.isTrue(loanCheckTrialSwitch)) {
            logger.info("开始做渠道={}的订单={}的还款试算校验", channel, lendOrder.getOrderNo());
            repayCheckService.repayCheck(channel, lendOrder.getOrderNo(), stages, orderInfoResp);
        } else {
            logger.info("渠道={}的订单={}的还款试算校验", channel, lendOrder.getOrderNo());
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
