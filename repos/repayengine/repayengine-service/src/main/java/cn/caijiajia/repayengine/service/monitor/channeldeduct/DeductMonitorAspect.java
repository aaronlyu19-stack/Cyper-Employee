package cn.caijiajia.repayengine.service.monitor.channeldeduct;

import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.event.handler.DeductResultNoticeHandler;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2018/10/22
 */
@Slf4j
@Aspect
@Component
public class DeductMonitorAspect {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String BANK_SERIAL = "bankSerial";
    private static final String WORK_ORDER_NO = "workOrderNo";
    private static final String CHARGE_UP_CHANNEL = "chargeUpChannel";
    private static final String CHARGE_UP_CHANNEL_TYPE = "chargeUpChannelType";

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private IChannelDeductMonitor channelDeductMonitor;

    @Autowired
    private IEventService eventService;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Autowired
    private FundConfig fundConfig;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    @Pointcut("@annotation(deductSubmitMonitor)")
    public void annotationDeductSubmitMonitor(DeductSubmitMonitor deductSubmitMonitor) {
        // 扣款提交切点
    }

    @Pointcut("@annotation(deductResultMonitor)")
    public void annotationDeductResultMonitor(DeductResultMonitor deductResultMonitor) {
        // 扣款结果查询切点
    }

    @Around(value = "annotationDeductSubmitMonitor(deductSubmitMonitor)", argNames = "joinPoint,deductSubmitMonitor")
    public Object around(ProceedingJoinPoint joinPoint, DeductSubmitMonitor deductSubmitMonitor) throws Throwable {
        RepayQueryResult resp = (RepayQueryResult) joinPoint.proceed();
        if (joinPoint.getArgs() != null && joinPoint.getArgs().length > 0) {
            Object object = joinPoint.getArgs()[0];
            if (object instanceof BaseDeductBill) {
                deductResultNotice(resp, (BaseDeductBill) joinPoint.getArgs()[0]);
            }
        }
        return resp;
    }

    @Around(value = "annotationDeductResultMonitor(deductResultMonitor)", argNames = "joinPoint,deductResultMonitor")
    public Object around(ProceedingJoinPoint joinPoint, DeductResultMonitor deductResultMonitor) throws Throwable {
        RepayQueryResult resp = (RepayQueryResult) joinPoint.proceed();
        if (joinPoint.getArgs() != null && joinPoint.getArgs().length > 0) {
            Object object = joinPoint.getArgs()[0];
            if (object instanceof BaseDeductBill) {
                deductResultNotice(resp, (BaseDeductBill) joinPoint.getArgs()[0]);
            }
        }
        return resp;
    }

    private void deductResultNotice(RepayQueryResult resp, BaseDeductBill deductBill) {
        //非成功不推送
        if (resp.getResult() != RepayQueryResult.RepayResult.SUCCESS) {
            return;
        }
        //轻资产不推送
        if (deductBill.getAssetBank() != null && fundConfig.isSeamlessV2(deductBill.getAssetBank().name())) {
            return;
        }
        //线下还款老逻辑不推送。新逻辑会有bankSerial推送
        if (deductBill.getPayType() == PayType.AO_OFFLINE_PAY && StringUtils.isBlank(deductBill.fetchExtInfo().getBankSerial())) {
            return;
        }
        DeductResultNoticeInput input = buildNoticeInputFromDeductBill(deductBill, resp);
        try {
            //添加还款视图埋点
            repayFlowTraceProxy.deductResultNotice(FlowTraceBo.builder().uid(deductBill.getUid()).repayLifeToken(deductBill.getRepayApplyNo()).build());

            channelDeductMonitor.deductResultNotice(input);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向台账推送扣款成功数据，推送发生异常", input));
            saveEvent(input);
        }
    }

    private void saveEvent(DeductResultNoticeInput input) {
        try {
            eventService.saveEvent(DeductResultNoticeHandler.buildEvent(input), CommonConst.REPAY_ENGINE);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("向台账推送扣款成功数据，异步推送任务写入重复", input));
                return;
            }
            throw e;
        }
    }

    private DeductResultNoticeInput buildNoticeInputFromDeductBill(BaseDeductBill deductBill, RepayQueryResult resp) {
        DeductResultNoticeInput req = new DeductResultNoticeInput();
        req.setChannel(deductBill.getPayChannel().name());
        Map<String, String> extraMap = new HashMap();
        if (deductBill.getPayChannel() == PayChannel.DOCKING || deductBill.getPayChannel() == PayChannel.GUARANTEE || deductBill.getPayChannel() == PayChannel.PARTNER) {
            req.setOrderNo(calcStageOrder(deductBill));
        }
        if (deductBill.getPayChannel() == PayChannel.PAYMENT && deductBill.getPayType() == PayType.AO_OFFLINE_PAY) {
            req.setChannel(PayChannel.AO_OFFLINE.name());
            extraMap.put(BANK_SERIAL, deductBill.fetchExtInfo().getBankSerial());
            extraMap.put(WORK_ORDER_NO, deductBill.getRepayApplyNo());
            extraMap.put(CHARGE_UP_CHANNEL, deductBill.fetchExtInfo().getChargeUpChannel());
            extraMap.put(CHARGE_UP_CHANNEL_TYPE, deductBill.fetchExtInfo().getChargeUpChannelType());
        }
        req.setBank(deductBill.getAssetBank() == null ? null : deductBill.getAssetBank().name());
        req.setAssetId(deductBill.fetchExtInfo().getAssetId());
        req.setUid(deductBill.getUid());
        boolean channelFinalTimeReturned = (deductBill.getPayChannel().isPayment() || deductBill.getPayChannel().isDocking()) && resp.getDeductBillExtInfo() != null && resp.getDeductBillExtInfo().getTransChannelFinalTime() != null;
        if (channelFinalTimeReturned) {
            req.setDeductTime(resp.getDeductBillExtInfo().getTransChannelFinalTime());
        } else {
            req.setDeductTime(DateUtil.toDate(LocalDateTime.now()));
        }
        req.setMerchantId(resp.fetchExtInfo().getMerchId());
        req.setAmount((resp.getRepaySuccessAmount() != null && resp.getRepaySuccessAmount() > 0) ? resp.getRepaySuccessAmount() : deductBill.getDeductAmount());
        req.setDeductSerial(deductBill.getIncomeSerialNo());
        req.setRepayChannel(getRepayChannel(deductBill,resp));
        req.setProductList(buildProductList(deductBill));
        req.setExtraInfo(JSON.toJSONString(extraMap));
        return req;
    }

    /**
     * 获取扣款渠道
     * 当合作方扣款时,扣款渠道按照合作方code传值。
     * AMC需求添加该逻辑，即传AMC机构code，林志已确认。
     * 小贷无担保走DOCKING且非AO线下还款:使用deductBill.assetBank而不是实际扣款渠道
     * 小贷无担保走PAYMENT:使用Payment返回的实际扣款渠道
     * AO线下还款:保持原状,使用ExtInfo.repayChannel
     * @param deductBill 扣款单
     * @param resp 扣款结果
     * @return 扣款渠道
     */
    private String getRepayChannel(BaseDeductBill deductBill, RepayQueryResult resp) {
        // 小贷无担保走DOCKING且非AO线下还款: 使用assetBank
        if (grayApiConfigs.getXdUnsecuredAssetList().contains(deductBill.fetchExtInfo().getAssetId())
                && PayChannel.DOCKING.equals(deductBill.getPayChannel())
                && !PayType.isAoOfflinePay(deductBill.getPayType())) {
            return deductBill.getAssetBank() == null ? null : deductBill.getAssetBank().name();
        }
        // 合作方扣款
        if(deductBill.getPayChannel().equals(PayChannel.PARTNER)){
            return deductBill.fetchExtInfo().getPartnerCode();
        }
        // 其他场景: 微信支付使用子商户号,其他使用ExtInfo.repayChannel
        return PayType.isWechatPay(deductBill.getPayType()) ? resp.fetchExtInfo().getWeChatSubAppPayChannel() : resp.fetchExtInfo().getRepayChannel();
    }

    /**
     * 账期制ve320走决策时，stageOrderComponentList有值，stageorder.product有值；账期制ve320不走决策时，stageOrderComponentList无值
     * 分期制vh310走决策时，stageOrderComponentList有值，stageorder.product无值
     */
    private List<String> buildProductList(BaseDeductBill deductBill) {
        List<DeductBillStageOrderComponent> stageOrderComponentList = deductBill.fetchExtInfo().getRepayStagePlanInfo();
        if (CollectionUtils.isEmpty(stageOrderComponentList)) {
            return Lists.newArrayList();
        }
        List<StageOrderWrapper> stageOrderWrapperList = deductBill.fetchExtInfo().getStageOrderWrapperList();
        if (stageOrderWrapperList == null) {
            return Lists.newArrayList();
        }
        Map<String, StageOrderWrapper> stageOrderWrapperMap = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        return stageOrderComponentList.stream()
                .map(DeductBillStageOrderComponent::getStageOrderNo)
                .distinct()
                .map(stageOrderWrapperMap::get)
                .filter(Objects::nonNull)
                .map(StageOrderWrapper::getProduct)
                .filter(Objects::nonNull)
                .distinct()
                .map(ProductEnum::name)
                .collect(Collectors.toList());
    }

    private String calcStageOrder(BaseDeductBill deductBill) {
        List<String> stageOrderList = repaymentBillService.getStageOrderList(deductBill.getRepaymentBillNo());
        if (CollectionUtils.isNotEmpty(stageOrderList)) {
            return stageOrderList.get(0);
        }
        return null;
    }
}
