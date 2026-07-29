package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.bo.RefundPaymentExtendBO;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.RefundChannelEnum;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.constant.RefundAccountTypeEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayeeAccountTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RefundPayService {
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private Configs configs;
    @Autowired
    private RefundBankEnterprisesService refundBankEnterprisesService;


    public RefundPaymentBo pay(RefundPayment payment,Refund refund) {
        Checker.checkArgument(payment.getStatus().equals(PayTradeHandleStatus.INIT.name()), "支付订单状态必须为INIT " + payment.getRefundPaymentNo());
        payment.setStatus(PayTradeHandleStatus.PROCESSING.name());
        List<String> reasonTypes = Lists.newArrayList(RefundChargeUpFirstReasonType.REFUND_COMPENSATION.name(),
                                                    RefundChargeUpFirstReasonType.REFUND_REMITTANCE.name(),
                                                    RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE.name());
        String uid = "000000";
        if (reasonTypes.contains(refund.getRefundFirstReason())){
            RefundCompensationOrderLog refundCompensationOrderLog = refundRepository.getRefundCompensationOrderLog(payment.getRefundNo(), payment.getOrderNo());
            uid = refundCompensationOrderLog.getUid();
        }
        //防止并发重复支付
        int result = refundRepository.savePaymentResult(payment, PayTradeHandleStatus.INIT);
        Checker.checkArgument(result > 0, "更新支付订单状态失败" + payment.getRefundPaymentNo());
        RefundPaymentBo paymentBo = new RefundPaymentBo();
        BeanCopyUtil.copy(payment, paymentBo);
        try {
            log.info("payment refund pay start {}", payment.getRefundNo());
            MerchPayFormReq merchPayFormReq = buildMerchantPayFormReq(reasonTypes, refund, uid, payment, configs.getRefundBizCodeMap());
            MerchPayResultResp resp = paymentFeignClient.merchPayV2(merchPayFormReq);
            log.info("payment refund pay end {}", JSON.toJSONString(resp));
            convertResult(paymentBo, resp);
        } catch (Exception ex) {
            paymentBo.setStatus(PayTradeHandleStatus.PROCESSING.name());
            paymentBo.setPaymentTime(new Date());
            paymentBo.setPaymentCoreOrderNo(payment.getRefundPaymentNo());
            paymentBo.setPaymentOrderNo(payment.getRefundPaymentNo());
            log.warn("Invoke payment client error ", ex);
        }
        return paymentBo;
    }

    /**
     * payment退款请求
     *
     * @param reasonTypes reasonTypes
     * @param refund refund
     * @param uid uid
     * @param payment payment
     * @param bizCodeMap bizCodeMap
     * @return req
     */
    private MerchPayFormReq buildMerchantPayFormReq(List<String> reasonTypes, Refund refund, String uid, RefundPayment payment, Map<String, String> bizCodeMap){
        MerchPayFormReq merchPayFormReq = buildBaseMerchantPayFormReq(uid, payment);
        List<RefundBankEnterprises> bankEnterprises = refundBankEnterprisesService.selectInfoByExample(refund.getRefundNo(), payment.getRefundPaymentNo());
        if(CollectionUtils.isNotEmpty(bankEnterprises)) {
            boolean yqPayFlag = bankEnterprises.stream().allMatch(bank-> RefundChannelEnum.BANKS_ENTERPRISES.name().equals(bank.getRefundChannel()));
            if(yqPayFlag) {
                merchPayFormReq.setPayeeAccountTypeEnum(PayeeAccountTypeEnum.EXTERNAL);
                //银企付方账户需要传付方账户
                merchPayFormReq.setPayAccnbr(payment.getPayerAccount());
                //收款方开户行,开户支行
                merchPayFormReq.setPayeeBankName(payment.getBank());
                if (RefundAccountTypeEnum.PUBLIC.name().equals(payment.getPayeeAccountType())){
                    merchPayFormReq.setBizCode(bizCodeMap.get(Constants.BIZ_CODE_EULER_C));
                    merchPayFormReq.setAccountType(AccountTypeEnum.TO_C);
                } else {
                    merchPayFormReq.setBizCode(bizCodeMap.get(Constants.BIZ_CODE_EULER_P));
                    merchPayFormReq.setAccountType(AccountTypeEnum.TO_P);
                }
            } else {
                getAccountType(merchPayFormReq, payment.getPayeeAccountType(), payment.getBank());
                merchPayFormReq.setBizCode(bizCodeMap.get(Constants.REFUND_YC));
            }
        } else {
            getAccountType(merchPayFormReq, payment.getPayeeAccountType(), payment.getBank());
            merchPayFormReq.setBizCode(reasonTypes.contains(refund.getRefundFirstReason())?bizCodeMap.get(Constants.BIZ_CODE_COMPENSATION_REFUND):bizCodeMap.get(Constants.BIZ_CODE_REFUND));
        }
        return merchPayFormReq;
    }

    private void getAccountType(MerchPayFormReq merchPayFormReq, String accountType, String bank) {
        if (RefundAccountTypeEnum.PUBLIC.name().equals(accountType)) {
            merchPayFormReq.setAccountType(AccountTypeEnum.TO_C);
            merchPayFormReq.setPayeeBankName(bank);
        } else {
            merchPayFormReq.setAccountType(AccountTypeEnum.TO_P);
        }
    }

    /**
     * 构建退款请求基础参数
     *
     * @param uid uid
     * @param payment payment
     * @return req
     */
    public MerchPayFormReq buildBaseMerchantPayFormReq(String uid, RefundPayment payment) {
        MerchPayFormReq merchPayFormReq = new MerchPayFormReq();
        merchPayFormReq.setUid(uid);
        merchPayFormReq.setName(payment.getPayeeName());
        merchPayFormReq.setRemark(payment.getComment());
        merchPayFormReq.setLargeAmount(Long.valueOf(payment.getAmount()));
        merchPayFormReq.setBizSerial(payment.getRefundPaymentNo());
        merchPayFormReq.setCardNo(payment.getPayeeAccount());
        merchPayFormReq.setCardType(CardTypeEnum.DEBIT);
        merchPayFormReq.setTransactionChannelSource(Constants.APP);
        String collaborativeEntity = getCollaborativeEntity(payment.getExtent());
        merchPayFormReq.setCollaborativeEntity(collaborativeEntity);
        return merchPayFormReq;
    }

    private String getCollaborativeEntity(String extent) {
        return Optional.ofNullable(extent).map(e -> JSON.parseObject(e, RefundPaymentExtendBO.class)).map(RefundPaymentExtendBO::getCollaborativeEntity).orElse(null);
    }

    public RefundPaymentBo queryResult(RefundPayment payment) {
        RefundPaymentBo paymentBo = new RefundPaymentBo();
        BeanCopyUtil.copy(payment, paymentBo);
        SearchLogForm req = new SearchLogForm();
        req.setBizSerial(payment.getRefundPaymentNo());
        req.setTransType(TransType.MERCH_PAY);
        try {
            TransLogResp resp = paymentFeignClient.searchLogV2(req);
            convertResult(paymentBo, resp);
        }catch (Exception ex){
            log.warn("Invoke payment client error ", ex);
        }
        return paymentBo;
    }

    public RefundPayment queryChannleInfo(RefundPayment payment) {
        log.info("Query payment {}", payment.getPaymentOrderNo());
        if (StringUtils.isBlank(payment.getPaymentOrderNo())) {
            return payment;
        }
        PaymentResultResp paymentResult = paymentFeignClient.getPaymentResult(payment.getRefundPaymentNo());
        log.info("Query payment result {}", paymentResult);
        if (paymentResult != null) {
            if (CollectionUtils.size(paymentResult.getChannels()) > 0) {
                payment.setPaymentChannel(paymentResult.getChannels().get(0));
            }
            payment.setChannelNo(paymentResult.getMerchSerial());
        }
        return payment;
    }

    private String convertStatus(String status){
        if (TransResultStatus.SUCCESS.name().equals(status)){
            return PayTradeHandleStatus.SUCCESS.name();
        }else if(TransResultStatus.FAILED.name().equals(status)){
            return PayTradeHandleStatus.FAILURE.name();
        }else {
            return PayTradeHandleStatus.PROCESSING.name();
        }
    }

    private RefundPaymentBo convertResult(RefundPaymentBo paymentBo, MerchPayResultResp resp){
        if (resp == null){
            return paymentBo;
        }
        paymentBo.setStatus(convertStatus(resp.getTransResultStatus()));
        paymentBo.setMessage(resp.getMessage());
        paymentBo.setCode(resp.getPayChannelRespCode());
        paymentBo.setPaymentTime(new Date());
        paymentBo.setPaymentCoreOrderNo(resp.getBizSerial());
        paymentBo.setPaymentOrderNo(resp.getBizSerial());
        if (Objects.nonNull(resp.getExtend())) {
            paymentBo.setTradeAt(resp.getExtend().getDate("transChannelFinalTime"));
        }
        return paymentBo;
    }

    private void convertResult(RefundPaymentBo paymentBo, TransLogResp resp){
        if (resp == null){
            return;
        }
        paymentBo.setStatus(convertStatus(resp.getResult()));
        paymentBo.setMessage(resp.getMessage());
        paymentBo.setCode(resp.getPayChannelRespCode());
        paymentBo.setPaymentTime(new Date());
        paymentBo.setPaymentCoreOrderNo(resp.getBizSerial());
        paymentBo.setPaymentOrderNo(resp.getBizSerial());
        if (Objects.nonNull(resp.getExtend())) {
            paymentBo.setTradeAt(resp.getExtend().getDate("transChannelFinalTime"));
        }
    }

}
