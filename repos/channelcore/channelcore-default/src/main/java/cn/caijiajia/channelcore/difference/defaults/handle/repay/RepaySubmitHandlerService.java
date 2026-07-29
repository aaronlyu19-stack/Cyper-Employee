package cn.caijiajia.channelcore.difference.defaults.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.dict.DictPoxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepaySubmitService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.IRepayHandlerService;
import cn.caijiajia.channelcore.service.util.OrderStatusUtils;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author by LZB
 * @Classname RepaySubmitHandlerService
 * @Description 还款查询处理类
 * @Date 2020/7/9 14:01
 */
@RestFulHandler(name = "repaySubmit", describe = "【接口】还款提交服务")
public class RepaySubmitHandlerService extends AbsRestFulHandlerService<RepaySubmitRequest, DefaultResponseBody> implements InitializingBean {

    private static final Map<String, IRepaySubmitService> repaySubmitServiceMap = new HashMap<String, IRepaySubmitService>();

    @Resource
    private IRepayBasicService repayBasicService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;
    @Resource
    private IUserService userService;
    @Resource
    private ICardBasicService cardBasicService;
    @Autowired
    private ApplicationContext applicationContext;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Autowired
    private IRepayHandlerService repayHandlerService;
    @Autowired
    private DictPoxy dictPoxy;
    @Autowired
    private OrderStatusUtils orderStatusUtils;
    @Autowired
    private IRepayCheckService repayCheckService;

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, IRepaySubmitService> repaySubmitServices = applicationContext.getBeansOfType(IRepaySubmitService.class);
        repaySubmitServices.forEach((k, v) -> repaySubmitServiceMap.put(v.repayMode().name(), v));
    }


    @Override
    public void verifyParameter(RepaySubmitRequest request) throws BizException {

    }

    @Override
    public DefaultResponseBody handle(RepaySubmitRequest request) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        if (SystemChannel.contain(channel)) {
            return repayHandlerService.repaySubmit(request);
        }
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
        LendOrderExt lendOrderExt= lendBasicService.queryExtBySerialAndChannel(request.getThirdOrderNo(), channel);
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder",lendOrder);
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()) || LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
            logger.info("订单状态正确，继续查询还款计划，订单号：{}", lendOrder.getOrderNo());
        } else {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NO_PLAN.getMsg());
        }

        RepayOrder repayOrderOld = repayBasicService.queryBySerialAndChannel(request.getRepaymentId(), channel);
        if (repayOrderOld != null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY.getCode(),
                    ChannelBusinessErrorEnum.REPEAT_REPAY.getMsg());
        }

        //如果没有传递还款卡，那么取用户的默认还款卡，针对类似翼支付这样还款不提供还款卡的渠道
        if(StringUtils.isBlank(request.getCardNo())){
            request.setCardNo(userInfo.getDefaultRepayCard());
        }
        //根据传递过来的还款卡号获取绑卡信息，如果没有绑卡择抛出卡片未绑定异常，如果绑定则选择为还款卡且重新设置为默认卡
        //最终确认还款卡先根据资方获取，如果资方没有获取，根据最新的获取，兼容最新的一张卡片未和其他资方绑定且未签约状态，此流程走不下去
        BindCard bindCard = cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(request.getUserId(), channel,
                request.getCardNo(), lendOrderExt.getBank());
        if (bindCard == null) {
            bindCard = cardBasicService.queryByCuidAndChannelAndCardNo(request.getUserId(), channel, request.getCardNo());
        }
        if (bindCard == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        if (!CardSignStatusEnum.Y.name().equals(bindCard.getSignStatus())) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode(), ChannelBusinessErrorEnum.CARD_NOT_SIGN.getMsg());
        }

        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(userInfo.getUid()).channel(channel).build());
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            logger.info("轻资产无需重新设置默认卡");
        } else {
            //重资产重新设置默认还款卡片
            userService.repayUpdateDefaultCard(lendOrder, bindCard);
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
            repayMode = RepayModeEnum.PAYOFF;
            List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
            Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                    .stream()
                    .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                            && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                    .findAny();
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

        }  else if(request.getPeriodNos().split(",").length>1) {
            repayMode = RepayModeEnum.MULTI;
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
                    .sorted((o1, o2) -> o1.compareTo(o2))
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

        //保存还款请求记录
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setSerial(request.getRepaymentId());
        repayOrder.setChannel(channel);
        repayOrder.setCuid(request.getUserId());
        repayOrder.setUid(lendOrder.getUid());
        repayOrder.setOrderNo(lendOrder.getOrderNo());
        repayOrder.setStages(JSON.toJSONString(stages));
        repayOrder.setRepayType(repayMode.name());
        repayOrder.setStatus(RepayOrderStatusEnum.CREATED.name());
        //还款来源如果不传递默认主动还款
        repayOrder.setRepayFrom(request.getRepayFrom()!=null?request.getRepayFrom().name(): RepayWay.MANUAL_REPAY.name());
        repayOrder.setExtInfo(request.getExtInfo());
        repayBasicService.saveRepayOrder(repayOrder);

        //调用公共还款逻辑
        try {
            // 还款校验
            repayCheckService.repayCheck(channel, lendOrder.getOrderNo(), stages, orderInfoResp);
            RepaySubmitReq repaySubmitReq = RepaySubmitReq.builder()
                    .channel(channel)
                    .stages(stages)
                    .thirdOrderNo(request.getThirdOrderNo())
                    .repayMode(repayMode)
                    .repaymentId(request.getRepaymentId())
                    .cardNo(request.getCardNo())
                    .authCode(request.getAuthCode())
                    .repayFrom(request.getRepayFrom()!=null?request.getRepayFrom(): RepayWay.MANUAL_REPAY)
                    .build();
            IRepaySubmitService repaySubmitService = repaySubmitServiceMap.get(repayMode.name());
            if (null != repaySubmitService) {
                String innerSerial=repaySubmitService.repaySubmit(repaySubmitReq);
                //将公共service响应放入threadLocal方便convert层取值
                HttpReqContextLocal.get().getArguments().put("serviceData",innerSerial);
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getCode(), ChannelBusinessErrorEnum.REPAY_TYPE_NOT_SUPPORT.getMsg());
            }
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(repaySubmitReq.getRepaymentId(), repaySubmitReq.getChannel(),lendOrder.getOrderNo(), RepayOrderStatusEnum.PROCESSING.name(), null);
            return DefaultResponseBody.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        } catch (ServiceException e) {
            logger.warn("还款提交失败", e);
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel,lendOrder.getOrderNo(),RepayOrderStatusEnum.SUBMIT_FAIL.name(), StringUtils.substring( e.getMessage(),0, 255));
            throw e;
        } catch (Exception e) {
            logger.warn("还款提交失败", e);
            repayBasicService.updateStatusAndMessageBySerialAndChannelAndOrderNo(request.getRepaymentId(), channel,lendOrder.getOrderNo(), RepayOrderStatusEnum.SUBMIT_FAIL.name(), StringUtils.substring( e.getMessage(),0, 255));
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_TRIAL_FAIL.getMsg());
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
