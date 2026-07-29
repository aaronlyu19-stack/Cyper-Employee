package cn.caijiajia.hbloandeal.service.enjoypay;

import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.QueryChannelContractStatusResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author: create by gyk
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.enjoypay
 * @date:2021/04/13
 **/
@Slf4j
@Service
public class EnjoyPayDefaultSetCardService {


    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private EnjoyPayAccountService enjoyPayAccountService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static String HB_LOAN_DEAL = "hbloandeal";

    /**
     * 异步设置默认还款卡
     *
     */
    public void asynchronousSetDefaultRepayCard(String cardId,String uid){
        try{
            final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
            CompletableFuture.runAsync(() -> {
                ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
                dealDefaultRepayCard(cardId,uid);
                log.debug("还享花开户流程设置还款默认卡开始:cardId:{}，uid:{}", cardId,uid);
            });
        }catch (Exception e){
            log.debug("还享花开户流程设置还款默认卡失败:cardId:{}，uid:{}", cardId,uid,e);
        }

    }

    /**
     * 设置默认还款卡
     *
     *  针对未开户（新增用户）
     */
    private void dealDefaultRepayCard(String cardId,String uid){
        //是否已经设置过还享花默认还款卡
        Map<String,String> paramsEP = Maps.newHashMap();
        paramsEP.put("systemNo",SystemNoCode.HB.name());
        paramsEP.put("bizType",BizTypeCode.ENJOY_PAY.name());
        paramsEP.put("uid",uid);
        paramsEP.put("requestSource",HB_LOAN_DEAL);
        DefaultDebitCardResp resp = signDebitCardFeignClient.fetchDefaultDebitCard(paramsEP);
        if (null != resp){
            return;
        }
        //是否需要把当前卡设置默认还款卡
        if (!needSetDefaultRepayCard(cardId,uid)){
            //若该卡未完成签协议支付，根据还呗默认还款卡自动静默设置为还享花默认还款卡
            Map<String,String> paramsHB = Maps.newHashMap();
            paramsHB.put("systemNo",SystemNoCode.HB.name());
            paramsHB.put("bizType",BizTypeCode.BALANCE_TRANSFER.name());
            paramsHB.put("uid",uid);
            paramsHB.put("requestSource",HB_LOAN_DEAL);
            DefaultDebitCardResp respHB = signDebitCardFeignClient.fetchDefaultDebitCard(paramsHB);
            if (null != respHB){
                //设置还享花默认卡
                setDefaultRepayCard(respHB.getCardId(),uid,BizTypeCode.ENJOY_PAY);
            }
            return;
        }

        //设置成还享花默认还款卡
        setDefaultRepayCard(cardId,uid,BizTypeCode.ENJOY_PAY);
    }

    /**
     * 是否需要设置默认还款卡
     * 前提：
     *      1、该卡已签协议支付
     *      2、该卡在支持默认扣款的银行列表内
     */
    private boolean needSetDefaultRepayCard(String cardId,String uid){
        CardVo cardVo = queryCardByCardId(uid, cardId);
        if (null == cardVo){
            return false;
        }
        QueryChannelContractStatusResp resp = paymentFeignClient.queryChannelContractStatus(QueryChannelContractStatusReq.builder()
                .cardNo(cardVo.getCardNo())
                .uid(uid)
                .build());
        boolean isSign = false;
        if (resp != null&& CollectionUtils.isNotEmpty(resp.getChannelSignContractStatusList())
                && resp.getChannelSignContractStatusList().stream().anyMatch(channelSignContractStatus -> BooleanUtils.isTrue(channelSignContractStatus.isStatus()))) {
            isSign = true;
        }
        boolean isSupport = false;
        Map<String,Object> resultMap = enjoyPayAccountService.isSupportCard(cardVo.getCardNo(),"BXBANK","DEBIT");
        if ((Boolean) resultMap.get("isSupport")){
            isSupport = true;
        }
        if (isSign && isSupport){
            return true;
        }
        return false;
    }

    /**
     * 设置默认还款卡
     */
    private void setDefaultRepayCard(String cardId,String uid,BizTypeCode bizTypeCode){
        BindDefaultDebitCardReq bindDefaultDebitCardReq = BindDefaultDebitCardReq.builder().cardId(cardId).build();
        bindDefaultDebitCardReq.setUid(uid);
        bindDefaultDebitCardReq.setRequestSource(HB_LOAN_DEAL);
        bindDefaultDebitCardReq.setBizType(bizTypeCode);
        bindDefaultDebitCardReq.setSystemNo(SystemNoCode.HB);
        signDebitCardFeignClient.bindDefaultDebitCard(bindDefaultDebitCardReq);
    }

    /** 根据cardId获取cardIfo*/
    public CardVo queryCardByCardId(String uid, String cardId){
        if(StringUtils.isBlank(cardId)){
            return null;
        }
        CardIdsForm cardIdsForm = new CardIdsForm();
        cardIdsForm.setCardIds(Lists.newArrayList(cardId));
        // 客户中心sdk迁移
        CardsWrapper cardsWrapper = customerSdk.getCardsByCardIds(uid, cardIdsForm);
        if(null != cardsWrapper){
            List<CardVo> cards = cardsWrapper.getCards();
            if (CollectionUtils.isNotEmpty(cards)){
                return cards.get(0);
            }
        }
        return null;
    }
}
