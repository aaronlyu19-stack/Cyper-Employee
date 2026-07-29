package cn.caijiajia.fundcore.service.standard.repay.repaystrategy;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductChannelAndProtocolModule;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.fundconfig.common.workshop.constant.HbSharePaymentProtocolSceneEnum;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.GetUserPayToolInfoReq;
import cn.caijiajia.payment.common.resp.GetUserPayToolInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：还款策略装载器，用于讲还款所需要的策略 加载到上下文
 * 1. 目前业务场景，仅为从 payment获取 还款渠道策略 实用
 * 直接在该方法中处理
 * @auth ：majc
 * @date ：2024/4/10
 **/
@Slf4j
@Component
public class FundStandardRepayStrategyLoader {

    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;
    @Autowired
    private PaymentAdapter paymentAdapter;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected StandGraySwitcher graySwitcher;

    public List<CreditContractInfo> getCreditContractInfo(RepayTransBo repayTransBo, RepayCheckContext context) {

        try {
            if (!graySwitcher.repayStrategyGray(repayTransBo.getBank(), repayTransBo.getBizSerial())) {
                return null;
            }

            StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(repayTransBo.getOrderNo());

            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule() == null
                    ? fundConfigService.getFundConfigFundRepayRule(order.getFund(), order.getAssetId()) : context.getFundConfigFundRepayRule();
            return getCreditContractInfo(repayTransBo, order, fundConfigFundRepayRule);
        } catch (Exception e) {
            log.warn("FundStandardRepayStrategyLoader,加载还款策略异常,{}", JSONObject.toJSONString(repayTransBo), e);
            return null;
        }
    }

    /**
     * 获取签约协议信息
     * 1. 判断是否需要共享签约信息
     * 2. 需要获取
     * 1. 获取本次还款卡信息
     * 2. 调用 payment 获取签约信息
     * a. 传入卡相关信息，配置相关渠道等
     * b. 返回对应经过排序后的签约渠道信息，以及关联的卡签约信息
     *
     * @param repayTransBo
     * @param order
     * @return
     */
    private List<CreditContractInfo> getCreditContractInfo(RepayTransBo repayTransBo, StageOrder order, FundConfigFundRepayRule fundConfigFundRepayRule) {
        FundDeductChannelAndProtocolModule fundDeductChannelAndProtocolModule = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule();

        List<String> hbSharePaymentProtocolScenes = fundDeductChannelAndProtocolModule.getHbSharePaymentProtocolScenes();
        if (CollectionUtils.isEmpty(hbSharePaymentProtocolScenes) || !hbSharePaymentProtocolScenes.contains(HbSharePaymentProtocolSceneEnum.SHARE_IN_REPAY.name())) {
            return null;
        }

        RepayReq repayReq = repayTransBo.getRepayReq();

        CustomerCardInfoBo card = fundCoreCustomerCardService.getCardByCardNo(null, repayReq.getCardNo(), null, true);
        GetUserPayToolInfoReq getUserPayToolInfoReq = new GetUserPayToolInfoReq();
        getUserPayToolInfoReq.setUid(repayReq.getUid());
        getUserPayToolInfoReq.setUserName(card.getUname());
        getUserPayToolInfoReq.setCardTypeEnum(convertCardType(card.getCardType()));
        getUserPayToolInfoReq.setCardNo(card.getCardNo());
        getUserPayToolInfoReq.setBankName(card.getBankName());
        getUserPayToolInfoReq.setAmount(repayReq.getRepayTotal());
        getUserPayToolInfoReq.setSupportPayChannelList(fundDeductChannelAndProtocolModule.getFundPaymentSignChannelList().stream().map(v -> toPayChannel(v)).collect(Collectors.toList()));
        getUserPayToolInfoReq.setBankId(order.getFund());
        getUserPayToolInfoReq.setAssetId(order.getAssetId());
        String extend = order.getExtend();
        if (StringUtils.isNotBlank(extend)) {
            OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(order.getId(), order.getExtend());
            getUserPayToolInfoReq.setOrderChannel(orderExtendBo.getLendSource());
        }
        getUserPayToolInfoReq.setStageOrderNo(order.getStageOrderNo());
        GetUserPayToolInfoResp userPayToolInfo = paymentAdapter.getUserPayToolInfo(getUserPayToolInfoReq);
        return buildCreditContractInfo(userPayToolInfo, getUserPayToolInfoReq, card);
    }

    /**
     * 构建卡签约信息
     * 1. 如果签约信息为空，则直接返回
     * 2. 获取返回的列表进行排序
     * 1. 仅获取排序第一的渠道信息即可
     * 2. 组装需要卡签约相关信息
     *
     * @param userPayToolInfo
     * @param getUserPayToolInfoReq
     * @param cardByCardNoV2
     * @return
     */
    private List<CreditContractInfo> buildCreditContractInfo(GetUserPayToolInfoResp userPayToolInfo, GetUserPayToolInfoReq getUserPayToolInfoReq, CustomerCardInfoBo cardByCardNoV2) {
        if (userPayToolInfo == null || CollectionUtils.isEmpty(userPayToolInfo.getPayChannelInfoList())) {
            return new ArrayList<>();
        }
        List<CreditContractInfo> creditContractInfos = new ArrayList<>();
        List<GetUserPayToolInfoResp.PayChannelInfo> payChannelInfos = userPayToolInfo.getPayChannelInfoList().stream()
                .sorted(Comparator.comparingInt(GetUserPayToolInfoResp.PayChannelInfo::getOrderNum)).collect(Collectors.toList());

        for (GetUserPayToolInfoResp.PayChannelInfo payChannelInfo : payChannelInfos) {
            GetUserPayToolInfoResp.SignContractInfo signContractInfo = payChannelInfo.getSignContractInfo();
            GetUserPayToolInfoResp.UserInfo userInfo = payChannelInfo.getUserInfo();
            creditContractInfos.add(CreditContractInfo.builder()
                    .channel(payChannelInfo.getPayChannelCode())
                    .cardNo(getUserPayToolInfoReq.getCardNo())
                    .contractNo(signContractInfo.getContractNo())
                    .idNo(userInfo.getCertificateNo())
                    .phoneNo(userInfo.getMobile())
                    .signDate(signContractInfo.getSignContractAt())
                    .cardVo(cardByCardNoV2)
                    // 商户号
                    .merchId(payChannelInfo.getMerchId())
                    .fee(payChannelInfo.getFee())
                    .build());
        }
        return creditContractInfos;
    }

    private ThirdPartyChannel toPayChannel(String v) {
        return ThirdPartyChannel.valueOf(v);
    }

    private CardTypeEnum convertCardType(CardType cardType) {
        if (cardType == null) {
            return null;
        }
        if (CardType.DEBIT.equals(cardType)) {
            return CardTypeEnum.DEBIT;
        }
        if (CardType.CREDIT.equals(cardType)) {
            return CardTypeEnum.CREDIT;
        }
        return null;
    }
}
