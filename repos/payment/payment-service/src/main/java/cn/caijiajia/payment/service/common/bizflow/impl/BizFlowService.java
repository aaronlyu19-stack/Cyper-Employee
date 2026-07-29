package cn.caijiajia.payment.service.common.bizflow.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.BizFlowUpgradationConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.bizflow.ChannelRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.bizflow.PaymentTransBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.TransLogDto;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author GengZhuozhuo
 * @date 2020-07-15
 */
@Slf4j
@Service
public class BizFlowService {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * 还款申请业务流
     *
     * @param form
     * @param channelRouterResultBo
     * @return todo-gzz: error 无调用，bizflow 1.5 无需迁移
     */
    @Deprecated
    public TransResult initRepayBizFlow(UserPayForm form, ChannelRouterResultBo channelRouterResultBo) {

        // 首个渠道
        PaymentTransBo repayTransBo = PaymentTransBo.builder()
                .userPayForm(form)
                .channelList(new LinkedList<>(channelRouterResultBo.getChannelsList()))
                .channelCostMap(channelRouterResultBo.getChannelCostMap())
                .build();
        BizFlowReq bizFlowReq = BizFlowReq.builder()
                .bizKey(BizFlowKeyCode.USER_PAY_V2.getBizKey())
                .bizSerial(String.valueOf(form.getPaymentTransSerial()))
                .requestParam(repayTransBo)
                .build();
        // todo-gzz: bizflow1.5 done 待废弃
        bizFlowClient.runBizFlow(bizFlowReq);

        // 查订单表状态
        PaymentTrans dbPaymentTrans = paymentTransMapper.selectByPrimaryKey(form.getPaymentTransSerial());
        paymentTransService.freshPaymentTransHbCode(dbPaymentTrans);
        String result = dbPaymentTrans.getResult();

        TransResult transResult = TransResult.builder()
                .amount(dbPaymentTrans.getAmount().intValue())
                .result(TransResultStatus.valueOf(result))
                .thirdPartySerial(dbPaymentTrans.getThirdPartyMerchSerial())
                .message(dbPaymentTrans.getThirdPartyMessage())
                .merchId(dbPaymentTrans.getThirdPartyMerchId())
                .merchSerial(dbPaymentTrans.getThirdPartyMerchSerial())
                .hbCode(dbPaymentTrans.getHbCode())
                .build();

        // 查最后渠道交易流水号
        TransLogExample example = new TransLogExample();
        example.setOrderByClause("id desc");
        example.createCriteria()
                .andOrderNoEqualTo(form.getPaymentTransSerial());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(transLogs)) {
            transResult.setTransSerial(transLogs.get(0).getTransSerial());
            // 构建扩展信息
            TransLogDto transLogDto = new TransLogDto();
            BeanUtils.copyProperties(transLogs.get(0), transLogDto);
            transResult.buildTransResultExtend(transLogDto);
            List<String> channels = (List<String>) CollectionUtils.collect(transLogs, TransLog::getThirdPartyChannel);
            transResult.setChannels(channels);
        }

        if (!StringUtils.isBlank(dbPaymentTrans.getThirdPartyCode())) {
            try {
                transResult.setCode(Integer.valueOf(dbPaymentTrans.getThirdPartyCode()));
            } catch (NumberFormatException e) {
                log.warn("User pay init repay bizFlow code error code={}", dbPaymentTrans.getThirdPartyCode(), e);
            }
        }
        return transResult;

    }

    public String getBizFlow15Key(String bizFlowKey, String grayValue) {
        Map<String, BizFlowUpgradationConfig> bizFlow15UpgradationConfig = paymentConfigs.getBizFlow15UpgradationConfig();

        if (MapUtils.isEmpty(bizFlow15UpgradationConfig)) {
            return null;
        }
        if (!bizFlow15UpgradationConfig.containsKey(bizFlowKey)) {
            return null;
        }
        BizFlowUpgradationConfig bizFlowUpgradationConfig = bizFlow15UpgradationConfig.get(bizFlowKey);
        if (Objects.isNull(bizFlowUpgradationConfig)) {
            return null;
        }

        if (!paymentConfigSmartFunctions.isSwitchOn(bizFlowUpgradationConfig.getFunSwitchCode(), grayValue)) {
            return null;
        }

        // 使用新流程
        String bizFlowKey15;
        switch (bizFlowKey) {
            case "Payment_UserPay_V1.0.0":
                // 代收老流程
                bizFlowKey15 = BizFlowKeyCode.USER_PAY_V3.getBizKey();
                break;
            case "Payment_UserPay_Ledger_Account_V1.0.0":
                // 代扣异步流程
                bizFlowKey15 = BizFlowKeyCode.PAYMENT_USERPAY_LEDGER_ACCOUNT.getBizKey();
                break;
            case "Payment_MerchPay_V3.0.0":
                // payment 代付3.0
                bizFlowKey15 = BizFlowKeyCode.MERCH_PAY_V2.getBizKey();
                break;
            case "channel_support_bank_name_list":
                // 渠道支持的银行名称列表
                bizFlowKey15 = BizFlowKeyCode.CHANNEL_SUPPORT_BANK_NAME_LIST_V2.getBizKey();
                break;
            case "payment_contract_sign_channel_router":
                // 协议签约渠道路由
                bizFlowKey15 = BizFlowKeyCode.CONTRACT_SIGN_CHANNEL_ROUTER_V2.getBizKey();
                break;
            case "payment_bank_card_authentication_channel_router":
                // 银行卡鉴权渠道路由
                bizFlowKey15 = BizFlowKeyCode.BANK_CARD_AUTHENTICATION_CHANNEL_ROUTER_V2.getBizKey();
                break;
            case "payment_pay_channel_router":
                // 银行卡鉴权渠道路由
                bizFlowKey15 = BizFlowKeyCode.PAY_CHANNEL_ROUTER_V3.getBizKey();
                break;
            default:
                return null;
        }

        if (!StringUtils.isBlank(bizFlowUpgradationConfig.getBizFlowKey())) {
            // 使用 confplus 中配置的 bizflow 1.5 key
            bizFlowKey15 = bizFlowUpgradationConfig.getBizFlowKey();
        }
        return bizFlowKey15;
    }

}
