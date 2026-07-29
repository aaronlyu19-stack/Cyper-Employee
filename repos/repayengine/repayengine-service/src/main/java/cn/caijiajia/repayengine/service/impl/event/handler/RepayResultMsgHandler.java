package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.feignclient.LoanCustomerFeignClient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.repayengine.client.feign.AssemblingEngineClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.client.feign.LoanCoreClient;
import cn.caijiajia.repayengine.client.feign.PersonasClient;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.constant.MessageTopic;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.producer.RabbitTemplate;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service("repayResultMsgHandler")
public class RepayResultMsgHandler implements IEventHandler {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LoanCustomerFeignClient loanCustomerFeignClient;

    @Autowired
    private PersonasClient personasClient;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IRefundBillService refundBillService;

    @Autowired
    private IRebateService rebateService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private AssemblingEngineClient assemblingEngineClient;

    /**
     * 数据维度
     * C|合同明细
     * L|借据明细
     * T|期供明细
     * B|余额成分明细
     */
    public static final String RANGE = "T";

    public boolean ifAsyncMsgSupported(String msgTopic, String routeKey, Object msgObj) {
        // 判断是否当前类应该处理的消息类型，如果不是，返回false
        if (!MessageTopic.EXCHANGE_REPAY_RESULT.equals(msgTopic)) {
            return false;
        }
        // 如果是同步进入的，则 msgObj instanceof RepayApplyResultMsg=true;
        // 如果是异步进入的，则 msgObj instanceof RepayApplyResultMsg=false;直接发送
        if (!(msgObj instanceof RepayApplyResultMsg)) {
            if (msgObj instanceof String) {
                return false;
            }
            log.info(String.format("RepayApplyResultMsg.class type Object need,but found:%s", JSON.toJSON(msgObj)));
            return false;
        }
        RepayApplyResultMsg repayApplyResultMsg = (RepayApplyResultMsg) msgObj;
        // 如果消息类型是批扣的话，需要异步发送消息
        if (configs.getRepayResultMsgAsynRepayWays().contains(repayApplyResultMsg.getRepayWay().name())
             && configFunctions.checkRepayResultAsyncByUidPrefix(repayApplyResultMsg.getUid())) {
            return true;
        }
        return false;
    }

    public Event buildMessageEvent(String msgTopic, String routeKey, Object msgObj) {
        if (!(msgObj instanceof RepayApplyResultMsg)) {
            log.error(String.format("RepayApplyResultMsg.class type Object need,but found:%s", JSON.toJSON(msgObj)));
            return null;
        }
        RepayApplyResultMsg repayApplyResultMsg = (RepayApplyResultMsg) msgObj;
        Map<String, String> eventData = new HashMap<>();
        eventData.put(Constant.EVENT_MESSAGE_SENDER_KEY, msgTopic);
        eventData.put(Constant.EVENT_MESSAGE_SENDER_ROUTE_KEY, routeKey);
        eventData.put(Constant.EVENT_MESSAGE_SENDER_BODY, JSON.toJSONString(msgObj));
        Event event =
                Event.builder().bizSerial(repayApplyResultMsg.getBizSerial()).eventNo(UUID.randomUUID().toString())
                        .handleStatus(HandleStatus.INIT).relationBizNo(repayApplyResultMsg.getRepayApplyNo())
                        .eventData(eventData).eventType(EventType.EVENTTYPE_MSG_REPAY_RESULT).build();
        return event;
    }

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");
        if (!EventType.EVENTTYPE_MSG_REPAY_RESULT.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                    "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        if (event.getEventData() == null) {
            log.info(EventType.EVENTTYPE_MSG_REPAY_RESULT + "eventDate为空，EventNo:" + event.getEventNo());
            return HandleResult.success();
        }
        // 直接发送消息，如果消息发送失败，则下次等等重试
        try {
            rabbitTemplate.sendEventMessage(event);
            return HandleResult.success();
        } catch (Exception e) {
            RE_LOG.warn(e, "异步发送消息出现异常");
            return HandleResult.retry(e.getMessage());
        }
    }

    public RepayApplyResultMsg fetchRepayApplyResultMsg(Object msgBody) {
        RepayApplyResultMsg repayApplyResultMsg = null;
        if (msgBody instanceof RepayApplyResultMsg) {
            repayApplyResultMsg = (RepayApplyResultMsg) msgBody;
        }
        if (msgBody instanceof String) {
            repayApplyResultMsg = JSON.parseObject((String) msgBody, RepayApplyResultMsg.class);
        }
        // 更新本次还款订单信息
        enhanceRepayApplyResultMsg(repayApplyResultMsg);

        return repayApplyResultMsg;
    }

    /**
     * 更新本次还款订单信息
     *
     * @param repayApplyResultMsg
     */
    private void enhanceRepayApplyResultMsg(RepayApplyResultMsg repayApplyResultMsg) {
        if (configFunctions.isSwitchOn(FunSwitchCode.REPAY_RESULT_MSG_ENHANCE)) {
            // 更新用户信息
            refreshRepayUserDetail(repayApplyResultMsg);
            // 更新分期维度的入账信息
            refreshRepayOrderDetail(repayApplyResultMsg);
            //还款全链路新增信息(场景码、退款相关及失败code)
            refreshSceneCodeAndRefundDetail(repayApplyResultMsg);
        }
    }

    private void refreshSceneCodeAndRefundDetail(RepayApplyResultMsg repayApplyResultMsg) {
        Map<String, String> extMap = repayApplyResultMsg.getExtInfoMap();
        String sceneCode = configFunctions.grayGetSceneCode(extMap);
        repayApplyResultMsg.setSceneCode(sceneCode);
        repayApplyResultMsg.setExtInfoMap(extMap);
        AtomicInteger rebackAmount = new AtomicInteger(0);
        String rebackChannel = "";
        List<RefundBill> refundBills = refundBillService.getByRepayApplyNo(repayApplyResultMsg.getRepayApplyNo());
        if (CollectionUtils.isNotEmpty(refundBills)) {
            List<RefundBill> collect = refundBills.stream().filter(item -> !RefundStatus.ABORTED.equals(item.getRefundStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                rebackAmount.addAndGet(collect.stream().mapToInt(RefundBill::getRefundAmount).sum());
                rebackChannel = collect.get(0).getPayType();
                repayApplyResultMsg.setRebackCardNo(collect.get(0).getCardNo());
            }
        }
        List<RebateBill> rebateBillList = rebateService.getByRepayApplyNo(repayApplyResultMsg.getRepayApplyNo());
        if (CollectionUtils.isNotEmpty(rebateBillList)) {
            List<RebateBill> collect = rebateBillList.stream().filter(item -> !RebateStatus.ABORTED.name().equals(item.getRebateStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                rebackAmount.addAndGet(collect.stream().mapToInt(RebateBill::getRebateAmount).sum());
                rebackChannel = collect.get(0).getPayType();
                repayApplyResultMsg.setRebackCardNo(collect.get(0).getPayNo());
            }
        }
        repayApplyResultMsg.setRebackAmount(rebackAmount.get());
        repayApplyResultMsg.setRebackChannel(rebackChannel);
        List<DeductBill> deductBills = deductBillService.getByRepayApplyNo(repayApplyResultMsg.getRepayApplyNo());
        if (CollectionUtils.isNotEmpty(deductBills)) {
            repayApplyResultMsg.setStandardCodeList(RepayCategoryConverter.dedcutFailCode(deductBills));
            repayApplyResultMsg.setStandardMessageList(RepayCategoryConverter.dedcutFailMsg(deductBills));
        }
    }

    private void refreshRepayUserDetail(RepayApplyResultMsg repayApplyResultMsg) {
        //CustomerResp customerResp = loanCustomerFeignClient.getCustomerByUid(repayApplyResultMsg.getUid());
        CustomerInfoRes customerInfoRes = personasClient.getCustomerInfoByUid(repayApplyResultMsg.getUid());
        if (ObjectUtils.isNotEmpty(customerInfoRes)) {
            repayApplyResultMsg.getRepayDetailList().forEach(item -> {
                item.setCustomerNo(customerInfoRes.getCustomerNo());
                // item.setCustomerName(userApplyInfoResp.getName());
                item.setUid(customerInfoRes.getUid());
            });
        }
    }

    /**
     * 更新本次还款订单信息
     *
     * @param repayApplyResultMsg
     */
    private void refreshRepayOrderDetail(RepayApplyResultMsg repayApplyResultMsg) {
        List<PlanRepayEnhanceDetail> planRepayEnhanceDetailList = Lists.newArrayList();
        if (ObjectUtils.isEmpty(repayApplyResultMsg)) {
            return;
        }
        // 入账信息By分期分组
        Map<String, List<PlanRepayDetail>> planRepayDetailMap =
                repayApplyResultMsg.getRepayDetailList().stream().collect(Collectors.groupingBy(PlanRepayDetail::getStagePlanNo));

        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(
                repayApplyResultMsg.getUid(), null, repayApplyResultMsg.getStageOrderNoList(), null);

        final RepayApplyResultMsg finalRepayApplyResultMsg = repayApplyResultMsg;
        stageOrderWrapperList.stream().forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().stream().forEach(item -> {
                if (finalRepayApplyResultMsg.getStagePlanNoList().contains(item.getStagePlanNo())) {
                    PlanRepayEnhanceDetail planRepayEnhanceDetail = PlanRepayEnhanceDetail.builder()
                            .uid(stageOrderWrapper.getUid())
                            .orderNo(stageOrderWrapper.getStageOrderNo())
                            .productCd(stageOrderWrapper.getProductCd())
                            .supportAnyRepayInd(getSupportAnyRepayInd(stageOrderWrapper.getProductCd()))
                            .stagePlanNo(item.getStagePlanNo())
                            .stage(item.getStageNo())
                            .bank(stageOrderWrapper.getBank().name())
                            .assetId(stageOrderWrapper.getAssetId())
                            .orderStatus(stageOrderWrapper.getOrderStatus())
                            .planStatus(item.getLendStatus())
                            .planExceedStatus(item.getExceedStatus())
                            .repaymentDate(item.getRepaymentDate())
                            .accountNo(stageOrderWrapper.getAccountNo())
                            .annualFeeRate(stageOrderWrapper.getAnnualFeeRate())
                            .businessType(stageOrderWrapper.getBusinessType())
                            .deductType(finalRepayApplyResultMsg.getRepayWay().name())
                            .amount(item.getAmount())
                            .principal(item.getPrincipal())
                            .fee(item.getFee())
                            .warrantyFee(item.getWarrantyFee())
                            .amcFee(item.getAmcFee())
                            .interest(item.getInterest())
                            .lateFee(item.getLateFee())
                            .earlySettleFee(item.getEarlySettleFee())
                            .compoundInterest(item.getCompoundInterest())
                            .leftAmount(item.getLeftAmount())
                            .leftPrincipal(item.getLeftPrincipal())
                            .leftFee(item.getLeftFee())
                            .leftWarrantyFee(item.getLeftWarrantyFee())
                            .leftAmcFee(item.getLeftAmcFee())
                            .leftInterest(item.getLeftInterest())
                            .leftLateFee(item.getLeftLateFee())
                            .leftEarlySettleFee(item.getLeftEarlySettleFee())
                            .leftCompoundInterest(item.getLeftCompoundInterest())
                            .repaymentAmount(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getRepayAmount() != null)
                                    .mapToInt(PlanRepayDetail::getRepayAmount).sum())
                            .repaymentPrincipal(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getPrinciple() != null)
                                    .mapToInt(PlanRepayDetail::getPrinciple).sum())
                            .repaymentFee(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getFee() != null)
                                    .mapToInt(PlanRepayDetail::getFee).sum())
                            .repaymentWarrantyFee(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getWarrantyFee() != null)
                                    .mapToInt(PlanRepayDetail::getWarrantyFee).sum())
                            .repaymentAmcFee(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getAmcFee() != null)
                                    .mapToInt(PlanRepayDetail::getAmcFee).sum())
                            .repaymentInterest(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getInterest() != null)
                                    .mapToInt(PlanRepayDetail::getInterest).sum())
                            .repaymentLateFee(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getLateFee() != null)
                                    .mapToInt(PlanRepayDetail::getLateFee).sum())
                            .repaymentEarlySettleFee(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getEarlySettleFee() != null)
                                    .mapToInt(PlanRepayDetail::getEarlySettleFee).sum())
                            .repaymentCompoundInterest(Optional.ofNullable(planRepayDetailMap.get(item.getStagePlanNo()))
                                    .orElse(Lists.newArrayList()).stream().filter(v -> v.getCompoundInterest() != null)
                                    .mapToInt(PlanRepayDetail::getCompoundInterest).sum())
                            .build();
                    planRepayEnhanceDetailList.add(planRepayEnhanceDetail);
                }
            });
        });
        repayApplyResultMsg.setRepayEnhanceDetailList(planRepayEnhanceDetailList);
    }

    private String getSupportAnyRepayInd(String productCd){
        if(StringUtils.isBlank(productCd)){
            return null;
        }
        PFProductItem productItem = assemblingEngineClient.queryProductInfoByProductCd(productCd);
        if(productItem == null){
            return null;
        }
        return productItem.getSupportAnyRepayInd();
    }
}
