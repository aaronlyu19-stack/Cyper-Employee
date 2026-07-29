package cn.caijiajia.payment.service.common.recon.impl;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.recon.AbstractReconDiffDealService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.TransLogQueryResult;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 代收退款
 */
@Slf4j
@Service
public class UserPayRefundReconDiffDealServiceImpl extends AbstractReconDiffDealService {

    @Autowired
    private IMerchPayService merchPayService;

    @Autowired
    private DistributedLock distributedLock;

    private static final String DIFF_REPAIR_MERCH_SERIAL_PRE = "PAYMENT:DIFFREPAIR:MERCHSERIAL:";
    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ReconDiffDealOutput diffRepair(ReconDiffDealInput reconDiffDealInput) {

        /**
         * 1.代收交易
         * 2.正向交易检查，payment_trans、trans_log 为成功状态
         * 3.幂等
         * 4.代付申请
         */
        List<ReconDiffDetailBo> reconDiffDetailBoList = reconDiffDealInput.getReconDiffDetailBoList();
        TransType transType = reconDiffDealInput.getTransType();
        if (CollectionUtils.isEmpty(reconDiffDetailBoList)
                || !TransType.USER_PAY.equals(transType)) {
            return ReconDiffDealOutput.noRepair();
        }

        reconDiffDetailBoList.stream()
                .filter(reconDiffDetailBo ->
                        !StringUtils.isBlank(reconDiffDetailBo.getMerchSerial())
                                && !Objects.isNull(reconDiffDetailBo.getThirdPartyChannel()))
                .forEach(reconDiffDetailBo -> {
                    String merchSerial = reconDiffDetailBo.getMerchSerial();
                    String key = StringUtils.join(DIFF_REPAIR_MERCH_SERIAL_PRE, merchSerial);

                    try {
                        distributedLock.lock(key);

                        // 正向交易
                        TransLogInfo transLogInfo  = mulEntityDataShardingTableService.getLogInfoByMerchSerialChannelTransType(merchSerial, reconDiffDetailBo.getThirdPartyChannel(), transType);
                        if (transLogInfo == null) {
                            log.info("diffRepair transLog is null merchSerial={}, thirdPartyChannel={}", reconDiffDetailBo.getMerchSerial(), reconDiffDetailBo.getThirdPartyChannel().name());
                            return;
                        }
                        EntityTypeEnum entityType = EntityTypeEnum.getByCode(transLogInfo.getEntityType());

                        Optional<PaymentTransInfo> paymentTransUserPayDBOpt =mulEntityDataShardingTableService.getByThirdPartyMerchSerial(entityType, merchSerial, transType);
                        PaymentTransInfo paymentTransInfoDB = paymentTransUserPayDBOpt.isPresent() ? paymentTransUserPayDBOpt.get() : null;
                        if (!validateRefundPreCheck(transLogInfo, paymentTransInfoDB, reconDiffDetailBo)) {
                            return;
                        }

                        // 退款交易
                        List<PaymentTransInfo> paymentTransInfoMerchPayDBList = mulEntityDataShardingTableService.listByLikeBizSerialTransType(entityType, transLogInfo.getBizSerial(), TransType.MERCH_PAY);
                        long merchPayAmtSum = 0L;
                        if (!CollectionUtils.isEmpty(paymentTransInfoMerchPayDBList)) {
                            merchPayAmtSum = paymentTransInfoMerchPayDBList.stream()
                                    .filter(paymentTransInfo -> !(TransResultStatus.FAILED.name().equals(paymentTransInfo.getResult())
                                            || TransResultStatus.ABORTED.name().equals(paymentTransInfo.getResult()))
                                    )
                                    .mapToLong(PaymentTransInfo::getAmount)
                                    .sum();
                        }
                        merchPayAmtSum += reconDiffDetailBo.getChannelAmount();
                        PaymentTransInfo paymentTransInfoUserPayDB = paymentTransUserPayDBOpt.get();
                        paymentTransInfoUserPayDB.setEntityType(entityType.name());
                        if (merchPayAmtSum > paymentTransInfoUserPayDB.getAmount().longValue()) {
                            // 退款交易总金额 >= 代收交易总金额
                            log.info("diffRepair merchPay sum amount >= userPay sum amount merchSerial={}", reconDiffDetailBo.getMerchSerial());
                            return;
                        }

                        MerchPayApplyInput merchPayApplyInput = buildMerchPayApplyInput(paymentTransInfoUserPayDB, paymentTransInfoMerchPayDBList, reconDiffDetailBo);
                        merchPayService.apply(merchPayApplyInput);

                    } catch (Exception e) {
                        log.info("diffRepair error merchSerial={}", merchSerial, e);
                    } finally {
                        distributedLock.unlock(key);
                    }
                });

        return ReconDiffDealOutput.repairFinish();
    }

    private MerchPayApplyInput buildMerchPayApplyInput(PaymentTransInfo paymentTransInfoUserPayDB, List<PaymentTransInfo> paymentTransInfoDBMerchPayList, ReconDiffDetailBo reconDiffDetailBo) {
        MerchPayApplyInput merchPayApplyInput = new MerchPayApplyInput();

        MerchPayUserInfo merchPayUserInfo = new MerchPayUserInfo();
        merchPayUserInfo.setUid(paymentTransInfoUserPayDB.getUid());
        merchPayUserInfo.setCertificateNo(paymentTransInfoUserPayDB.getCertificateNo());
        merchPayUserInfo.setName(paymentTransInfoUserPayDB.getName());
        merchPayApplyInput.setMerchPayUserInfo(merchPayUserInfo);

        MerchPayTransInfo merchPayTransInfo = new MerchPayTransInfo();
        merchPayTransInfo.setBizCode("CYCL");
        String bizSerial = CollectionUtils.isEmpty(paymentTransInfoDBMerchPayList) ? StringUtils.join(paymentTransInfoUserPayDB.getBizSerial(), "-", 0) : StringUtils.join(paymentTransInfoUserPayDB.getBizSerial(), "-", paymentTransInfoDBMerchPayList.size());
        merchPayTransInfo.setBizSerial(bizSerial);
        Long refundAmount = paymentTransInfoUserPayDB.getAmount().compareTo(reconDiffDetailBo.getChannelAmount()) >= 0 ? reconDiffDetailBo.getChannelAmount() : paymentTransInfoUserPayDB.getAmount();
        merchPayTransInfo.setAmount(refundAmount);
        merchPayTransInfo.setAccountTypeEnum(AccountTypeEnum.TO_P);
        merchPayTransInfo.setRemark(reconDiffDetailBo.getDiffReason());
        merchPayTransInfo.setTransactionChannelSource("reconDiffRepair");
        merchPayTransInfo.setPayToolEnum(getPayToolEnum(paymentTransInfoUserPayDB));
        merchPayTransInfo.setUserPayMerchSerial(paymentTransInfoUserPayDB.getThirdPartyMerchSerial());
        merchPayTransInfo.setUserPayMerchDay(paymentTransInfoUserPayDB.getThirdPartyMerchDay());
        merchPayTransInfo.setUserPayMerchId(paymentTransInfoUserPayDB.getThirdPartyMerchId());
        merchPayTransInfo.setUserPayChannel(paymentTransInfoUserPayDB.getThirdPartyChannel());
        merchPayTransInfo.setEntityTypeEnum(EntityTypeEnum.getByCode(paymentTransInfoUserPayDB.getEntityType()));
        merchPayApplyInput.setMerchPayTransInfo(merchPayTransInfo);

        MerchPayPayeeInfo merchPayPayeeInfo = new MerchPayPayeeInfo();
        merchPayPayeeInfo.setPayeeCardNo(paymentTransInfoUserPayDB.getCardNo());
        if (!StringUtils.isBlank(paymentTransInfoUserPayDB.getCardType())) {
            merchPayPayeeInfo.setPayeeCardType(CardTypeEnum.valueOf(paymentTransInfoUserPayDB.getCardType()));
        }
        merchPayPayeeInfo.setPayeeName(paymentTransInfoUserPayDB.getName());
        merchPayApplyInput.setMerchPayPayeeInfo(merchPayPayeeInfo);

        return merchPayApplyInput;
    }

    private PayToolEnum getPayToolEnum(PaymentTransInfo paymentTransInfoUserPayDB) {
        if (ThirdPartyChannel.ALIPAY.name().equals(paymentTransInfoUserPayDB.getThirdPartyChannel())) {
            return PayToolEnum.ALIPAY;
        } else if (ThirdPartyChannel.WEIXINPAY.name().equals(paymentTransInfoUserPayDB.getThirdPartyChannel())) {
            return PayToolEnum.WECHAT;
        }
        return PayToolEnum.DEBIT_CARD;
    }

    /**
     * 退款前置校验
     * 检查退款交易总金额是否已经达到或超过代收交易总金额
     *
     * @param userPayTransLogInfoDb    交易日志信息
     * @param paymentTransInfoDB 代收交易信息
     * @param reconDiffDetailBo        对账差异详情
     * @return true-校验通过可以继续退款, false-校验失败不可退款
     */
    private boolean validateRefundPreCheck(TransLogInfo userPayTransLogInfoDb, PaymentTransInfo paymentTransInfoDB, ReconDiffDetailBo reconDiffDetailBo) {
        if (Objects.isNull(userPayTransLogInfoDb) || Objects.isNull(paymentTransInfoDB)) {
            log.info("diffRepair transLog not success merchSerial={}, thirdPartyChannel={}", reconDiffDetailBo.getMerchSerial(), reconDiffDetailBo.getThirdPartyChannel().name());
            return false;
        }

        JSONObject transLogExtend = userPayTransLogInfoDb.fetchExtend();
        String transLogReconDiffRepairFlag = transLogExtend.getString(TransLogInfo.EXTEND_KEY_PAY_RECON_DIFF_REPAIR_FLAG);
        PaymentTransInfo.Extend paymentTransInfoExtend = paymentTransInfoDB.fetchExtend();
        return TransResultStatus.FAILED.equals(userPayTransLogInfoDb.getResult())
                && TransResultStatus.FAILED.name().equals(paymentTransInfoDB.getResult())
                && Boolean.TRUE.toString().equals(transLogReconDiffRepairFlag)
                && paymentTransInfoExtend.isReconDiffRepairFlag();
    }
}
