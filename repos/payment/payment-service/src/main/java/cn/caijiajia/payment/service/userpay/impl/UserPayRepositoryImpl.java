package cn.caijiajia.payment.service.userpay.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.UserPaySDKResultEventInput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.TransLogDetailService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.UserPaySDKResultHandler;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.IUserPayRepository;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
public class UserPayRepositoryImpl implements IUserPayRepository {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IEventService eventService;

    @Autowired
    private TransLogDetailService transLogDetailService;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;


    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void preUserPayEvent(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTransInfo) {
        // 1.落 payment_trans
        // paymentTransRepository.insert(paymentTransInfo, TransType.USER_PAY, AsyncFlag.SYNC);
        paymentTransInfo.setAsyncFlag(AsyncFlag.SYNC);
        mulEntityDataShardingTableService.insert(entityTypeEnum, paymentTransInfo);

        // 2.落 trans_log
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(UUID.randomUUID().toString());
        transLogInfo.paymentTransInfo2TransLogInfo4Init(paymentTransInfo);
        PaymentTransInfo.Extend extend = paymentTransInfo.getExtend();
        if (!Objects.isNull(extend)) {
            transLogInfo.setExtend(JSONObject.parseObject(JSONObject.toJSONString(extend)));
        }

        mulEntityDataShardingTableService.insertSelective(entityTypeEnum, transLogInfo);
        String transDetail = paymentTransInfo.getTransDetail();
        if (!StringUtils.isBlank(transDetail)) {
            // insert 交易明细
            transLogDetailService.saveTransLogDetail(transLogInfo, paymentTransInfo.getTransDetail(), ParameterThreadLocal.getRequestChannel());
        }

        // 3.落同步 app 交易结果 event
        UserPaySDKResultEventInput userPaySDKResultEventInput = UserPaySDKResultEventInput.builder()
                .orderNo(paymentTransInfo.getOrderNo())
                .bizSerial(paymentTransInfo.getBizSerial())
                .mulShareInfoList(paymentTransInfo.getMulShareInfoList())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()))
                .realChannel(paymentTransInfo.getRealChannel())
                .entityType(entityTypeEnum)
                .build();
        // next handle time 延迟时长
        UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()), paymentTransInfo.getRealChannel());
        if (realChannelConfigMap != null) {
            Integer nextHandleTimeDelayTime = realChannelConfigMap.getNextHandleTimeDelayTime();
            if (nextHandleTimeDelayTime > 0) {
                userPaySDKResultEventInput.setNextHandleTimeDelayTime(nextHandleTimeDelayTime);
            }
        }
        Event event = UserPaySDKResultHandler.buildEvent(userPaySDKResultEventInput);
        eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);
    }

}
