package cn.caijiajia.payment.service.common.bizflow.silentValidateCard;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.caijiajia.action.common.dto.OfferRequest;
import cn.caijiajia.action.common.dto.Roster;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.SilentSignConfig;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignKeyData;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignProcessBO;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignTaskDTO;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.google.common.base.CaseFormat;
import com.google.common.base.Enums;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections4.MapUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 准备静默验卡数据
 *
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/6/17
 */
@Component
@Slf4j
public class PrepareSilentSignDataProcess extends BaseBizFlowProcess<OfferRequest> {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private PaymentConfigs configs;

    private static final String PREPARE_SILENT_SIGN_ERROR = "撞库数据准备异常，bizSerial：{}";
    //身份证标识
    private static final Integer ID_TYPE_FLAG = 1;

    private static final String IS_BATCH_SIGN = "batchSign";

    @Override
    protected ProcessResult doProcess(ProcessContext<OfferRequest> processContext, OfferRequest offerRequest) {
        try {
            // 检查撞库任务传进来的数据体
            ArrayList<Roster> data = offerRequest.getData();
            ObjectCheckUtils.requireNotEmpty(data, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
            ObjectCheckUtils.requireNotEmpty(data.get(0).getFieldMap(), ErrorRspCodeEnum.PARAMS_NOT_FOUND);

            // 检查撞库数据集来源必传字段
            SilentSignTaskDTO taskData = new SilentSignTaskDTO();
            BeanUtils.populate(taskData, silentDataPropertyMap(data.get(0).getFieldMap()));
            validator.validate(taskData);

            // 获取用户卡信息
            CardVo cardInfo = getCardInfo(taskData.getCardId(), taskData.getUid());

            // 检查当前卡号是否有已签约的记录（包括进行中的）
            List<PaymentTransInfo> contractSubmitSuccessList =
                    paymentTransRepository.listSignContractSubmitSuccess(cardInfo.getUid(), cardInfo.getCardNo(),
                            taskData.getValidationChannel());
            ObjectCheckUtils.requireEmpty(contractSubmitSuccessList, ErrorRspCodeEnum.TRADE_SUBMIT_DUPLICATE);

            // 将是否批量导卡签约标记放在上下文
            processContext.addFact(IS_BATCH_SIGN, taskData.isBatchSign());

            // 生成可撞库的签约数据
            SilentSignProcessBO processData = getSilentSignProcessData(taskData, processContext.getBizSerial(), cardInfo);
            processData.setBatchCode(offerRequest.getBatchCode());
            processContext.getRequestParam().setFlowData(processData);
        } catch (Exception e) {
            log.warn(PREPARE_SILENT_SIGN_ERROR, processContext.getBizSerial(), e);
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }


    /**
     * 获取用户卡信息
     *
     * @param cardId 卡id
     * @param uid    用户uid
     * @return 用户卡信息
     * @throws Exception
     */
    private CardVo getCardInfo(String cardId, String uid) throws Exception {
        // 获取用户卡信息
        CardWrapper cardWrapper = cardFeignClient.getCard(cardId);
        ObjectCheckUtils.requireNotNull(cardWrapper, ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);
        CardVo cardVo = cardWrapper.getCard();
        ObjectCheckUtils.requireNotNull(cardVo, ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);
        // 校验请求uid是否和卡系统的uid一致
        ObjectCheckUtils.requireEquals(uid, cardVo.getUid(), ErrorRspCodeEnum.API_REQ_UID_CARD_ID_MAPPING_UID_DIFF);
        return cardVo;
    }

    /**
     * 获取可撞库的流程数据
     *
     * @param taskData  从经营活动引擎传进来的任务数据
     * @param bizSerial 业务流水号
     * @param cardVo    卡信息
     * @return 可撞库的流程数据
     * @throws Exception 不符合条件的异常
     */
    private SilentSignProcessBO getSilentSignProcessData(SilentSignTaskDTO taskData, String bizSerial, CardVo cardVo) throws Exception {

        // 组装流程需要的信息
        SilentSignProcessBO processData = new SilentSignProcessBO();
        processData.setUid(taskData.getUid());
        processData.setBizCode(taskData.getBizCode());
        processData.setBizSerial(bizSerial);
        processData.setMainValidationChannel(getMainValidationChannel(taskData.getValidationChannel()));
        processData.setSecondaryValidationChannel(getSecondValidationChannel(taskData.getValidationChannel()));

        // 组装报文网关请求体
        SilentSignKeyData signKeyData = getSilentReqDTO(cardVo, taskData.getBizCode(),
                processData.getMainValidationChannel());
        validator.validate(signKeyData);
        // 检查卡类型是否为借记卡
        ObjectCheckUtils.requireEquals(CardTypeEnum.DEBIT.name(), signKeyData.getCardType(),
                ErrorRspCodeEnum.API_INPUT_PARAMS_NOT_FOUND);
        processData.setReqBody(signKeyData);
        validator.validate(processData);

        return processData;
    }

    /**
     * 组装报文网关请求体
     *
     * @param cardVo       卡信息
     * @param bizCode      业务编码
     * @param firstChannel 主要渠道
     * @return 签约数据
     */
    private SilentSignKeyData getSilentReqDTO(CardVo cardVo, String bizCode, ValidationChannel firstChannel) {

        SilentSignKeyData silentSignKeyData = new SilentSignKeyData();
        SilentSignConfig silentSignConfig = configs.getValidationChannelSilentSignConfig().get(firstChannel.name());
        if (silentSignConfig != null && MapUtils.isNotEmpty(silentSignConfig.getBankNameCodeMap())) {
            silentSignKeyData.setBankCode(silentSignConfig.getBankNameCodeMap().get(cardVo.getBankName()));
        }
        silentSignKeyData.setCardNo(cardVo.getCardNo());
        silentSignKeyData.setCardType(cardVo.getCardType().name());
        silentSignKeyData.setBankName(cardVo.getBankName());
        if (ID_TYPE_FLAG.equals(cardVo.getCertificateType())) {
            silentSignKeyData.setCertificateType(CertificateType.ID_CARD.name());
        }
        silentSignKeyData.setCertificateNo(cardVo.getCertificateNo());
        silentSignKeyData.setMobile(cardVo.getMobile());
        silentSignKeyData.setName(cardVo.getUname());
        String validationSerialNo = validationSequenceService.getValidationSerialNo();
        silentSignKeyData.setOrderNo(validationSerialNo);
        // 查询商户号
        String merchantId = payConfigCommonGather.merchantIdInitialize(bizCode, PayChannelEnum.valueOf(firstChannel.name()),
                BizTypeEnum.CONTRACT_CERTIFICATION).orElse(null);
        ObjectCheckUtils.requireNotNull(merchantId, ErrorRspCodeEnum.PAY_CHANNEL_BASE_CONFIG_NOT_FOUND);
        silentSignKeyData.setMerchantId(merchantId);
        // 协议号需hb生成的渠道
        if (configs.getContractNoSelfCreateChannels().contains(firstChannel.toString())) {
            silentSignKeyData.setContractNo(validationSerialNo);
        }
        return silentSignKeyData;
    }

    /**
     * 属性key转换
     *
     * @param fieldMap 任务数据集的键值对，3-3原则命名的key
     * @return 方便处理的键值对，驼峰命名的key
     */
    private Map<String, Object> silentDataPropertyMap(Map<String, Object> fieldMap) {
        Map<String, Object> objectMap = Maps.newHashMap();
        if (MapUtils.isNotEmpty(fieldMap)) {
            fieldMap.forEach((k, v) -> objectMap.put(configs.getSilentSignPropertyMap().get(k), v));
        }
        return objectMap;
    }

    /**
     * 获取主要验卡渠道
     *
     * @param channelStr 渠道名称
     * @return 有效的验卡渠道
     */
    private ValidationChannel getMainValidationChannel(String channelStr) {
        return Enums.getIfPresent(ValidationChannel.class, channelStr).toJavaUtil().orElse(null);
    }

    /**
     * 获取子验卡渠道
     *
     * @param channelStr 渠道名称
     * @return 有效的验卡渠道
     */
    private ValidationChannel getSecondValidationChannel(String channelStr) {
        Map<String, String> flagChannelMap = configs.getFlagChannelMap();

        String realChannelStr = flagChannelMap.get(String.join("_", channelStr, BigInteger.ONE.toString()));
        return Enums.getIfPresent(ValidationChannel.class, realChannelStr).toJavaUtil().orElse(null);
    }

    @Override
    public String getName() {
        return CaseFormat.UPPER_CAMEL.converterTo(CaseFormat.LOWER_CAMEL).convert(this.getClass().getSimpleName());
    }
}
