package cn.caijiajia.payment.job;

import cn.caijiajia.payment.client.feign.paygw.IMerchPayPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayPayGwRequestV2;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.BizCodeInfoConfig;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayMergeInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayMergePayJobInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.service.common.factory.ChannelServiceFactory;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 代付 收款账号合并出款 job
 */
@Slf4j
@JobInfo(jobName = "merchPayMergePayHandleJob")
public class MerchPayMergePayHandleJob extends JobExecutor {

    @Autowired
    private PayPropertyValidator payPropertyValidator;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private ChannelServiceFactory channelServiceFactory;

    @Autowired
    private IMerchPayPayGwClient merchPayPayGwClient;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Override
    public JobResult execute(String externalData) {
        MerchPayMergePayJobInput merchPayMergePayJobInput = MerchPayMergePayJobInput.string2This(externalData);
        validateInput(merchPayMergePayJobInput);

        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        String bizCode = merchPayMergePayJobInput.getBizCode();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        Integer compensateJobEndTimeIntervalLimitMinute = mergePayConfig.getCompensateJobEndTimeIntervalLimitMinute();
        Date now = new Date();
        Date endTime = DateUtils.addMinutes(now, -compensateJobEndTimeIntervalLimitMinute);
        List<PaymentTransInfo> paymentTransInfoList = paymentTransService.listTransTypeBizCodeResultLimitAsc(TransType.MERCH_PAY, bizCode, Lists.newArrayList(TransResultStatus.PREPARE_MERGE), endTime, mergePayConfig.getCompensateJobTimeIntervalLimitMinute(), mergePayConfig.getNumLimit());
        if (CollectionUtil.isEmpty(paymentTransInfoList)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 3.合并出款，<交易日-cardNo，交易明细>，跨日交易不能混在一起出款
        List<MerchPayMergeInput> merchPayMergeInputList = assembleMergePayInput(paymentTransInfoList, bizCode);
        for (int i = 0; i < merchPayMergeInputList.size(); i++) {
            MerchPayMergeInput merchPayMergeInput = merchPayMergeInputList.get(i);

            try {
                // 3.1.抢占待出款交易明细
                // todo-gzz: 更新后可能会立马去查询会存在交易不存在，超时置失败，有付款成功交易状态错误风险，fix方案：not_found 失败时间延长超过 24h在失败
                if (occupyPrepareMergePaymentInfo(merchPayMergeInput)) {

                    // 3.2.出款申请
                    // 代付申请参数组装
                    MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
                    // 请求参数填充
                    MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayMergePayGwThirdChannelForm(merchPayMergeInput.getMerchPayApplyInput(), merchPayMergeInput);
                    merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);

                    ThirdPartyChannel thirdPartyChannel = merchPayMergeInput.getThirdPartyChannel();
                    MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(thirdPartyChannel, thirdPartyChannel, MerchPayRealChannelStepEnum.APPLY_MERGE);
                    merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
                    merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

                    // 合并出款申请
                    MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

                }

            } catch (Exception e) {
                log.error("代付合并出款申请 执行出现异常，几分钟后重新执行, merchPayMergeInput={}", merchPayMergeInput, e);
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 入参校验
     *
     * @param merchPayMergePayJobInput
     */
    private void validateInput(MerchPayMergePayJobInput merchPayMergePayJobInput) {
        payPropertyValidator.validate(merchPayMergePayJobInput);
    }

    private List<MerchPayMergeInput> assembleMergePayInput(List<PaymentTransInfo> paymentTransInfoList, String bizCode) {
        // 最后一笔交易对应的渠道及商户号信息
        PaymentTransInfo paymentTransInfoLastDB = paymentTransInfoList.get(paymentTransInfoList.size() - 1);
        ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(paymentTransInfoLastDB.getThirdPartyChannel());
        String thirdPartyMerchId = paymentTransInfoLastDB.getThirdPartyMerchId();
        String reqParam = paymentTransInfoLastDB.getReqParam();
        MerchPayApplyInput merchPayMergePayApplyInput = JSONObject.parseObject(reqParam, MerchPayApplyInput.class);
        MerchPayTransInfo merchPayTransInfo = merchPayMergePayApplyInput.getMerchPayTransInfo();

        // 合并出款，<交易日-cardNo，交易明细>，跨日交易不能混在一起出款
        Map<String, List<PaymentTransInfo>> dateCardNoPaymentTransInfoMap = paymentTransInfoList.stream()
                .map(paymentTransInfoDB -> {
                    // 刷新收款银行账号
                    String payPayeeCardNo = refreshMergePayPayeeCardNo(bizCode, thirdPartyChannel);
                    if (!StringUtils.isBlank(payPayeeCardNo)) {
                        paymentTransInfoDB.setCardNo(payPayeeCardNo);
                    }

                    return paymentTransInfoDB;
                })
                .collect(Collectors.groupingBy(paymentTransInfo -> String.join(DateUtil.dateToString(paymentTransInfo.getThirdPartyMerchDay(), null), "-", paymentTransInfo.getCardNo())));
        List<MerchPayMergeInput> merchPayMergeInputList = dateCardNoPaymentTransInfoMap.values().stream()
                .map(dateCardNoPaymentTransInfoList -> {
                    long sumAmt = dateCardNoPaymentTransInfoList.stream()
                            .mapToLong(PaymentTransInfo::getAmount)
                            .sum();
                    List<String> dateCardNoOrderNoList = dateCardNoPaymentTransInfoList.stream()
                            .map(PaymentTransInfo::getOrderNo)
                            .collect(Collectors.toList());
                    PaymentTransInfo paymentTransInfo = dateCardNoPaymentTransInfoList.get(0);

                    // 代付交易流水号
                    String merchSerial = getMerchSerial(thirdPartyChannel, thirdPartyChannel, thirdPartyMerchId);

                    MerchPayApplyInput merchPayApplyInput = JSONObject.parseObject(paymentTransInfo.getReqParam(), MerchPayApplyInput.class);

                    // 商户号配置信息
                    MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name()), thirdPartyMerchId);

                    MerchPayMergeInput merchPayMergeInput = MerchPayMergeInput.builder()
                            .bizCode(paymentTransInfo.getBizCode())
                            .cardNo(dateCardNoPaymentTransInfoList.get(0).getCardNo())
                            .thirdPartyChannel(thirdPartyChannel)
                            .merchSerial(merchSerial)
                            .merchId(thirdPartyMerchId)
                            .merchantIdInfo(merchantIdInfo)
                            .remark(merchPayTransInfo.getRemark())
                            .amount(sumAmt)
                            .paymentTransOrderNoDetailList(dateCardNoOrderNoList)
                            .merchPayApplyInput(merchPayApplyInput)
                            .build();
                    return merchPayMergeInput;
                })
                .collect(Collectors.toList());

        return merchPayMergeInputList;
    }

    /**
     * hb 和支付渠道交互流水号
     *
     * @param thirdPartyChannel
     * @param realChannel
     * @param merchId
     * @return
     */
    private String getMerchSerial(ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel realChannel, String merchId) {
        IChannelService channelService = channelServiceFactory.getThirdPartyChannelOrDefault(thirdPartyChannel);

        GetMerchSerialInput getMerchSerialInput = GetMerchSerialInput.builder()
                .thirdPartyChannel(thirdPartyChannel)
                .realChannel(realChannel)
                .merchId(merchId)
                .build();
        GetMerchSerialOutput getMerchSerialOutput = channelService.getMerchPayMerchSerial(getMerchSerialInput);
        return getMerchSerialOutput.getMerchSerial();
    }

    public boolean occupyPrepareMergePaymentInfo(MerchPayMergeInput merchPayMergeInput) {
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.UNKNOWN.name());
        record.setThirdPartyMerchSerial(merchPayMergeInput.getMerchSerial());
        record.setThirdPartyMerchId(merchPayMergeInput.getMerchId());
        ThirdPartyChannel thirdPartyChannel = merchPayMergeInput.getThirdPartyChannel();
        record.setThirdPartyChannel(thirdPartyChannel.getChannelCode().name());

        // 刷新收款银行卡号
        String bizCode = merchPayMergeInput.getBizCode();
        String payPayeeCardNo = refreshMergePayPayeeCardNo(bizCode, thirdPartyChannel);
        if (!StringUtils.isBlank(payPayeeCardNo)) {
            record.setCardNo(payPayeeCardNo);
        }

        List<String> paymentTransOrderNoDetailList = merchPayMergeInput.getPaymentTransOrderNoDetailList();
        int updateCount = paymentTransRepository.batchUpdateOrderNoResultSelective(paymentTransOrderNoDetailList, TransResultStatus.PREPARE_MERGE.name(), record);

        if (updateCount == merchPayMergeInput.getPaymentTransOrderNoDetailList().size()) {
            TransLogInfo recordTransLogInfo = new TransLogInfo();
            recordTransLogInfo.setMerchSerial(merchPayMergeInput.getMerchSerial());
            recordTransLogInfo.setMerchId(merchPayMergeInput.getMerchId());
            recordTransLogInfo.setThirdPartyChannel(thirdPartyChannel.getChannelCode().name());
            recordTransLogInfo.setRealChannel(thirdPartyChannel);

            // 刷新收款银行卡号
            if (!StringUtils.isBlank(payPayeeCardNo)) {
                recordTransLogInfo.setCardNo(payPayeeCardNo);
            }

            updateCount = transLogRepository.batchUpdateOrderNoResultSelective(paymentTransOrderNoDetailList, TransResultStatus.UNKNOWN.name(), recordTransLogInfo);
        }

        return updateCount > 0;
    }

    /**
     * 合并代付
     *
     * @param merchPayApplyInput
     * @param merchPayMergeInput
     * @return
     */
    private MerchPayPayGwRequestV2.ThirdChannelForm buildMerchPayMergePayGwThirdChannelForm(MerchPayApplyInput merchPayApplyInput, MerchPayMergeInput merchPayMergeInput) {
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = new MerchPayPayGwRequestV2.ThirdChannelForm();

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        MerchPayPayGwRequestV2.PayTransInfo payTransInfo = new MerchPayPayGwRequestV2.PayTransInfo();
        BeanUtils.copyProperties(merchPayTransInfo, payTransInfo);
        // 合并支付不支持回调, todo-gzz: error 此处需要排查下脚本中写了回调地址的渠道
        payTransInfo.setNotifyUrl(null);
        payTransInfo.setNotifyMethod(null);
        payTransInfo.setThirdPartyMerchSerial(merchPayMergeInput.getMerchSerial());
        payTransInfo.setAmount(merchPayMergeInput.getAmount());

        // 渠道信息
//        ChannelInfoBo channelInfoBo = merchPayApplyInput.getChannelInfoBo();
        payTransInfo.setThirdPartyMerchId(merchPayMergeInput.getMerchId());
        payTransInfo.setCreatedAt(merchPayTransInfo.getCreatedAtFullParam());
        // 渠道个性化信息
        BizCodeInfoConfig bizCodeInfoConfig = paymentConfigs.getBizCodeInfoConfigMap().get(merchPayTransInfo.getBizCode());
        if (!Objects.isNull(bizCodeInfoConfig)) {
            BizCodeInfoConfig.BizCodeConfig bizCodeConfig = bizCodeInfoConfig.getTransTypeBizCodeConfigMap().get(TransType.MERCH_PAY);
            Map<String, String> individualizationParamMap = bizCodeConfig.getIndividualizationParamMap();
            payTransInfo.setIndividualizationParamJson(JSON.parseObject(JSONObject.toJSONString(individualizationParamMap)));
        }
        thirdChannelForm.setPayTransInfo(payTransInfo);

        // 商户号信息
        MerchPayPayGwRequestV2.MerchInfo merchInfo = assemMerchInfo(merchPayMergeInput);
        thirdChannelForm.setMerchInfo(merchInfo);

        // 收款人账户信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = new MerchPayPayGwRequestV2.PayPayeeInfo();
            BeanUtils.copyProperties(merchPayPayeeInfo, payPayeeInfo);
            payPayeeInfo.setThirdPartyChannelPayeeBankName(merchPayPayeeInfo.getThirdPartyChannelPayeeBankNameFullParam());
            payPayeeInfo.setThirdPartyChannelPayeeBankCode(merchPayPayeeInfo.getThirdPartyChannelPayeeBankCodeFullParam());
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }
        // 刷新收款账号信息
        MerchPayPayGwRequestV2.PayPayeeInfo refreshPayPayeeInfo = refreshMergePayPayee(merchPayMergeInput.getBizCode(), merchPayMergeInput.getThirdPartyChannel());
        if (!Objects.isNull(refreshPayPayeeInfo)) {
            thirdChannelForm.setPayPayeeInfo(refreshPayPayeeInfo);
        }


        // 付款账户信息--重构
        MerchPayPayInfo merchPayPayInfo = merchPayApplyInput.getMerchPayPayInfo();
        if (!Objects.isNull(merchPayPayInfo)) {
            MerchPayPayGwRequestV2.PayPayInfo payPayInfo = new MerchPayPayGwRequestV2.PayPayInfo();
            BeanUtils.copyProperties(merchPayPayInfo, payPayInfo);
            thirdChannelForm.setPayPayInfo(payPayInfo);
        }
        // 刷新付款账号信息
        MerchPayPayGwRequestV2.PayPayInfo payPayInfo = refreshMergePayPay(merchPayMergeInput.getBizCode(), merchPayMergeInput.getThirdPartyChannel());
        if (!Objects.isNull(payPayInfo)) {
            thirdChannelForm.setPayPayInfo(payPayInfo);
        }

        // 用户信息--重构
        MerchPayUserInfo merchPayUserInfo = merchPayApplyInput.getMerchPayUserInfo();
        MerchPayPayGwRequestV2.UserInfo userInfo = new MerchPayPayGwRequestV2.UserInfo();
        userInfo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        userInfo.setCertificateType(merchPayUserInfo.getCertificateType());
        thirdChannelForm.setUserInfo(userInfo);

        return thirdChannelForm;
    }

    /**
     * 构建商户号信息
     *
     * @param merchPayMergeInput
     * @return
     */
    private MerchPayPayGwRequestV2.MerchInfo assemMerchInfo(MerchPayMergeInput merchPayMergeInput) {

        MerchPayPayGwRequestV2.MerchInfo merchInfo = new MerchPayPayGwRequestV2.MerchInfo();
        merchInfo.setMerchId(merchPayMergeInput.getMerchId());
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchPayMergeInput.getMerchantIdInfo()));

        return merchInfo;
    }

    /**
     * 合并出款刷新收款账号
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private String refreshMergePayPayeeCardNo(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayeeInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayeeInfoConfig> channelPayPayeeInfoConfigMap = mergePayConfig.getChannelPayPayeeInfoConfigMap();
        BizCodeInfoConfig.PayPayeeInfoConfig payPayeeInfoConfig = channelPayPayeeInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        return payPayeeInfoConfig.getPayeeCardNo();
    }

    /**
     * 合并出款刷新收款账户信息
     * <p>
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private MerchPayPayGwRequestV2.PayPayeeInfo refreshMergePayPayee(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayeeInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayeeInfoConfig> channelPayPayeeInfoConfigMap = mergePayConfig.getChannelPayPayeeInfoConfigMap();
        BizCodeInfoConfig.PayPayeeInfoConfig payPayeeInfoConfig = channelPayPayeeInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = MerchPayPayGwRequestV2.buildPayPayeeInfoConfig2PayPayeeInfo(payPayeeInfoConfig);
        return payPayeeInfo;
    }

    /**
     * 合并出款刷新收款账户信息
     * <p>
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private MerchPayPayGwRequestV2.PayPayInfo refreshMergePayPay(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayInfoConfig> channelPayPayInfoConfigMap = mergePayConfig.getChannelPayPayInfoConfigMap();
        BizCodeInfoConfig.PayPayInfoConfig payPayInfoConfig = channelPayPayInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        MerchPayPayGwRequestV2.PayPayInfo payPayInfo = MerchPayPayGwRequestV2.buildPayPayeeInfoConfig2PayInfo(payPayInfoConfig);
        return payPayInfo;
    }
}
