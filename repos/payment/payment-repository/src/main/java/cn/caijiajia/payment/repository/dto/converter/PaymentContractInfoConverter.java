package cn.caijiajia.payment.repository.dto.converter;

import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yude
 */
@Slf4j
@Component
public class PaymentContractInfoConverter {

    private final PaymentContractInfoMapping mapping = PaymentContractInfoMapping.INSTANCE;


    /**
     * 转换为PaymentContractInfo列表
     *
     * @param paymentTransInfos 列表
     * @return PaymentContractInfo列表
     */
    public List<PaymentContractInfo> convertToPaymentContractInfoList(List<PaymentTransInfo> paymentTransInfos) {
        return paymentTransInfos.stream().map(this::convertToPaymentContractInfo).collect(Collectors.toList());
    }

    /**
     * 转换为签约信息
     *
     * @param paymentTransInfo 支付对象
     * @return 签约信息输出对象
     */
    public PaymentContractInfo convertToPaymentContractInfo(PaymentTransInfo paymentTransInfo) {
        PaymentContractInfo paymentContractInfo = mapping.convertPaymentContractInfo(paymentTransInfo);
        PaymentTransInfo.Extend extend = paymentTransInfo.getExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        // 部分拓展字段中的数据需要特殊处理
        if (ObjectUtil.isEmpty(signContractNoLog)) {
            log.warn("拓展信息为空，具体参数为：{}", JSON.toJSONString(paymentTransInfo));
            throw new RuntimeException("拓展信息为空");
        }
        paymentContractInfo.setContractNo(signContractNoLog.getContractNo());
        paymentContractInfo.setSource(signContractNoLog.getShareFund());
        paymentContractInfo.setNeedResignFlag(signContractNoLog.getNeedReSignFlag() == null ? Boolean.FALSE.toString() : signContractNoLog.getNeedReSignFlag().toString());
        paymentContractInfo.setSilentSignFlag(signContractNoLog.getSilentSignFlag() == null ? Boolean.FALSE.toString() : signContractNoLog.getSilentSignFlag().toString());
        // 拓展字段
        PaymentContractInfo.Extend contractExtend = getContractExtend(paymentTransInfo, signContractNoLog);
        paymentContractInfo.setExtend(JSON.toJSONString(contractExtend));
        return paymentContractInfo;
    }


    /**
     * 获取合同信息拓展字段
     *
     * @param paymentTransInfo
     * @param signContractNoLog
     * @return
     */
    private PaymentContractInfo.Extend getContractExtend(PaymentTransInfo paymentTransInfo, PaymentTransInfo.SignContractNoLog signContractNoLog) {
        PaymentContractInfo.Extend contractExtend = new PaymentContractInfo.Extend();
        contractExtend.setOrderNo(paymentTransInfo.getOrderNo());
        contractExtend.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        contractExtend.setThirdPartyMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        contractExtend.setChannelUserId(signContractNoLog.getChannelUserId());
        contractExtend.setExtend(signContractNoLog.getExtend());
        contractExtend.setSingContractProtocolInfoList(signContractNoLog.getSingContractProtocolInfoList());
        return contractExtend;
    }

    /**
     * 转换为PaymentTransInfo
     *
     * @param paymentContractInfo paymentContractInfo
     * @return  PaymentTransInfo
     */
    public PaymentTransInfo covertToPaymentTransInfo(PaymentContractInfo paymentContractInfo) {
        PaymentTransInfo paymentTransInfo = mapping.covertToPaymentTransInfo(paymentContractInfo);
        PaymentTransInfo.Extend extend= new PaymentTransInfo.Extend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        // 协议号
        signContractNoLog.setContractNo(paymentContractInfo.getContractNo());
        // 共享方
        signContractNoLog.setShareFund(paymentContractInfo.getSource());
        // 重新签约标识
        signContractNoLog.setNeedReSignFlag(Boolean.valueOf(paymentContractInfo.getNeedResignFlag()));
        // 静默签约标识
        signContractNoLog.setSilentSignFlag(Boolean.valueOf(paymentContractInfo.getSilentSignFlag()));
        PaymentContractInfo.Extend contractExtend = JSON.parseObject(paymentContractInfo.getExtend(), PaymentContractInfo.Extend.class);
        if(contractExtend != null) {
            // 渠道用户id 连连支付
            signContractNoLog.setChannelUserId(contractExtend.getChannelUserId());
            signContractNoLog.setExtend(contractExtend.getExtend());
            // 挂载协议信息
            signContractNoLog.setSingContractProtocolInfoList(contractExtend.getSingContractProtocolInfoList());
            paymentTransInfo.setThirdPartyMerchSerial(contractExtend.getThirdPartyMerchSerial());
            paymentTransInfo.setOrderNo(contractExtend.getOrderNo());
            paymentTransInfo.setThirdPartySerial(contractExtend.getThirdPartySerial());
        }
        extend.setSignContractNoLog(signContractNoLog);
        paymentTransInfo.setExtend(extend);
        return paymentTransInfo;
    }



    /**
     * 转换为PaymentTrans
     *
     * @param paymentContractInfo paymentContractInfo
     * @return  转换为PaymentTrans
     */
    public PaymentTrans covertToPaymentTrans(PaymentContractInfo paymentContractInfo) {
        PaymentTrans paymentTrans = mapping.covertToPaymentTrans(paymentContractInfo);
        PaymentTransInfo.Extend extend= new PaymentTransInfo.Extend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        // 协议号
        signContractNoLog.setContractNo(paymentContractInfo.getContractNo());
        // 共享方
        signContractNoLog.setShareFund(paymentContractInfo.getSource());
        // 重新签约标识
        signContractNoLog.setNeedReSignFlag(Boolean.valueOf(paymentContractInfo.getNeedResignFlag()));
        // 静默签约标识
        signContractNoLog.setSilentSignFlag(Boolean.valueOf(paymentContractInfo.getSilentSignFlag()));
        PaymentContractInfo.Extend contractExtend = JSON.parseObject(paymentContractInfo.getExtend(), PaymentContractInfo.Extend.class);
        if(contractExtend != null) {
            // 渠道用户id 连连支付
            signContractNoLog.setChannelUserId(contractExtend.getChannelUserId());
            signContractNoLog.setExtend(contractExtend.getExtend());
            // 挂载协议信息
            signContractNoLog.setSingContractProtocolInfoList(contractExtend.getSingContractProtocolInfoList());
            paymentTrans.setThirdPartyMerchSerial(contractExtend.getThirdPartyMerchSerial());
            paymentTrans.setOrderNo(contractExtend.getOrderNo());
            paymentTrans.setThirdPartySerial(contractExtend.getThirdPartySerial());
        }
        extend.setSignContractNoLog(signContractNoLog);
        paymentTrans.setExtend(JSON.toJSONString(extend));
        return paymentTrans;
    }



    /**
     * 转换为PaymentTrans
     *
     * @param paymentTrans paymentContractInfo
     * @return  转换为PaymentTrans
     */
    public  PaymentTransInfo covertToPaymentTransInfo(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransInfo = mapping.covertToPaymentTransInfo(paymentTrans);
        paymentTransInfo.setExtend(JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class));
        return paymentTransInfo;
    }



}
