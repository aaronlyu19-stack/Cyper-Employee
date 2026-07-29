package cn.caijiajia.payment.service.refund.impl;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.req.RefundReq;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 退款服务实现类
 *
 * @author yude
 * @date 2025-12-18
 */
@Slf4j
@Service
public class RefundServiceImpl implements IRefundService {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PaymentTransService paymentTransService;
    @Autowired
    private PaymentConfigs paymentConfigs;

    private static final String REDIS_KEY_REFUND_LOCK = "lock:refund";
    private static final String REDIS_KEY_SPLITTER = ":";
    private static final String SERIAL_REFUND_PRE = "RE_";

    /**
     * 同方退款
     *
     * @param refundReq 退款请求参数
     * @return 退款结果
     */
    @Override
    public MerchPayResultResp refund(RefundReq refundReq) {
        // 1. 幂等性检查
        checkIdempotent(refundReq.getBizSerial());

        // 2. 查询并验证原始交易
        PaymentTrans originTrans = getOriginTransaction(refundReq.getOriginBizSerial());

        // 3. 判断退款类型并处理
        if (shouldRefundToMerchPay(originTrans, refundReq)) {
            return processRefundToMerchPay(refundReq);
        }

        // 4. 原路退款
        return processOriginalRefund(originTrans, refundReq);
    }

    /**
     * 检查幂等性
     *
     * @param bizSerial 业务流水号
     */
    private void checkIdempotent(String bizSerial) {
        PaymentTrans existing = paymentTransRepository.getByBizSerial(
            bizSerial, TransType.MERCH_PAY
        ).orElse(null);

        if (existing != null) {
            throw new CjjClientException(
                ErrorRspCodeEnum.DUPLICATE_BIZSERIAL_ERROR.getCode(),
                ErrorRspCodeEnum.DUPLICATE_BIZSERIAL_ERROR.getMsg()
            );
        }
    }

    /**
     * 获取原始交易
     *
     * @param originBizSerial 原始业务流水号
     * @return 原始交易，可能为 null
     */
    private PaymentTrans getOriginTransaction(String originBizSerial) {
        return paymentTransRepository.getByBizSerial(
            originBizSerial, TransType.USER_PAY
        ).orElse(null);
    }

    /**
     * 判断是否需要退转付
     *
     * @param originTrans 原始交易
     * @param refundReq   退款请求
     * @return true 表示需要退转付，false 表示原路退款
     */
    private boolean shouldRefundToMerchPay(PaymentTrans originTrans, RefundReq refundReq) {
        // 免卡渠道（支付宝、微信等），直接原路退款
        if (originTrans != null) {
            List<String> noCardChannelList = paymentConfigs.getNoCardChannelList();
            if (noCardChannelList.contains(originTrans.getThirdPartyChannel())) {
                return false;
            }
        }

        // 非免卡渠道，cardNo 不能为空
        if (StringUtils.isBlank(refundReq.getCardNo())) {
            throw new CjjClientException(ErrorRspCodeEnum.REFUND_CARD_NO_REQUIRED.getCode(), ErrorRspCodeEnum.REFUND_CARD_NO_REQUIRED.getMsg());
        }

        // 无原始交易 或 卡号不一致 → 退转付
        return originTrans == null || !StringUtils.equals(refundReq.getCardNo(), originTrans.getCardNo());
    }

    /**
     * 处理退转付
     *
     * @param refundReq 退款请求
     * @return 退款结果
     */
    private MerchPayResultResp processRefundToMerchPay(RefundReq refundReq) {
        log.info("未找到正向交易或卡号不匹配，执行退转付。bizSerial: {}, originBizSerial: {}",
            refundReq.getBizSerial(), refundReq.getOriginBizSerial());

        MerchPayForm merchPayForm = assembleMerchPayForm(null, refundReq);
        TransResult transResult = paymentTransService.merchPay(merchPayForm);
        return getRespFromTransResult(transResult, merchPayForm);
    }

    /**
     * 处理原路退款
     *
     * @param originTrans 原始交易
     * @param refundReq 退款请求
     * @return 退款结果
     */
    private MerchPayResultResp processOriginalRefund(PaymentTrans originTrans, RefundReq refundReq) {
        return doRefund(originTrans, refundReq);
    }

    /**
     * 组装商户代付参数
     *
     * @param paymentTrans 正向交易
     * @param refundReq    退款请求参数
     * @return 商户代付参数
     */
    private MerchPayForm assembleMerchPayForm(PaymentTrans paymentTrans, RefundReq refundReq) {
        MerchPayForm merchPayForm = new MerchPayForm();

        merchPayForm.setUid(refundReq.getUid());
        merchPayForm.setName(refundReq.getName());
        merchPayForm.setNeedApproval(Boolean.FALSE);
        merchPayForm.setBizCode(refundReq.getBizCode());
        merchPayForm.setCardType(CardTypeEnum.DEBIT);
        merchPayForm.setCardNo(refundReq.getCardNo());
        merchPayForm.setCurrency(CurrencyEnum.CNY);
        merchPayForm.setTransactionChannelSource(refundReq.getTransactionChannelSource());
        merchPayForm.setPayToolEnum(PayToolEnum.DEBIT_CARD);
        merchPayForm.setBizSerial(refundReq.getBizSerial());
        merchPayForm.setLargeAmount(refundReq.getAmount());
        merchPayForm.setAccountType(AccountTypeEnum.TO_P);
        merchPayForm.setRemark(refundReq.getRemark());
        // 如果是退款交易 添加标识
        if (paymentTrans != null) {
            merchPayForm.setPayChannel(paymentTrans.getThirdPartyChannel());
            merchPayForm.setTransType(TransType.REFUND);
            merchPayForm.setOriginalMerchId(paymentTrans.getThirdPartyMerchId());
            merchPayForm.setOriginalChannel(paymentTrans.getThirdPartyChannel());
            merchPayForm.setOriginalTransDate(paymentTrans.getThirdPartyMerchDay());
            merchPayForm.setOriginalMerchSerial(paymentTrans.getThirdPartyMerchSerial());
            merchPayForm.setOriginalCardNo(paymentTrans.getCardNo());
        }
        return merchPayForm;
    }

    /**
     * 正向交易参数校验
     * 目前校验
     *
     * @param paymentTrans 正向交易
     */
    private MerchPayResultResp doRefund(PaymentTrans paymentTrans, RefundReq refundReq) {
        // 正向交易非成功态
        if (!TransResultStatus.SUCCESS.name().equals(paymentTrans.getResult())) {
            throw new CjjClientException(ErrorRspCodeEnum.PAYMENT_ORIGIN_TRANS_NOT_SUCCESS.getCode(), ErrorRspCodeEnum.PAYMENT_ORIGIN_TRANS_NOT_SUCCESS.getMsg());
        }

        String lockKey = getRedisKeyFromOriginBizSerial(refundReq.getOriginBizSerial());
        try {
            distributedLock.lock(lockKey);
            // 通过正向流水的流水号获取之前的退款交易
            List<PaymentTransInfo> refundTransList = paymentTransRepository.getRefundTransList(refundReq.getUid(), TransType.MERCH_PAY, paymentTrans.getThirdPartyMerchSerial());
            long merchPayAmtSum = 0L;
            if (!CollectionUtils.isEmpty(refundTransList)) {
                merchPayAmtSum = refundTransList.stream()
                        .filter(paymentTransInfo -> !(TransResultStatus.FAILED.name().equals(paymentTransInfo.getResult())
                                || TransResultStatus.ABORTED.name().equals(paymentTransInfo.getResult()))
                        )
                        .mapToLong(PaymentTransInfo::getAmount)
                        .sum();
            }

            // 如果累积退款金额大于原始金额，抛异常
            if (merchPayAmtSum + refundReq.getAmount() > paymentTrans.getAmount()) {
                throw new CjjClientException(ErrorRspCodeEnum.PAYMENT_REFUND_AMOUNT_EXCEED.getCode(), ErrorRspCodeEnum.PAYMENT_REFUND_AMOUNT_EXCEED.getMsg());
            }
            int refundTransCount = CollectionUtils.isNotEmpty(refundTransList) ? refundTransList.size() : 0;
            MerchPayForm merchPayForm = assembleMerchPayForm(paymentTrans, refundReq);
            merchPayForm.setRefundTransCount(refundTransCount);
            TransResult transResult = paymentTransService.merchPay(merchPayForm);
            return getRespFromTransResult(transResult, merchPayForm);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 获取商户代付结果
     *
     * @param transResult 商户代付结果
     * @return 商户代付结果
     */
    private MerchPayResultResp getRespFromTransResult(TransResult transResult, MerchPayForm merchPayForm) {
        MerchPayResultResp merchPayResultResp = new MerchPayResultResp();
        BeanUtils.copyProperties(transResult, merchPayResultResp);
        merchPayResultResp.setTransResultStatus(transResult.getResult().name());
        merchPayResultResp.setRefundCardNo(merchPayForm.getCardNo());
        if (transResult.getThirdPartySerial() != null && transResult.getThirdPartySerial().startsWith(SERIAL_REFUND_PRE)) {
            merchPayResultResp.setRefundCardNo(merchPayForm.getOriginalCardNo());
        }
        return merchPayResultResp;
    }

    /**
     * 获取退款分布式锁key
     */
    private String getRedisKeyFromOriginBizSerial(String originBizSerial) {
        return REDIS_KEY_REFUND_LOCK + REDIS_KEY_SPLITTER + originBizSerial;
    }


}
