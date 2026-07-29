package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DefaultCardBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionTrailReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.common.vo.DefaultCardVo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 人工扣款卡处理器
 *
 * 负责查询和处理人工扣款相关的银行卡信息，包括：
 * 1. 查询订单的默认扣款卡（支持PaymentEngine和CardEngine两种方式）
 * 2. 查询订单支持的扣款卡列表
 * 3. 根据渠道配置选择合适的默认卡获取策略
 *
 * 支持灰度切换默认卡查询方式，并提供多种默认卡降级策略。
 *
 *
 * @author moruihai
 * @date 2021-08-02
 */
@Service("manualDeductCardProcess")
@Slf4j
public class ManualDeductCardProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private CardCommonService cardCommonService;
    @Autowired
    private Configs configs;

    /**
     * 执行卡信息查询处理流程
     *
     * 主要处理逻辑：
     * 1. 根据配置获取支持PaymentEngine的渠道列表
     * 2. 对每个订单查询默认扣款卡（根据渠道选择查询方式）
     * 3. 对每个订单查询可扣款的卡列表
     * 4. 将查询结果存入上下文供后续流程使用
     *
     *
     * @param processContext      流程上下文
     * @param manualDeductContext 人工扣款上下文，包含订单信息和试算请求
     * @return 处理成功结果
     */
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        log.debug("manualDeductCardProcess, deductNo = {}", manualDeductContext.getDeductNo());
        ManualDeductConfigBo manualDeductConfigBo = configs.getManualDeductConfigBo();
        // 走paymentengine获取渠道默认卡的channel配置
        List<String> paymentEngineDefaultCard = manualDeductConfigBo.getPaymentEngineDefaultCard();
        log.debug("paymentEngineDefaultCard = {}", paymentEngineDefaultCard);

        ManualDeductionTrailReq trailReq = manualDeductContext.getTrailReq();
        List<TrailOrderInfo> trailOrderInfoList = trailReq.getTrailOrderInfoList();
        //订单号 -- 订单信息 map
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        //订单支持默认卡
        Map<String, DefaultCardBo> orderDefaultCardMap = new HashMap<>();
        Map<String, List<TrailOrderInfo>> mapTrailOrderInfo = trailOrderInfoList.stream().collect(Collectors.groupingBy(TrailOrderInfo::getOrderNo));
        //订单支持的卡列表
        Map<String, List<CardBo>> orderSupportCardMap = new HashMap<>();
        mapTrailOrderInfo.forEach((k,v) ->{
            OrdersInfo ordersInfo = ordersInfoMap.get(k);
            // 查询默认卡
            DefaultCardBo defaultCard = getDefaultCard(ordersInfo, paymentEngineDefaultCard);
            orderDefaultCardMap.put(k, defaultCard);
            // 查询卡列表
            List<CardBo> cardBos = cardCommonService.canDeductCardList(ordersInfo.getUid(), ordersInfo.getBank(), ordersInfo.getChannel(), ordersInfo.getBusinessType());
            orderSupportCardMap.put(k, cardBos);
        });
        manualDeductContext.setOrderDefaultCardMap(orderDefaultCardMap);
        manualDeductContext.setOrderSupportCardMap(orderSupportCardMap);

        return createSuccessProcessResult();
    }

    /**
     * 获取当前业务流程节点
     *
     * @return 当前业务流程节点枚举
     */
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductCardProcess;
    }


    /**
     * 获取订单的默认扣款卡
     *
     * 根据配置和渠道信息选择合适的默认卡获取策略：
     * 1. 如果开启灰度，调用CardEngine V2接口获取
     * 2. 如果渠道在PaymentEngine配置列表中，调用PaymentEngine接口
     * 3. 否则调用CardEngine接口，如果没有渠道默认卡则降级为还呗默认卡
     *
     *
     * @param ordersInfo               订单信息
     * @param paymentEngineDefaultCard PaymentEngine支持的渠道列表
     * @return 默认卡信息，如果没有则返回null
     */
    private DefaultCardBo getDefaultCard(OrdersInfo ordersInfo, List<String> paymentEngineDefaultCard){
        String channel = ordersInfo.getChannel();
        String bank = ordersInfo.getBank();
        String businessType = ordersInfo.getBusinessType();
        String uid = ordersInfo.getUid();
        ManualDeductConfigBo manualDeductConfigBo = configs.getManualDeductConfigBo();

        if (manualDeductConfigBo.isGrayDefaultCard()){
            return convertDefaultCardBo(cardCommonService.getDefaultDebitCardV2(uid, businessType, null, channel));
        }
        if(paymentEngineDefaultCard.contains(channel)){
            log.debug("走paymentengine获取渠道默认卡");
            CardInfoVo paymentEngineDefault = cardCommonService.getDefaultCardByChannel(uid, channel, businessType);
            return convertDefaultCardBo(paymentEngineDefault);
        }
        log.debug("走cradengine获取渠道默认卡");
        DefaultDebitCardResp cardEngineDefault =  cardCommonService.getDefaultDebitCard(uid, businessType, bank, channel);
        // 如果没有渠道默认卡，则用还呗默认卡代替
        if(cardEngineDefault == null && !Constants.HNB.equals(channel)){
            log.debug("没有渠道默认卡，则用还呗默认卡代替");
            cardEngineDefault =  cardCommonService.getDefaultDebitCard(uid, businessType, bank, Constants.HNB);
        }
        return convertDefaultCardBo(cardEngineDefault);
    }


    /**
     * 转换CardEngine默认卡响应为默认卡Bo
     *
     * @param defaultDebitCardResp CardEngine默认卡响应
     * @return 默认卡Bo，如果响应为空则返回null
     */
    private DefaultCardBo convertDefaultCardBo(DefaultDebitCardResp defaultDebitCardResp){
        log.debug("defaultDebitCardResp  = {}", JSON.toJSONString(defaultDebitCardResp));
        if(null != defaultDebitCardResp){
            DefaultCardBo defaultCardBo = new DefaultCardBo();
            defaultCardBo.setCardNo(defaultDebitCardResp.getCardNo());
            defaultCardBo.setCardId(defaultDebitCardResp.getCardId());
            return defaultCardBo;
        }
        return null;
    }

    /**
     * 转换PaymentEngine卡信息为默认卡Bo
     *
     * @param cardInfoVo PaymentEngine卡信息
     * @return 默认卡Bo，如果响应为空则返回null
     */
    private DefaultCardBo convertDefaultCardBo(CardInfoVo cardInfoVo){
        log.debug("cardInfoVo  = {}", JSON.toJSONString(cardInfoVo));
        if(cardInfoVo != null){
            DefaultCardBo defaultCardBo = new DefaultCardBo();
            defaultCardBo.setCardNo(cardInfoVo.getCardNo());
            defaultCardBo.setCardId(cardInfoVo.getCardId());
            return defaultCardBo;
        }
        return null;
    }

    /**
     * 转换默认借记卡Bo为默认卡Bo
     *
     * @param debitCardBo 默认借记卡Bo
     * @return 默认卡Bo，如果响应为空则返回null
     */
    private DefaultCardBo convertDefaultCardBo(DefaultDebitCardBo debitCardBo){
        log.debug("debitCardBo  = {}", JSON.toJSONString(debitCardBo));
        if(debitCardBo != null){
            DefaultCardBo defaultCardBo = new DefaultCardBo();
            defaultCardBo.setCardNo(debitCardBo.getCardNo());
            defaultCardBo.setCardId(debitCardBo.getCardId());
            return defaultCardBo;
        }
        return null;
    }

}