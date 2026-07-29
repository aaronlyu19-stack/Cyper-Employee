/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.service.dao;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.LimitSearchTransTypeApi;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoReq;
import cn.caijiajia.payment.common.req.account.GetCmbcTransInfoResp;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelAccountInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelAccountInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.PayChannelMerchIdInfoCacheBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.validation.ValidationLog;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.cache.MerchPayCacheService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp.AccountTansInfoResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp.AccountTansInfoRespInfo;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp.AccountTansInfoRespNtqtsinfz;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.StreamUtils;

/**
 * @author gogogo
 */
@Slf4j
@Service
public class AccountService {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    private static final String GET_CMBC_PAY_TRANS_INFO_BIZCODE = "EULER_GET_TRANS_INFO";

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IBizCodeService bizCodeService;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private MerchPayCacheService merchPayCacheService;

    /**
     * 交易流水信息查询
     *
     * @return
     */
    public String getPaymentTransserial(String transSerial) {
        //定义返回值
        String resultList = "";
        //解析JSON参数为交易流水实体
        List<String> serialList = JSON.parseArray(transSerial, String.class);
        if (serialList != null && serialList.size() > 0) {
            //定义检索参数实体
            TransLogExample example = new TransLogExample();
            //设置检索参数.交易流水号集合
            TransLogExample.Criteria criteria = example.createCriteria();
            criteria.andBizSerialIn(serialList);
            // 限制交易类型
            List<String> transType = configs.getApiSupportSearchTransType().get(LimitSearchTransTypeApi.API_GET_PAYMENT_TRANSSERIAL);
            if (!CollectionUtils.isEmpty(transType)) {
                criteria.andTransTypeIn(transType);
            }

            //根据页面检索条件抽取交易流水信息
            List<TransLog> transLogList = transLogMapper.selectByExample(example);
            //解析检索结果为JSON
            resultList = JSONArray.toJSONString(transLogList);
        }
        //返回检索件数
        return resultList;
    }

    /**
     * 根据uid获得validationinfo
     *
     * @return
     */
    public String getValidationInfo(String uid) {
        //定义返回结果
        String resultList;
        List<PaymentTransInfo> paymentTransInfoList = paymentTransRepository.getValidationLogByUid(uid);

        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            resultList = null;
        } else {
            List<ValidationLog> validationLogs = convertPaymentValidationLog(paymentTransInfoList);
            resultList = JSONArray.toJSONString(validationLogs);
        }

        //返回检索结果
        return resultList;
    }

    private List<ValidationLog> convertPaymentValidationLog(List<PaymentTransInfo> paymentTransInfoList) {
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return Lists.newArrayList();
        }

        return paymentTransInfoList.stream()
                .map(paymentTransInfo -> {
                    ValidationLog validationLog = new ValidationLog();
                    validationLog.setCardNo(paymentTransInfo.getCardNo());
                    validationLog.setCardType(paymentTransInfo.getCardType());
                    PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
                    validationLog.setBankName(extend.getDebitCardName());
                    validationLog.setMobile(paymentTransInfo.getMobile());
                    validationLog.setThirdPartyChannel(paymentTransInfo.getThirdPartyChannel());
                    JSONObject thirdPartyResult = new JSONObject();
                    thirdPartyResult.put("message", paymentTransInfo.getThirdPartyMessage());
                    validationLog.setThirdPartyResult(thirdPartyResult.toJSONString());
                    if (PayUtils.isUnknownStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()))) {
                        validationLog.setStatus(TransResultStatus.UNKNOWN.name());
                    } else {
                        validationLog.setStatus(paymentTransInfo.getResult());
                    }
                    validationLog.setCreatedAt(paymentTransInfo.getCreatedAt());

                    return validationLog;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据uid获得transInfo
     *
     * @return
     */
    public String getTransInfo(String uid) {
        //定义返回结果
        String resultList = "";
        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(uid);
        // 添加交易类型限制
        List<String> transType = configs.getApiSupportSearchTransType().get(LimitSearchTransTypeApi.API_GET_TRANS_INFO);
        if (!CollectionUtils.isEmpty(transType)) {
            criteria.andTransTypeIn(transType);
        }

        List<TransLog> translogInfo = transLogMapper.selectByExample(example);

        if (translogInfo != null && translogInfo.size() > 0) {
            resultList = JSONArray.toJSONString(translogInfo);
        }else {
            resultList = null;
        }
        //返回检索结果
        return resultList;
    }

    /**
     * cmbc 查询账户交易信息
     * @param getCmbcTransInfoReq
     * @return
     */
    public GetCmbcTransInfoResp getCmbcPayTransInfo(GetCmbcTransInfoReq getCmbcTransInfoReq) {

        if (!configs.getPaymentCMBCPayInfo().containsKey(GET_CMBC_PAY_TRANS_INFO_BIZCODE)) {
            throw new CjjServerException(500, "配置信息缺失");
        }

        JSONObject reqParam = new JSONObject();
        reqParam.put("getCmbcTransInfoReq", getCmbcTransInfoReq);
        PaymentCMBCPayInfoVo paymentCMBCPayConfig = configs.getPaymentCMBCPayInfo().get(GET_CMBC_PAY_TRANS_INFO_BIZCODE);
        reqParam.put("cmbcPayInfoConfig", paymentCMBCPayConfig);

        AccountTansInfoResp accountTansInfoResp;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.GET_CMBCYZLPAY_TRANS_INFO, getCmbcTransInfoReq.getAccnbr())) {
            // cmbc 云直连查询交易信息

            reqParam.put("breakPointInfoReq", getCmbcTransInfoReq.getBreakPointInfoReq());
            reqParam.put("subBreakPointInfoReqList", getCmbcTransInfoReq.getSubBreakPointInfoReqList());

            // 商户号信息
            MerchantIdInfo merchIdInfo = getCmbcYzlQueryMerchIdInfo("QUERY", BizTypeEnum.WITHHOLD);
            reqParam.put("merchInfo", merchIdInfo);

            MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(ThirdPartyChannel.CMBCYZLPAY, ThirdPartyChannel.CMBCYZLPAY, MerchPayRealChannelStepEnum.GET_ACCOUNT_TRANS_INFO);
            BaseGateWayRequest baseGateWayRequest = BaseGateWayRequest.builder()
                    .appId(payGwConfig.getAppId())
                    .interfaceId(payGwConfig.getInterfaceId())
                    .reqJsonStr(JSONObject.toJSONString(reqParam))
                    .build();
            accountTansInfoResp = payGatewayAdaptor.sendMsgV2(baseGateWayRequest, AccountTansInfoResp.class);
        } else {
            accountTansInfoResp = payGatewayAdaptor.sendMsg(ThirdPartyChannel.CMBCPAY.name(), BizTypeEnumV2.CMBC_PAY_GET_TRANS_INFO, JSONObject.toJSONString(reqParam), AccountTansInfoResp.class);
        }

        GetCmbcTransInfoResp getCmbcTransInfoResp = new GetCmbcTransInfoResp();
        if (Objects.isNull(accountTansInfoResp)) {
            return getCmbcTransInfoResp;
        }

        BeanUtils.copyProperties(accountTansInfoResp, getCmbcTransInfoResp);
        if (accountTansInfoResp.getInfo() != null) {
            AccountTansInfoRespInfo sourceInfo = accountTansInfoResp.getInfo();
            GetCmbcTransInfoResp.AccountTansInfoRespInfo info = new GetCmbcTransInfoResp.AccountTansInfoRespInfo();
            info.setDateType(sourceInfo.getDateType());
            info.setFunName(sourceInfo.getFunName());
            info.setRetCode(sourceInfo.getRetCode());
            info.setRetMsg(sourceInfo.getRetMsg());
            getCmbcTransInfoResp.setInfo(info);
        }

        List<AccountTansInfoRespNtqtsinfz> ntstllstzList = accountTansInfoResp.getNtstllstzList();
        if (!CollectionUtils.isEmpty(ntstllstzList)) {
            List<GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz> respAccountNtqtsinfzList = ntstllstzList.stream()
                    .map(ntstllstzBo -> {
                        GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz accountTansInfoRespNtqtsinfz = new GetCmbcTransInfoResp.AccountTansInfoRespNtqtsinfz();
                        BeanUtils.copyProperties(ntstllstzBo, accountTansInfoRespNtqtsinfz);
                        return accountTansInfoRespNtqtsinfz;
                    })
                    .collect(Collectors.toList());
            getCmbcTransInfoResp.setNtstllstzList(respAccountNtqtsinfzList);
        }

        return getCmbcTransInfoResp;
    }

    /**
     * cmbc 查询账户交易信息
     * @param getPayChannelAccountInfoInput
     * @return
     */
    public GetPayChannelAccountInfoOutput getPayChannelAccountInfo(GetPayChannelAccountInfoInput getPayChannelAccountInfoInput) {

        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4BizCodeBizType(getPayChannelAccountInfoInput.getBizCode(), BizTypeEnum.MERCH_PAY);
        if (CollectionUtils.isEmpty(bizCodeConfigList)) {
            return null;
        }

        List<PayChannelMerchIdInfoCacheBo> payChannelMerchIdInfoCacheBoList = bizCodeConfigList.stream()
                .map(bizCodeConfig -> {
                    PayChannelEnum payChannelEnum = bizCodeConfig.getPayChannel();
                    String merchantId = bizCodeConfig.getMerchantId();

                    MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(ThirdPartyChannel.valueOf(payChannelEnum.name()), ThirdPartyChannel.valueOf(payChannelEnum.name()), MerchPayRealChannelStepEnum.QUERY_ACCOUNT_BALANCE);
                    if (Objects.isNull(payGwConfig)) {
                        return null;
                    }

                    PayChannelMerchIdInfoCacheBo payChannelMerchIdInfoCacheBo = merchPayCacheService.getChannelAccountInfo(payChannelEnum, merchantId);

                    return payChannelMerchIdInfoCacheBo;
                })
                .filter(payChannelMerchIdInfoCacheBo -> !Objects.isNull(payChannelMerchIdInfoCacheBo))
                .filter(StreamUtils.distinctByKey(e -> StringUtils.join(e.getPayChannelEnum(), e.getMerchId())))
                .collect(Collectors.toList());

        GetPayChannelAccountInfoOutput getPayChannelAccountInfoOutput = GetPayChannelAccountInfoOutput.builder()
                .payChannelMerchIdInfoCacheBoList(payChannelMerchIdInfoCacheBoList)
                .build();
        return getPayChannelAccountInfoOutput;
    }

    /**
     * TransConfigInfoBo 构建
     *
     * @param bizCode
     * @param bizTypeEnum
     * @return
     */
    private MerchantIdInfo getCmbcYzlQueryMerchIdInfo(String bizCode, BizTypeEnum bizTypeEnum) {
        // bizCode 配置信息
        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4BizCodeBizType(bizCode, bizTypeEnum);
        BizCodeConfig bizCodeConfigCmbcYzlPay = bizCodeConfigList.stream()
                .filter(bizCodeConfig -> PayChannelEnum.CMBCYZLPAY.equals(bizCodeConfig.getPayChannel()))
                .findFirst()
                .get();

        // 商户号配置信息
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(PayChannelEnum.CMBCYZLPAY, bizCodeConfigCmbcYzlPay.getMerchantId());

        return merchantIdInfo;
    }
}
