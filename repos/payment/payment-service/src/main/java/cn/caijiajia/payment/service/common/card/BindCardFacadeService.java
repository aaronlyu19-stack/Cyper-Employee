package cn.caijiajia.payment.service.common.card;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.DictCodeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.BindCardParamsReq;
import cn.caijiajia.payment.common.req.BindCardSupportBankListReq;
import cn.caijiajia.payment.common.resp.BindCardParamsResp;
import cn.caijiajia.payment.common.resp.BindCardSupportBankListResp;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackResponse;
import cn.caijiajia.payment.domain.bo.common.card.BindCardParamsInputBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardParamsOutputBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardSignResultBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardSupportBanksBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.card.SyncBindCardResultParam;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.IDictService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.factory.BindCardServiceFactory;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 绑卡门面service
 * 为不同的绑卡类型业务对外提供一个统一的出口
 * 具体的绑卡类型业务service通过工厂模式实现
 *
 * @version 1.0.0
 * @date 2021/11/5
 */
@Service
@Slf4j
public class BindCardFacadeService {

    @Autowired
    private BindCardServiceFactory bindCardServiceFactory;

    @Autowired
    private IDictService dictService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    private static final String SUPPORT_BANK_LIST_BIZ_TYPE = "supportBankList";
    private static final String SIGN_PARAMS_BIZ_TYPE = "signParams";
    private static final String SIGN_RESULT_BIZ_TYPE = "signResult";
    private static final String SYNC_SIGN_RESULT = "syncBindCardResult updated FAILED bindType:{},payChannel:{},orderNo:{}," +
            "thirdPartyMerchSerial:{}";
    private static final String BIND_TYPE_KEY = "bindType";
    private static final String PAY_CHANNEL_KEY = "payChannel";
    private static final String GET_SIGN_PARAMS_ERROR = "handle getSignParams error,uid:{},bizSerial:{}";
    private static final String GET_SIGN_RESULT_ERROR = "handle getSignResult error,uid:{},bizSerial:{}";
    private static final String GET_BANK_NAME_ERROR = "get bankName error,cardNo：{}，cardType:{}";
    private static final String NOT_FOUND_BIND_CARD_PAYMENT_TRANS = "绑卡记录不存在。orderNo:{}";
    private static final String UPDATE_BIND_CARD_PAYMENT_TRANS = "更新绑卡记录失败，orderNo:{}";

    /**
     * 获取支持的银行列表
     *
     * @param bindCardSupportBankListReq 查询支持银行列表的请求参数
     * @return BindCardSupportBankListResp    支持的银行列表响应
     */
    public BindCardSupportBankListResp getBindCardBankList(BindCardSupportBankListReq bindCardSupportBankListReq) {
        bindCardServiceFactory.checkSupportBindType(bindCardSupportBankListReq.getBindTypeList());
        bindCardServiceFactory.checkSupportPayChannel(bindCardSupportBankListReq.getPayChannel());
        Map<SignCardTypeEnum, BindCardSupportBanksBo> bindTypeBankListMap = Maps.newHashMap();
        for (SignCardTypeEnum bindType : bindCardSupportBankListReq.getBindTypeList()) {
            IBindCardService bindCardService = bindCardServiceFactory.getBindCardService(bindType);
            if (bindCardService == null) {
                continue;
            }
            BindCardSupportBanksBo bankListBo = bindCardService.getBindCardBankList(bindCardSupportBankListReq.getPayChannel(),
                    bindCardSupportBankListReq.getReqExtInfo());
            bindTypeBankListMap.put(bindType, bankListBo);
        }
        BindCardSupportBanksBo bankListResult = extractSupportBankList(bindTypeBankListMap, bindCardSupportBankListReq.getPayChannel());
        return modelMapper.map(bankListResult, BindCardSupportBankListResp.class);
    }

    /**
     * 提取每个绑卡类型在支付渠道的支持银行列表
     * <p>
     * hbCode映射说明：
     * 1.能获取到银行列表，返回hbCode：106000000
     * 2.未获取到银行列表，提取当前渠道任一个绑卡类型业务返回的code，进而通过字典映射出hbCode
     *
     * @param bindTypeBankListMap 每个绑卡类型在支付渠道的银行列表支持情况
     * @param payChannel          支付渠道
     * @return 支付渠道支持的银行列表
     */
    private BindCardSupportBanksBo extractSupportBankList(Map<SignCardTypeEnum, BindCardSupportBanksBo> bindTypeBankListMap, PayChannelEnum payChannel) {
        BindCardSupportBanksBo supportBankListResultBo = new BindCardSupportBanksBo();
        Iterator<Map.Entry<SignCardTypeEnum, BindCardSupportBanksBo>> iterator = bindTypeBankListMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<SignCardTypeEnum, BindCardSupportBanksBo> nextEntry = iterator.next();
            if (nextEntry.getValue() != null && CollectionUtils.isNotEmpty(nextEntry.getValue().getBindCardBankInfoList())) {
                supportBankListResultBo.addBankList(nextEntry.getValue().getBindCardBankInfoList());
                iterator.remove();
            }
        }
        if (CollectionUtils.isNotEmpty(supportBankListResultBo.getBindCardBankInfoList())) {
            supportBankListResultBo.removeDuplicate();
            supportBankListResultBo.setCode(BizResponseCodeEnum.BIZ_SUCCESS.getCode());
            supportBankListResultBo.setMessage(BizResponseCodeEnum.BIZ_SUCCESS.getMessage());
            supportBankListResultBo.setHbCode(NumberUtils.toInt(BizResponseCodeEnum.BIZ_SUCCESS.getCode()));
            return supportBankListResultBo;
        }

        for (Map.Entry<SignCardTypeEnum, BindCardSupportBanksBo> entry : bindTypeBankListMap.entrySet()) {
            DictCodeEnum dictCodeEnum = DictCodeEnum.getDictItemCode(entry.getKey().name(), payChannel, SUPPORT_BANK_LIST_BIZ_TYPE);
            if (entry.getValue() != null) {
                supportBankListResultBo.setCode(entry.getValue().getCode());
                supportBankListResultBo.setMessage(entry.getValue().getMessage());
                supportBankListResultBo.setHbCode(dictService.getHbCode(dictCodeEnum, supportBankListResultBo.getCode()));
                return supportBankListResultBo;
            } else {
                supportBankListResultBo.setCode(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getCode());
                supportBankListResultBo.setMessage(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getMessage());
                supportBankListResultBo.setHbCode(NumberUtils.toInt(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getCode()));
                return supportBankListResultBo;
            }

        }
        return supportBankListResultBo;
    }

    /**
     * 获取绑卡提交的交易参数
     *
     * @param bindCardParamsReq 申请绑卡的请求参数
     * @return BindCardParamsOutputBo   包含交易请求地址、入参等的提交参数
     */
    public BindCardParamsResp getAppSignParams(BindCardParamsReq bindCardParamsReq) {
        bindCardServiceFactory.checkSupportBindType(Lists.newArrayList(bindCardParamsReq.getBindType()));
        bindCardServiceFactory.checkSupportPayChannel(bindCardParamsReq.getPayChannel());
        BindCardParamsInputBo bindCardParamsInputBo = modelMapper.map(bindCardParamsReq, BindCardParamsInputBo.class);
        BindCardParamsOutputBo appSignParams;
        try {
            appSignParams = bindCardServiceFactory.getBindCardService(bindCardParamsReq.getBindType()).getAppSignParams(bindCardParamsReq.getPayChannel(),
                    bindCardParamsInputBo);
            if (appSignParams != null) {
                // 通过字典获取hbCode
                DictCodeEnum dictCodeEnum = DictCodeEnum.getDictItemCode(bindCardParamsReq.getBindType().name(),
                        bindCardParamsReq.getPayChannel(), SIGN_PARAMS_BIZ_TYPE);
                appSignParams.setHbCode(dictService.getHbCode(dictCodeEnum, appSignParams.getCode()));

                // 将申请绑卡结果保存DB
                updateAppSignParamResult(bindCardParamsReq.getPayChannel(), appSignParams);

                // 将申请绑卡结果包装成响应结果
                BindCardParamsResp bindCardParamsResp = modelMapper.map(appSignParams, BindCardParamsResp.class);
                if (appSignParams.getExtend() != null) {
                    bindCardParamsResp.setResExtInfo(JSON.parseObject(appSignParams.getExtend().toJSONString(),
                            new TypeReference<Map<String, Object>>() {
                            }));
                }
                return bindCardParamsResp;
            }
        } catch (Exception e) {
            log.warn(GET_SIGN_PARAMS_ERROR, bindCardParamsReq.getUid(), bindCardParamsReq.getBizSerial(), e);
        }
        appSignParams = new BindCardParamsOutputBo();
        appSignParams.setCode(BizResponseCodeEnum.INNER_OTHERS_ERROR.getCode());
        appSignParams.setMessage(BizResponseCodeEnum.INNER_OTHERS_ERROR.getMessage());
        appSignParams.setHbCode(NumberUtils.toInt(BizResponseCodeEnum.INNER_OTHERS_ERROR.getCode()));
        return modelMapper.map(appSignParams, BindCardParamsResp.class);
    }


    /**
     * 查询绑卡签约结果
     *
     * @param bindType   绑卡类型
     * @param payChannel 支付渠道
     * @param uid        用户uid
     * @param bizSerial  业务流水号
     * @return BindCardSignResultBo 绑卡签约结果
     */
    public BindCardSignResultBo getBindCardSignResult(SignCardTypeEnum bindType, PayChannelEnum payChannel, String uid, String bizSerial) {
        bindCardServiceFactory.checkSupportBindType(Lists.newArrayList(bindType));
        bindCardServiceFactory.checkSupportPayChannel(payChannel);
        BindCardSignResultBo bindCardSignResult;
        try {
            // 查询绑卡结果
            bindCardSignResult = bindCardServiceFactory.getBindCardService(bindType).getBindCardSignResult(payChannel, uid, bizSerial);
        } catch (Exception e) {
            log.warn(GET_SIGN_RESULT_ERROR, uid, bizSerial, e);
            bindCardSignResult = new BindCardSignResultBo();
            bindCardSignResult.setStatus(TransResultStatus.UNKNOWN.name());
            bindCardSignResult.setCode(BizResponseCodeEnum.INNER_OTHERS_ERROR.getCode());
            bindCardSignResult.setMessage(BizResponseCodeEnum.INNER_OTHERS_ERROR.getMessage());
            bindCardSignResult.setHbCode(NumberUtils.toInt(BizResponseCodeEnum.INNER_OTHERS_ERROR.getCode()));
            return bindCardSignResult;
        }

        // 根据字典获取hbCode
        DictCodeEnum dictCodeEnum = DictCodeEnum.getDictItemCode(bindType.name(),
                payChannel, SIGN_RESULT_BIZ_TYPE);
        bindCardSignResult.setHbCode(dictService.getHbCode(dictCodeEnum, bindCardSignResult.getCode()));

        // 更新绑卡结果到DB
        if (StringUtils.isNotBlank(bindCardSignResult.getOrderNo())
                && !TransResultStatus.UNKNOWN.name().equals(bindCardSignResult.getStatus())) {
            updateSignResult(bindCardSignResult.getOrderNo(), bindCardSignResult, payChannel);
        }
        return bindCardSignResult;
    }

    /**
     * 渠道方回调通知payment
     *
     * @param callBackRequest 支付网关转换后的请求参数
     * @return 回调通知对方的结果
     */
    public BindCardCallBackResponse bindCardCallBack(BindCardCallBackRequest callBackRequest) {
        SignCardTypeEnum bindType = callBackRequest.getExtend().getObject(BIND_TYPE_KEY, SignCardTypeEnum.class);
        PayChannelEnum payChannel = callBackRequest.getExtend().getObject(PAY_CHANNEL_KEY, PayChannelEnum.class);
        // 检查绑卡类型以及支付渠道是否支持
        bindCardServiceFactory.checkSupportBindType(Lists.newArrayList(bindType));
        bindCardServiceFactory.checkSupportPayChannel(payChannel);

        // 解析包装回调通知结果
        BindCardCallBackResponse bindCardCallBackResponse = bindCardServiceFactory.getBindCardService(bindType).bindCardCallBack(payChannel, callBackRequest);

        // 更新回调结果到DB
        updateSignResult(bindCardCallBackResponse.getOrderNo(), bindCardCallBackResponse.getBindCardSignResult(), payChannel);

        return bindCardCallBackResponse;
    }

    /**
     * 同步绑卡结果
     *
     * @param bindCardResultParam job请求参数
     */
    public void syncBindCardResult(SyncBindCardResultParam bindCardResultParam) {
        SignCardTypeEnum bindType = bindCardResultParam.getBindType();
        PayChannelEnum payChannel = bindCardResultParam.getPayChannel();
        bindCardServiceFactory.checkSupportBindType(Lists.newArrayList(bindType));
        bindCardServiceFactory.checkSupportPayChannel(payChannel);
        ThirdPartyChannel thirdPartyChannel = bindCardServiceFactory.getThirdPartyChannel(payChannel, 0);
        //	{"transType":"SIGN_CONTRACT","payChannel":"BAIDUFULLCARDPAY","bindType":"ONE_CLICK_BIND","limit":500,"delayMinutes":360}
        List<PaymentTransInfo> paymentTransInfoList =
                paymentTransService.getPaymentTransInfoList(bindCardResultParam.getTransType(), thirdPartyChannel,
                        Lists.newArrayList(TransResultStatus.UNKNOWN.name()), bindType.name(), bindCardResultParam.getLimit(),bindCardResultParam.getDelayMinutes());
        for (PaymentTransInfo paymentTransInfo : paymentTransInfoList) {
            if (paymentConfigs.getBindCardConfig().closeBindCardByTime(paymentTransInfo.getCreatedAt(), bindType, payChannel)) {
                BindCardSignResultBo bindCardSignResult = getBindCardSignResult(bindType, payChannel, paymentTransInfo.getUid(), paymentTransInfo.getBizSerial());
                if (TransResultStatus.UNKNOWN.name().equals(bindCardSignResult.getStatus())) {
                    paymentTransInfo.setResult(TransResultStatus.FAILED.name());
                    paymentTransInfo.setHbCode(NumberUtils.toInt(BizResponseCodeEnum.BIND_CARD_TIME_OUT_ERROR.getCode()));
                    paymentTransInfo.setThirdPartyCode(BizResponseCodeEnum.BIND_CARD_TIME_OUT_ERROR.getCode());
                    paymentTransInfo.setThirdPartyMessage(BizResponseCodeEnum.BIND_CARD_TIME_OUT_ERROR.getMessage());
                    try {
                        paymentTransService.updateBindCardResultByBizSerial(paymentTransInfo.getBizSerial(), thirdPartyChannel, paymentTransInfo);
                    } catch (Exception e) {
                        log.warn(UPDATE_BIND_CARD_PAYMENT_TRANS, paymentTransInfo.getOrderNo(), e);
                    }
                }
                log.info(SYNC_SIGN_RESULT,
                        bindType, payChannel, paymentTransInfo.getOrderNo(), paymentTransInfo.getThirdPartyMerchSerial());
            }
        }
    }

    /**
     * 将绑卡申请结果保存到DB
     *
     * @param payChannel          支付渠道
     * @param appSignParamsResult 绑卡申请结果
     */
    private void updateAppSignParamResult(PayChannelEnum payChannel, BindCardParamsOutputBo appSignParamsResult) {
        ThirdPartyChannel thirdPartyChannel = bindCardServiceFactory.getThirdPartyChannel(payChannel, 0);
        PaymentTransInfo paymentTransInfo = paymentTransService.getByOrderNo(appSignParamsResult.getOrderNo());
        if (paymentTransInfo == null) {
            log.warn(NOT_FOUND_BIND_CARD_PAYMENT_TRANS, appSignParamsResult.getOrderNo());
            return;
        }
        String result = TransResultStatus.SUCCESS.name().equals(appSignParamsResult.getSubmitStatus()) ?
                TransResultStatus.UNKNOWN.name() : appSignParamsResult.getSubmitStatus();
        if (StringUtils.isBlank(result)) {
            result = TransResultStatus.UNKNOWN.name();
        }
        paymentTransInfo.setResult(result);
        paymentTransInfo.setThirdPartyCode(appSignParamsResult.getCode());
        paymentTransInfo.setThirdPartyMessage(appSignParamsResult.getMessage());
        paymentTransInfo.setThirdPartySerial(appSignParamsResult.getThirdPartySerial());
        paymentTransInfo.setHbCode(appSignParamsResult.getHbCode());
        try {
            paymentTransService.updateBindCardResultByBizSerial(paymentTransInfo.getBizSerial(), thirdPartyChannel, paymentTransInfo);
        } catch (Exception e) {
            log.warn(UPDATE_BIND_CARD_PAYMENT_TRANS, paymentTransInfo.getOrderNo(), e);
        }
    }

    /**
     * 将查询到的绑卡结果更新到DB
     *
     * @param orderNo            订单号
     * @param bindCardSignResult 查询到的绑卡结果
     * @param payChannel         支付渠道
     */
    private void updateSignResult(String orderNo, BindCardSignResultBo bindCardSignResult, PayChannelEnum payChannel) {
        PaymentTransInfo paymentTransInfoFromDB = paymentTransService.getByOrderNo(orderNo);
        if (paymentTransInfoFromDB == null) {
            log.warn(NOT_FOUND_BIND_CARD_PAYMENT_TRANS, orderNo);
            return;
        }
        if (PayUtils.isFinalStatus(EnumUtils.getEnum(TransResultStatus.class, paymentTransInfoFromDB.getResult()))) {
            return;
        }
        bindCardSignResult.setOrderNo(paymentTransInfoFromDB.getOrderNo());
        if (Objects.equals(TransResultStatus.UNKNOWN.name(), bindCardSignResult.getStatus())) {
            return;
        }
        PaymentTransInfo paymentTransInfo2DB = modelMapper.map(paymentTransInfoFromDB, PaymentTransInfo.class);
        paymentTransInfo2DB.setHbCode(bindCardSignResult.getHbCode());
        paymentTransInfo2DB.setResult(bindCardSignResult.getStatus());
        paymentTransInfo2DB.setThirdPartyCode(bindCardSignResult.getCode());
        paymentTransInfo2DB.setThirdPartyMessage(bindCardSignResult.getMessage());
        paymentTransInfo2DB.setCardNo(bindCardSignResult.getCardNo());
        paymentTransInfo2DB.setMobile(bindCardSignResult.getMobile());
        PaymentTransInfo.Extend extend = paymentTransInfoFromDB.getExtend();
        extend.setCvv2(bindCardSignResult.getCvv2());
        extend.setValidDate(bindCardSignResult.getValidDate());

        CardBinBo cardBinBo = getCardInfo(bindCardSignResult.getCardNo(), bindCardSignResult.getCardType());
        if (cardBinBo != null) {
            bindCardSignResult.setBankName(cardBinBo.getBankName());
            PaymentTransInfo.TransLog extTransLog = extend.getTransLog();
            if (extTransLog == null) {
                extTransLog = new PaymentTransInfo.TransLog();
            }
            extTransLog.setBankInfo(JSON.toJSONString(cardBinBo));
            if (CardTypeEnum.DEBIT.name().equals(paymentTransInfoFromDB.getCardType())) {
                extend.setDebitCardNo(paymentTransInfoFromDB.getCardNo());
                extend.setDebitCardName(cardBinBo.getBankName());
            } else {
                extend.setCreditCardNo(paymentTransInfoFromDB.getCardNo());
                extend.setCreditCardName(cardBinBo.getBankName());
            }
        }

        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        signContractNoLog.setContractNo(bindCardSignResult.getContractNo());
        ThirdPartyChannel thirdPartyChannel = bindCardServiceFactory.getThirdPartyChannel(payChannel, 0);
        paymentTransInfo2DB.setExtend(extend);
        try {
            paymentTransService.updateBindCardResultByBizSerial(paymentTransInfoFromDB.getBizSerial(), thirdPartyChannel, paymentTransInfo2DB);
        } catch (Exception e) {
            log.warn(UPDATE_BIND_CARD_PAYMENT_TRANS, paymentTransInfoFromDB.getOrderNo(), e);
        }
    }

    /**
     * 查询银行名称
     *
     * @param cardNo   卡号
     * @param cardType 卡类型
     * @return 银行名称
     */
    private CardBinBo getCardInfo(String cardNo, String cardType) {
        if (StringUtils.isEmpty(cardNo)) {
            log.info("cardNo 为空，跳过查询客户中心 card 信息");
            return null;
        }

        CardTypeEnum cardTypeEnum =
                Enums.getIfPresent(CardTypeEnum.class, cardType).toJavaUtil().orElse(CardTypeEnum.DEBIT);
        try {
            return bankInfoService.getCardInfo(cardNo, cardTypeEnum, false, false);
        } catch (Throwable e) {
            log.warn(GET_BANK_NAME_ERROR, cardNo, cardType);
        }
        return null;
    }
}
