package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfig;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransShareLogBo;
import cn.caijiajia.payment.domain.bo.common.event.AlipayAppUserPayResultEventInput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.ITransShareLogService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.AlipayAppUserPayResultHandler;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * payment trans服务类实现
 *
 * @date 2021-09-15 15:23
 */
@Slf4j
@Service
public class PaymentTransServiceImpl implements IPaymentTransService {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private ITransShareLogService shareLogService;

    @Autowired
    private IEventService eventService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ITransService transService;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    @Override
    public void preUserPayEvent(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTransInfo) {
        // 1.落 payment_trans
        paymentTransInfo.setAsyncFlag(AsyncFlag.SYNC);
        mulEntityDataShardingTableService.insert(entityTypeEnum, paymentTransInfo);
        // 2.落 trans_log
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(UUID.randomUUID().toString());
        transLogInfo.paymentTransInfo2TransLogInfo4Init(paymentTransInfo);
        mulEntityDataShardingTableService.insertSelective(entityTypeEnum, transLogInfo);
        if (!CollectionUtils.isEmpty(paymentTransInfo.getMulShareInfoList())) {
            // 3.落分账信息
            saveShareInfoWithMultiMerchants(paymentTransInfo, transLogInfo, entityTypeEnum);
        } else {
            // 3.落默认分账信息（全额分给主商户号）
            saveDefaultShareInfo(transLogInfo, entityTypeEnum);
        }

        // 4.落同步 app 交易结果 event
        AlipayAppUserPayResultEventInput eventInput = AlipayAppUserPayResultEventInput.builder()
                .orderNo(paymentTransInfo.getOrderNo())
                .bizSerial(paymentTransInfo.getBizSerial())
                .entityTypeEnum(entityTypeEnum)
                .build();
        // next handle time 延迟时长
        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig != null) {
            Integer nextHandleTimeDelayTime = thirdPartyChannelConfig.getNextHandleTimeDelayTime();
            if (nextHandleTimeDelayTime > 0) {
                eventInput.setNextHandleTimeDelayTime(nextHandleTimeDelayTime);
            }
        }
        Event event = AlipayAppUserPayResultHandler.buildEvent(eventInput);
        eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);
    }

    @Override
    public PaymentTransInfo getByOrderNo(String orderNo) {

        Optional<PaymentTransInfo> paymentTransInfoOptional = paymentTransRepository.getByOrderNo(orderNo);

        if (paymentTransInfoOptional.isPresent()) {
            return paymentTransInfoOptional.get();
        }
        return null;
    }

    @Override
    public PaymentTransInfo getByBizSerialTransType(String bizSerial, TransType transType) {
        return paymentTransRepository.getByBizSerialTransType(bizSerial, transType);
    }

    @Override
    public PaymentTransInfo getByMerchSerialChannelTransType(String merchSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {

        Optional<PaymentTransInfo> paymentTransInfoOptional = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, transType, thirdPartyChannel);

        if (!paymentTransInfoOptional.isPresent()) {
            return null;
        }
        return paymentTransInfoOptional.get();
    }

    @Override
    public int updateUserPayResultByBizSerial(String bizSerial, PaymentTransInfo paymentTransInfo, boolean needShareLog) {

        TransLogInfo unknownTransLogInfo = transService.getUnknownTransByBizSerialTransType(bizSerial, TransType.USER_PAY);

        if (unknownTransLogInfo == null) {
            // trans_log 不需要更新
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, TransType.USER_PAY, paymentTransInfo);
        }

        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        // primary key
        updateRecord.setTransSerial(unknownTransLogInfo.getTransSerial());
        updateRecord.paymentTransInfo2This4UserPayFinalUpdate(paymentTransInfo, unknownTransLogInfo.getExtend());

        if (transService.updateFinalResultByPrimaryKey(updateRecord, needShareLog) > 0) {
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, TransType.USER_PAY, paymentTransInfo);
        }

        return 0;
    }



    @Override
    public int updateTradeResultBizSerialTransType(TransType transType, String bizSerial, PaymentTransInfo paymentTransInfo, boolean syncUpdateShareLog) {
        TransLogInfo unknownTransLogInfo = transService.getUnknownTransByBizSerialTransType(bizSerial, transType);

        if (unknownTransLogInfo == null) {
            // trans_log 不需要更新
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        // primary key
        updateRecord.setTransSerial(unknownTransLogInfo.getTransSerial());
        updateRecord.paymentTransInfo2This4UserPayFinalUpdate(paymentTransInfo, unknownTransLogInfo.getExtend());

        if (transService.updateFinalResultByPrimaryKey(updateRecord, syncUpdateShareLog) > 0) {
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        return 0;
    }

    /**
     *  更新未知交易结果
     * @param transType 交易类型
     * @param thirdPartyChannel 渠道
     * @param bizSerial 业务流水
     * @param paymentTransInfo 交易信息
     * @return 更新条数
     */
    @Override
    public int updateUnknownTradeBizSerialTransTypeChannel(TransType transType, ThirdPartyChannel thirdPartyChannel, String bizSerial, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateBizSerialTransTypeResultChannelSelective(bizSerial, transType, TransResultStatus.UNKNOWN, thirdPartyChannel, paymentTransInfo);

    }

    @Override
    public int updateUnknownOrderNoTransType(String orderNo, TransType transType, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateResultStatusOrderNoTransType(orderNo, transType, TransResultStatus.UNKNOWN, paymentTransInfo);
    }

    @Override
    public int updateCreateBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType, Arrays.asList(TransResultStatus.CREATE), paymentTransInfo);
    }

    @Override
    public int updatePrepareBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType,  Arrays.asList(TransResultStatus.PREPARE), paymentTransInfo);
    }

    @Override
    public int updatePrepareOrUnknownBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType,  Arrays.asList(TransResultStatus.PREPARE, TransResultStatus.UNKNOWN), paymentTransInfo);
    }

    @Override
    public int updateApplyBizSerialTransTypeSelect(String bizSerial, TransType transType, PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.updateBizSerialTransTypeResultSelective(bizSerial, transType,  Arrays.asList(TransResultStatus.APPLY), paymentTransInfo);
    }

    @Override
    public int updateBindCardResultByBizSerial(String bizSerial, ThirdPartyChannel thirdPartyChannel,
                                               PaymentTransInfo paymentTransInfo) {
        TransType transType = EnumUtils.getEnum(TransType.class, paymentTransInfo.getTransType());
        TransLogInfo dbTransLogInfo = transService.getByBizSerialChannelTransType(bizSerial,
                thirdPartyChannel, transType);
        if (dbTransLogInfo == null) {
            // trans_log 不需要更新
            return paymentTransRepository.updateByPrimaryKeySelective(paymentTransInfo);
        }
        // paymentTransInfo --> updateTransLog
        TransLogInfo updateRecord = new TransLogInfo();
        // primary key
        updateRecord.setTransSerial(dbTransLogInfo.getTransSerial());
        updateRecord.paymentTransInfo2This4BindCardUpdate(paymentTransInfo);

        if (transService.updateFinalResultByPrimaryKey(updateRecord, true) > 0) {
            return paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, transType, paymentTransInfo);
        }

        return 0;
    }

    @Override
    public void initSignContractLog(PaymentTransInfo paymentTransInfo) {
        // 1.落 payment_trans
        paymentTransRepository.insert(paymentTransInfo, TransType.SIGN_CONTRACT, AsyncFlag.SYNC);

        // 2.落 trans_log
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(transLogTransSerial);
        transLogInfo.paymentTransInfo2TransLogInfo4Init(paymentTransInfo);
        transLogRepository.insertSelective(transLogInfo);
    }

    @Override
    public List<PaymentTransInfo> getPaymentTransInfoList(TransType transType, ThirdPartyChannel thirdPartyChannel,
                                                          List<String> resultList, String extendLikeValue,int limit,int delayMinutes) {
        return paymentTransRepository.getPaymentTransInfoList(transType,thirdPartyChannel,resultList,extendLikeValue,limit,delayMinutes);
    }

    @Override
    public long insert(PaymentTransInfo paymentTransInfo) {
        return paymentTransRepository.insert(paymentTransInfo);
    }

    @Override
    public List<PaymentTransInfo> listTransTypeChannelResultCardNoLimitAsc(TransType transType, ThirdPartyChannel thirdPartyChannel, List<TransResultStatus> resultList, String bizCode, String cardNo, int limit) {
        List<String> resultStrList = resultList.stream()
                .map(transResultStatus -> transResultStatus.name())
                .collect(Collectors.toList());
        return paymentTransRepository.listTransTypeChannelResultCardNoLimitAsc(transType.name(), thirdPartyChannel.name(), resultStrList, bizCode, cardNo, limit);
    }

    @Override
    public List<PaymentTransInfo> listTransTypeBizCodeResultLimitAsc(TransType transType, String bizCode, List<TransResultStatus> resultList, Date crtEndDate, int crtAtRangeMinute, int limit) {
        List<String> resultStrList = resultList.stream()
                .map(transResultStatus -> transResultStatus.name())
                .collect(Collectors.toList());
        if (Objects.isNull(crtEndDate)) {
            crtEndDate = new Date();
        }
        Date beginDate = DateUtils.addMinutes(crtEndDate, -crtAtRangeMinute);
        return paymentTransRepository.listTransTypeBizCodeResultLimitAsc(transType.name(), bizCode, resultStrList, beginDate, crtEndDate, limit);
    }

    @Override
    public List<PaymentTransInfo> listUidTransTypeThirdPartyChannelDesc(String uid, TransType transType, ThirdPartyChannel thirdPartyChannel, TransResultStatus transResultStatus) {
        return paymentTransRepository.listUidTransTypeThirdPartyChannelDesc(uid, transType, thirdPartyChannel, transResultStatus);
    }

    /**
     * 保存多商户分账信息
     * 当支付请求包含多个分账商户时，保存分账信息到数据库
     *
     * @param paymentTransInfo 支付交易信息，包含分账信息列表
     * @param transLogInfo 交易日志信息
     */
    private void saveShareInfoWithMultiMerchants(PaymentTransInfo paymentTransInfo, TransLogInfo transLogInfo, EntityTypeEnum entityTypeEnum) {
        TransShareLogBo transShareLogBo = TransShareLogBo.builder()
                .mulShareInfoList(paymentTransInfo.getMulShareInfoList())
                .shareReconStatus(ReconResultStatus.UNRECON)
                .thirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()))
                .entityTypeEnum(entityTypeEnum)
                .build();
        transShareLogBo.transLogInfo2TransShareLogBo(transLogInfo);
        shareLogService.initShareInfo(transShareLogBo);
    }

    /**
     * 保存默认分账信息
     * 当分账信息为��时（如配置了关闭分账的 bizCode），创建默认分账记录，将全额分给主商户号（数禾）
     *
     * 使用场景：
     * - 当 bizCode 配置为关闭分账时（如 CT_APP_PAY），分账信息会被清空
     * - 此时需要创建默认分账记录，确保支付金额全部分给主商户号
     *
     * @param transLogInfo 交易日志信息，包含商户号和支付金额
     */
    private void saveDefaultShareInfo(TransLogInfo transLogInfo, EntityTypeEnum entityTypeEnum) {
        // 构建默认分账信息：全额分给主商户号（数禾）
        MulShareInfo mulShareInfo = MulShareInfo.builder()
                .merchantId(transLogInfo.getMerchId())
                .shareAmount(transLogInfo.getAmount())
                .shareCode(ShareCodeEnum.HB.name())
                .build();
        List<MulShareInfo> mulShareInfoList = Lists.newArrayList(mulShareInfo);

        // 构建分账日志对象
        TransShareLogBo transShareLogBo = TransShareLogBo.builder()
                .mulShareInfoList(mulShareInfoList)
                .shareReconStatus(ReconResultStatus.UNRECON)
                .thirdPartyChannel(ThirdPartyChannel.ALIPAY)
                .transType(TransType.USER_PAY)
                .entityTypeEnum(entityTypeEnum)
                .build();
        transShareLogBo.transLogInfo2TransShareLogBo(transLogInfo, transLogInfo.getMerchSerial());

        // 批量插入分账记录
        shareLogService.batchInsert(transShareLogBo);
    }
}
