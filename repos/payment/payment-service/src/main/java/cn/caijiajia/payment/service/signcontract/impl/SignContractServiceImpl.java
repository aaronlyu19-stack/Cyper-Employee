package cn.caijiajia.payment.service.signcontract.impl;

import cn.caijiajia.payment.client.feign.CardDelegator;
import cn.caijiajia.payment.client.feign.paygw.ISignContractPayGwClient;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractFindPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.SignContractResultQueryPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.SignContractConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.SignContractStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.decision.input.ReSignContractRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ReSignContractRouterOutput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.SignContractSyncResultEventInput;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoInput;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.HisSuccessContractInvalidInput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.ReContractSignInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindOnput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultCallBackOutput;
import cn.caijiajia.payment.domain.bo.signcontract.SyncSignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.SyncSignContractResultOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.SignContractSyncResultHandler;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayUtils;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONAware;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 协议签约服务
 *
 * @date 2021-12-23 17:36
 */
@Service
@Slf4j
public class SignContractServiceImpl implements ISignContractService {

    private static final String CHANNEL_FLAG_FORMAT = "%s_%s";

    private static final String CONTRACT_CHANNEL_FLAG = "1";

    private static final String SPLITER = "_";

    @Autowired
    private ISignContractRepository signContractRepository;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private IEventService eventService;

    @Autowired
    private ISignContractPayGwClient signContractPayGwClient;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private DecisionServiceFactory decisionServiceFactory;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Autowired
    private ThreadPoolTaskExecutor emptyReadExecutor;

    @Autowired
    private PaymentContractInfoConverter paymentContractInfoConverter;

    /**
     * 根据uid，卡号列表，查某个状态签约记录
     *
     * @param uid    用户uid信息
     * @param cardNo 卡号
     * @return 成功状态协议签约记录
     */
    @Override
    public List<SignContractInfoBo> listHbLastUidCardNoSuccess(String uid, String cardNo) {

        QuerySignContractInfoInput querySignContractInfoInput = QuerySignContractInfoInput.builder()
                .uid(uid)
                .cardNo(cardNo)
                .transResultStatusEnum(TransResultStatus.SUCCESS)
                .build();

        // 读取改造点 三
        List<PaymentTransInfo> paymentTransList;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_UID, uid)) {
            log.info("listHbLastUidCardNoSuccess,进入灰度读取新表逻辑,uid:{},cardNo:{}", uid, cardNo);
            paymentTransList = signContractRepository.listContracts(querySignContractInfoInput);
        } else {
            paymentTransList = signContractRepository.listDescLimit(querySignContractInfoInput);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)) {
                log.info("listHbLastUidCardNoSuccess,进入空读逻辑");
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTransList, querySignContractInfoInput));
            }
        }

        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }

        List<SignContractInfoBo> signContractInfoBoList = Lists.newArrayList();
        Set<String> signSuccessChannelSet = Sets.newHashSet();
        for (PaymentTransInfo paymentTrans : paymentTransList) {
            try {
                PaymentTransInfo.Extend extend = paymentTrans.getExtend();
                PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
                if (signContractNoLog != null
                        && !StringUtils.isBlank(signContractNoLog.getShareFund())) {
                    // 过滤资金方共享协议信息
                    continue;
                }
                if (signSuccessChannelSet.contains(paymentTrans.getThirdPartyChannel())) {
                    continue;
                }
                signSuccessChannelSet.add(paymentTrans.getThirdPartyChannel());

                SignContractInfoBo signContractInfoBo = mapPaymentTransInfo2SignContractInfoBo(paymentTrans);
                signContractInfoBoList.add(signContractInfoBo);
            } catch (Exception e) {
                log.warn("listUidCardNoStatus mapToSignContractInfoBo error orderNo={}", paymentTrans.getOrderNo(), e);
            }
        }

        return signContractInfoBoList;
    }


    @Override
    public List<SignContractInfoBo> listUidCardNoStatus(String uid, List<String> cardNoList, TransResultStatus statusEnum) {
        // 读取改造点 四
        List<PaymentTrans> paymentTransList;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_UID,uid)
                && TransResultStatus.SUCCESS.equals(statusEnum)) {
            log.info("listUidCardNoStatus,进入灰度读取新表逻辑，uid:{}", uid);
            paymentTransList = signContractRepository.listUidCardNoStatusNew(uid, cardNoList, statusEnum);
        } else {
            paymentTransList = signContractRepository.listUidCardNoStatus(uid, cardNoList, statusEnum);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING) && TransResultStatus.SUCCESS.equals(statusEnum)) {
                log.info("listUidCardNoStatus,进入双读逻辑，uid:{}", uid);
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTransList, uid, cardNoList, statusEnum));
            }
        }

        if (CollectionUtils.isEmpty(paymentTransList)) {
            return Lists.newArrayList();
        }

        List<SignContractInfoBo> signContractInfoBoList = Lists.newArrayList();
        for (PaymentTrans paymentTrans : paymentTransList) {
            try {
                SignContractInfoBo signContractInfoBo = mapToSignContractInfoBo(paymentTrans);
                signContractInfoBoList.add(signContractInfoBo);
            } catch (Exception e) {
                log.warn("listUidCardNoStatus mapToSignContractInfoBo error orderNo={}", paymentTrans.getOrderNo(), e);
            }
        }

        return signContractInfoBoList;
    }

    @Override
    public List<SignContractInfoOutput> list(QuerySignContractInfoInput querySignContractInfoInput) {

        String cardId = querySignContractInfoInput.getCardId();
        if (StringUtils.isNotBlank(cardId)) {
            // 根据 cardId 到 card 查询 cardNo
            CardInfo cardInfo = getCardInfo(cardId, querySignContractInfoInput.getUid());
            if (Objects.isNull(cardInfo)) {
                log.info("card info not exist cardId={}", cardId);
                return Lists.newArrayList();
            }
            querySignContractInfoInput.setCardNo(cardInfo.getCardNo());
        }
        // 读取改造点 二
        List<PaymentTransInfo> paymentTransInfoList;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_UID, querySignContractInfoInput.getUid())
                && TransResultStatus.SUCCESS.equals(querySignContractInfoInput.getTransResultStatusEnum())) {
            log.info("list,进入灰度读取新表逻辑，input:{}", JSON.toJSONString(querySignContractInfoInput));
            paymentTransInfoList = signContractRepository.listContracts(querySignContractInfoInput);
        } else {
            paymentTransInfoList = signContractRepository.listDescLimit(querySignContractInfoInput);
            if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)
                    && TransResultStatus.SUCCESS.equals(querySignContractInfoInput.getTransResultStatusEnum())) {
                log.info("list,进入双读逻辑，input:{}", JSON.toJSONString(querySignContractInfoInput));
                emptyReadExecutor.execute(() -> compareContractInfo(paymentTransInfoList, querySignContractInfoInput));
            }
        }

        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return Lists.newArrayList();
        }
        Map<String, SignContractInfoOutput> channelSignInfoMap = Maps.newHashMap();
        for (PaymentTransInfo paymentTransInfo : paymentTransInfoList) {
            // 每个渠道取最近一次签约记录
            String channelCardNo = StringUtils.join(paymentTransInfo.getThirdPartyChannel(), "-", paymentTransInfo.getCardNo());
            if (channelSignInfoMap.containsKey(channelCardNo)) {
                continue;
            }

            try {
                SignContractInfoOutput signContractInfoOutput = SignContractInfoOutput.mapToPaymentTransInfo2This(paymentTransInfo);
                channelSignInfoMap.put(channelCardNo, signContractInfoOutput);
            } catch (Exception e) {
                log.warn("listUidOrCardNoStatus mapToSignContractInfoBo error orderNo={}", paymentTransInfo.getOrderNo(), e);
            }
        }

        // 异步查询并更新支付宝签约结果
        this.syncAlipaySignResult(paymentTransInfoList);

        return Lists.newArrayList(channelSignInfoMap.values());
    }

    @Override
    public SignContractInfoBo getUidCardNoChannelStatus(EntityTypeEnum entityTypeEnum, String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum) {
        PaymentTransInfo paymentTransInfo;
        if (mulEntityDataShardingTableService.useXdDataTable(entityTypeEnum)) {
            // 小贷
            paymentTransInfo = signContractRepository.getUidCardNoChannelStatus(null, cardNo, thirdPartyChannel, statusEnum);
        } else {
            // 读取改造点 一 bizflow流程读取  灰度渠道
            // 不是查询成功态就走老逻辑
            if(paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_QUERY_GRAY_CHANNEL, thirdPartyChannel.name()) && statusEnum.equals(TransResultStatus.SUCCESS)){
                log.info("getUidCardNoChannelStatus,进入灰度读取新表逻辑，uid:{},cardNo:{}", uid,cardNo);
                paymentTransInfo = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, thirdPartyChannel, statusEnum);
            }else{
                paymentTransInfo = signContractRepository.getUidCardNoChannelStatus(uid, cardNo, thirdPartyChannel, statusEnum);
                if(paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_EMPTY_READING)){
                    log.info("getUidCardNoChannelStatus,进入空读逻辑");
                    emptyReadExecutor.execute(() -> compareContractInfo(paymentTransInfo, uid, cardNo, thirdPartyChannel, statusEnum));
                }
            }
        }
        if (Objects.isNull(paymentTransInfo)) {
            return null;
        }

        SignContractInfoBo signContractInfoBo = SignContractInfoBo.mapToPaymentTransInfo2This(paymentTransInfo);
        signContractInfoBo.setUid(uid);
        return signContractInfoBo;
    }

    @Override
    public GenerateContractNoOutput generateContractNo(GenerateContractNoInput generateContractNoInput) {
        Args.notNull(generateContractNoInput, "generateContractNoInput");
        Args.notNull(generateContractNoInput.getPayChannelEnum(), "generateContractNoInput.getPayChannelEnum");

        String contractNo = validationSequenceService.getValidationSerialNo(generateContractNoInput.getPayChannelEnum().name());

        GenerateContractNoOutput generateContractNoOutput = GenerateContractNoOutput.builder()
                .contractNo(contractNo)
                .build();
        return generateContractNoOutput;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public SignContractResultBo sdkPreSignContract(SignContractInput signContractInput) {

        // 1.落INIT payment_trans及trans_log
        PaymentTransInfo paymentTransInfo = buildContractSignPaymentTrans(signContractInput);
        paymentTransRepository.insert(paymentTransInfo, TransType.SIGN_CONTRACT, AsyncFlag.SYNC);

        TransLogInfo transLogInfo = buildContractSignTransLog(signContractInput);
        transLogInfo.setOrderNo(paymentTransInfo.getOrderNo());
        transLogRepository.insertSelective(transLogInfo);

        // 2.落同步签约结果 event
        SignContractSyncResultEventInput eventInput = SignContractSyncResultEventInput.builder()
                .orderNo(paymentTransInfo.getOrderNo())
                .thirdPartyChannelEnum(signContractInput.getThirdPartyChannel())
                .build();
        // next handle time 延迟时长
        SignContractConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getSignContractConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig != null) {
            Integer nextHandleTimeDelayTime = thirdPartyChannelConfig.getNextHandleTimeDelayTime();
            if (nextHandleTimeDelayTime > 0) {
                eventInput.setNextHandleTimeDelayTime(nextHandleTimeDelayTime);
            }
        }
        Event event = SignContractSyncResultHandler.buildEvent(eventInput);
        eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);

        SignContractResultBo signContractOutput = SignContractResultBo.builder()
                .contractNo(signContractInput.getContractNo())
                .transResultStatusEnum(TransResultStatus.INIT)
                .build();
        return signContractOutput;
    }

    @Override
    public SignContractResultBo resultQuery(QuerySignContractResultInput querySignContractResultInput) {

        // 1.DB签约记录
        PaymentTransInfo sourcePaymentTransInfo = paymentTransService.getByOrderNo(querySignContractResultInput.getOrderNo());
        if (sourcePaymentTransInfo == null) {
            SignContractResultBo signContractResultBo = new SignContractResultBo();
            signContractResultBo.setTransResultStatusEnum(TransResultStatus.NOT_FOUND);
            return signContractResultBo;
        }
        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(sourcePaymentTransInfo.getResult()))) {
            // 终态
            SignContractResultBo signContractResultBo = SignContractResultBo.buildPaymentTransInfoMapToThis(sourcePaymentTransInfo);
            return signContractResultBo;
        }

        // 2.从支付渠道查询签约结果
        SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = buildSignContractResultQueryPayGwRequest(sourcePaymentTransInfo);
        SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse = signContractPayGwClient.resultQuery(signContractResultQueryPayGwRequest);

        // 4.刷新交易结果
        refreshSignContractStatus(signContractResultQueryPayGwResponse, sourcePaymentTransInfo);

        // 5.签约结果处理，终态时更新 payment_trans 及 trans_log 表中签约结果
        if (Objects.isNull(signContractResultQueryPayGwResponse)
                || !PayUtils.isFinalStatus(signContractResultQueryPayGwResponse.getTransResultStatusEnum())) {
            // 非终态
            SignContractResultBo signContractResultBo = SignContractResultBo.buildPaymentTransInfoMapToThis(sourcePaymentTransInfo);
            return signContractResultBo;
        }
        // 终态
        if (updateSignContractResult(querySignContractResultInput.getOrderNo(), querySignContractResultInput.getThirdPartyChannel(), signContractResultQueryPayGwResponse, sourcePaymentTransInfo) > 0) {
            // update 成功
            SignContractResultBo signContractResultBo = new SignContractResultBo();
            signContractResultBo.setTransResultStatusEnum(signContractResultQueryPayGwResponse.getTransResultStatusEnum());
            signContractResultBo.setMessage(signContractResultQueryPayGwResponse.getThirdPartyMessage());
            signContractResultBo.setCode(signContractResultQueryPayGwResponse.getThirdPartyCode());
            signContractResultBo.setThirdPartySerial(signContractResultQueryPayGwResponse.getThirdPartySerial());
            return signContractResultBo;
        }

        SignContractResultBo signContractResultBo = SignContractResultBo.buildPaymentTransInfoMapToThis(sourcePaymentTransInfo);
        return signContractResultBo;
    }

    /**
     * bean 转换，paymentTransInfo 2 SignContractInfoBo
     * @param paymentTransInfo
     * @return
     */
    private SignContractInfoBo mapPaymentTransInfo2SignContractInfoBo(PaymentTransInfo paymentTransInfo) {
        SignContractInfoBo signContractInfoBo = SignContractInfoBo.mapToPaymentTransInfo2This(paymentTransInfo);

        String realChannelFlag = String.format(CHANNEL_FLAG_FORMAT, paymentTransInfo.getThirdPartyChannel(), CONTRACT_CHANNEL_FLAG);
        String realChannelStr = paymentConfigs.getFlagChannelMap().get(realChannelFlag);
        ValidationChannel realChannel = Enums.getIfPresent(ValidationChannel.class, realChannelStr).toJavaUtil()
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ENUM_TYPE_TRANSFORM_FAIL, realChannelStr));
        signContractInfoBo.setSignContractChannelEnum(realChannel);
        return signContractInfoBo;
    }

    private void syncAlipaySignResult(List<PaymentTransInfo> paymentTransInfos) {
        String uid = paymentTransInfos.get(0).getUid();
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ASYNC_GET_ALIPAY_SIGN_RESULT_SWITCH, uid)) {
            log.debug("未开启异步获取支付宝签约结果开关");
            return;
        }

        try {
            taskExecutor.execute(() -> this.getAndUpdateAlipaySignResult(paymentTransInfos));
        }
        catch (Exception e) {
            log.warn("异步获取支付宝签约结果异常", e);
        }
    }

    private void getAndUpdateAlipaySignResult(List<PaymentTransInfo> paymentTransInfos) {
        List<PaymentTransInfo> alipaySignTransList = paymentTransInfos.parallelStream()
                .filter(e -> ThirdPartyChannel.ALIPAY.name().equals(e.getThirdPartyChannel()))
                .collect(Collectors.toList());
		if (CollectionUtils.isEmpty(alipaySignTransList)) {
            log.debug("无支付宝签约记录！不执行重新同步操作");
			return;
		}

        // 签约成功的记录（按时间倒排）
        List<PaymentTransInfo> successSignTrans = alipaySignTransList.stream()
                .filter(e -> TransResultStatus.SUCCESS.name().equals(e.getResult()))
                .sorted(Comparator.comparing(PaymentTransInfo::getFinishAt).reversed())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(successSignTrans)) {
            log.debug("无支付宝签约成功记录！不执行重新同步操作");
            return;
        }

        boolean existTodayUpdatedAlipaySignTrans = alipaySignTransList.parallelStream()
                .anyMatch(e -> e.getUpdatedAt().after(DateUtil.getStartTimeOfDay(new Date())));
        if (existTodayUpdatedAlipaySignTrans) {
            log.debug("当日已存在支付宝签约成功记录！不执行重新同步操作");
            return;
        }
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ASYNC_GET_ALIPAY_SIGN_RESULT_DRY_RUN_SWITCH)) {
            log.info("异步获取支付宝签约记录操作空跑！");
            return;
        }

        // 当日无签约记录（以更新时间计），则发起异步查询签约状态
        log.debug("执行重新同步支付宝签约结果");
        PaymentTransInfo latestSuccessSignTrans = successSignTrans.get(0);
        SignContractResultQueryPayGwRequest signResultQueryReq = buildSignContractResultQueryPayGwRequest(latestSuccessSignTrans);
        SignContractResultQueryPayGwResponse signResultQueryResp = signContractPayGwClient.resultQuery(signResultQueryReq);
        this.setUpdatedSourceTag(signResultQueryResp);

        if (Objects.nonNull(signResultQueryResp) && TransResultStatus.SUCCESS.equals(signResultQueryResp.getTransResultStatusEnum())) {
            // 签约成功直接刷新 payment_trans 表中签约结果
            this.updateSignPaymentTransInfo(latestSuccessSignTrans.getOrderNo(), ThirdPartyChannel.ALIPAY, signResultQueryResp, latestSuccessSignTrans);

        } else if (Objects.nonNull(signResultQueryResp) && TransResultStatus.FAILED.equals(signResultQueryResp.getTransResultStatusEnum())){
            // 签约失败更新 payment_trans 表中所有签约成功的过期记录
            // todo-yude: 新表中如果有过期的成功记录是不是也要删除
            this.updateSignPaymentTransInfoFail(successSignTrans, signResultQueryResp);

        } else {
            // 非终态无需操作
        }
    }

    private void setUpdatedSourceTag(SignContractResultQueryPayGwResponse signResultQueryResp) {
		if (signResultQueryResp == null) {
			return;
		}

        // 设置更新标记（标识由查询触发的异步更新）
        JSONObject extend = Optional.ofNullable(signResultQueryResp.getExtend()).orElse(new JSONObject());
        extend.put("updatedSource", "ASYNC_QUERY_SIGN_RESULT");
        signResultQueryResp.setExtend(extend);
    }

    @Override
    public SignContractResultBo resultQueryChannel(QuerySignContractResultInput querySignContractResultInput, boolean needRefreshSignContractInfo) {

        SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = buildSignContractResultQueryPayGwRequest(querySignContractResultInput);

        SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse = signContractPayGwClient.resultQuery(signContractResultQueryPayGwRequest);
        if (Objects.isNull(signContractResultQueryPayGwResponse)) {
            return null;
        }

        // 刷新协议号
        if (TransResultStatus.SUCCESS.equals(signContractResultQueryPayGwResponse.getTransResultStatusEnum())
                && needRefreshSignContractInfo) {
            PaymentTransInfo.SignContractNoLog signContractNoLog = querySignContractResultInput.getSignContractNoLog();
            String channelContractNo = signContractResultQueryPayGwResponse.getContractNo();
            if (!StringUtils.isBlank(channelContractNo)
                    && !signContractNoLog.getContractNo().equals(channelContractNo)) {
                PaymentTransInfo sourcePaymentTransDB = paymentTransService.getByOrderNo(querySignContractResultInput.getOrderNo());
                updateSignContractResult(querySignContractResultInput.getOrderNo(), querySignContractResultInput.getThirdPartyChannel(), signContractResultQueryPayGwResponse, sourcePaymentTransDB);
            }
        }

        SignContractResultBo signContractResultBo = mapResultQueryPayGwResponse2SignContractResultBo(signContractResultQueryPayGwResponse);
        return signContractResultBo;
    }

    @Override
    public SignContractResultCallBackOutput resultCallBack(SignContractResultCallBackInput signContractResultCallBackInput) {
        // 1.关键参数校验
        if (StringUtils.isBlank(signContractResultCallBackInput.getThirdPartyMerchSerial())) {
            SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
            signContractResultCallBackOutput.initCallBackFailed("key param not blank");
            return signContractResultCallBackOutput;
        }
        if (!PayUtils.isFinalStatus(signContractResultCallBackInput.getThirdPartyResult())) {
            // 非终态
            SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
            signContractResultCallBackOutput.initCallBackFailed("result unknown");
            return signContractResultCallBackOutput;
        }

        // 2.交易查询
        PaymentTransInfo sourcePaymentTrans = paymentTransService.getByMerchSerialChannelTransType(signContractResultCallBackInput.getThirdPartyMerchSerial(), signContractResultCallBackInput.getThirdPartyChannel(), TransType.SIGN_CONTRACT);
        if (Objects.isNull(sourcePaymentTrans)) {
            // 交易不存在
            SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
            signContractResultCallBackOutput.initCallBackNotFound(null);
            return signContractResultCallBackOutput;
        }
        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(sourcePaymentTrans.getResult()))) {
            // 交易已终态
            SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
            signContractResultCallBackOutput.initCallBackSuccess(null);
            return signContractResultCallBackOutput;
        }

        // 3.更新交易结果
        SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse = new SignContractResultQueryPayGwResponse();
        signContractResultQueryPayGwResponse.setTransResultStatusEnum(signContractResultCallBackInput.getThirdPartyResult());
        String contractNo = signContractResultCallBackInput.getContractNo();
        if (!StringUtils.isBlank(contractNo)) {
            signContractResultQueryPayGwResponse.setContractNo(contractNo);
        }
        signContractResultQueryPayGwResponse.setExtend(signContractResultCallBackInput.getExtend());
        signContractResultQueryPayGwResponse.setThirdPartyMessage(signContractResultCallBackInput.getThirdPartyMessage());
        if (updateSignContractResult(sourcePaymentTrans.getOrderNo(), signContractResultCallBackInput.getThirdPartyChannel(), signContractResultQueryPayGwResponse, sourcePaymentTrans) > 0) {
            SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
            signContractResultCallBackOutput.initCallBackSuccess(null);
            return signContractResultCallBackOutput;
        }

        SignContractResultCallBackOutput signContractResultCallBackOutput = new SignContractResultCallBackOutput();
        signContractResultCallBackOutput.initCallBackFailed(null);
        return signContractResultCallBackOutput;
    }

    @Override
    public SyncSignContractResultOutput syncSignResult(SyncSignContractResultInput syncSignContractResultInput) {

        // 待同步任务
        List<Long> idList = syncSignContractResultInput.getIdList();
        SyncSignContractResultOutput syncSignContractResultOutput = new SyncSignContractResultOutput();
        if (CollectionUtils.isEmpty(idList)) {
            return syncSignContractResultOutput;
        }

        long startSyncDBTime = System.currentTimeMillis();
        List<PaymentTransInfo> paymentTransInfoList = paymentTransRepository.listIdIn(idList);
        long endSyncDBTime = System.currentTimeMillis();
        log.info("syncSignResult startId={}, executeTime={}", syncSignContractResultInput.getStartId(), (endSyncDBTime - startSyncDBTime));
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return syncSignContractResultOutput;
        }

        long startSyncChannelTime = System.currentTimeMillis();
        paymentTransInfoList.forEach(paymentTransInfo -> {
            try {
                SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = buildSignContractResultSyncGwRequest(paymentTransInfo);
                SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse = signContractPayGwClient.resultQuery(signContractResultQueryPayGwRequest);

                // 更新签约状态
                if (!Objects.isNull(signContractResultQueryPayGwResponse)
                        && TransResultStatus.ABORTED.equals(signContractResultQueryPayGwResponse.getTransResultStatusEnum())) {
                    updateAbortedSignContractResult(paymentTransInfo.getOrderNo(), ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()), signContractResultQueryPayGwResponse);
                }
            } catch (Exception e) {
                log.warn("syncSignResult error id={}", paymentTransInfo.getId(), e);
            }
        });
        long endSyncChannelTime = System.currentTimeMillis();
        log.info("syncSignResult startId={}, channel executeTime={}", syncSignContractResultInput.getStartId(), (endSyncChannelTime - startSyncChannelTime));
        return syncSignContractResultOutput;
    }

    @Override
    public SignContractFindOnput find(SignContractFindInput signContractFindInput) {
        SignContractFindPayGwRequest signContractFindGwRequest = buildSignContractFindGwRequest(signContractFindInput);

        SignContractFindPayGwResponse signContractSyncPayGwResponse = signContractPayGwClient.find(signContractFindGwRequest);

        SignContractFindOnput signContractFindOnput = new SignContractFindOnput();
        signContractFindOnput.setThirdPartyCode(signContractSyncPayGwResponse.getThirdPartyCode());
        signContractFindOnput.setThirdPartyMessage(signContractSyncPayGwResponse.getThirdPartyMessage());
        signContractFindOnput.setContractNo(signContractSyncPayGwResponse.getContractNo());
        return signContractFindOnput;
    }

    /**
     * 协议签约添加重新签约标记
     * 是否重新签约，策略会根据扣款失败原因返回是否需要重新签约标记
     * 1.参数校验
     * 2.重新签约策略
     * 3.重新签约，更新协议签约记录对应重新签约标记
     *
     * @param reContractSignInput 添加重新签约标记入参
     */
    public void addReContractSignFlag(ReContractSignInput reContractSignInput) {
        // 协议签约记录
        PaymentTransInfo paymentTransInfo = paymentTransService.getByOrderNo(reContractSignInput.getSignContractOrderNo());
        if (paymentTransInfo == null) {
            return;
        }

        // 1.业务校验
        boolean needAddReSignContractFlag = needAddReSignContractFlagRuleValid(reContractSignInput, paymentTransInfo);
        if (!needAddReSignContractFlag) {
            // 不需要添加重新签约标记
            return;
        }

        // 2.重新签约策略
        ReSignContractRouterInput reSignContractRouterInput = reContractSignInput.map2ReSignContractRouterInput();
        ReSignContractRouterOutput reSignContractRouterOutput = decisionServiceFactory.getReSignContractDecisionService().execute(reSignContractRouterInput);
        if (reSignContractRouterOutput == null
                || StringUtils.isBlank(reSignContractRouterOutput.getSignContractOrderNo())
                || !reSignContractRouterOutput.isReSignContract()) {
            // 不需要重新签约
            return;
        }

        // 3.重新签约，更新协议签约记录对应重新签约标记
        refreshNeedReSignFlag(paymentTransInfo, reSignContractRouterOutput);
    }

    /**
     * 废弃成功状态协议签约记录
     *
     * @param hisSuccessContractInvalidInput
     */
    public int hisSuccessContractInvalid(HisSuccessContractInvalidInput hisSuccessContractInvalidInput) {
        if (hisSuccessContractInvalidInput == null
                || StringUtils.isAnyBlank(hisSuccessContractInvalidInput.getUid(), hisSuccessContractInvalidInput.getCardNo(), hisSuccessContractInvalidInput.getThirdPartyChannel())) {
            return 0;
        }

        // 协议签约成功记录
        QuerySignContractInfoInput querySignContractInfoInput = QuerySignContractInfoInput.builder()
                .transResultStatusEnum(TransResultStatus.SUCCESS)
                .uid(hisSuccessContractInvalidInput.getUid())
                .cardNo(hisSuccessContractInvalidInput.getCardNo())
                .thirdPartyChannel(hisSuccessContractInvalidInput.getThirdPartyChannel())
                .build();
        List<PaymentTransInfo> channelSuccessSignContractList = signContractRepository.listDescLimit(querySignContractInfoInput);
        if (CollectionUtils.isEmpty(channelSuccessSignContractList) || channelSuccessSignContractList.size() <= 1) {
            return 0;
        }

        Optional<PaymentTransInfo> currentSignContractInfoOpt = channelSuccessSignContractList.stream()
                .filter(signContract -> signContract.getOrderNo().equals(hisSuccessContractInvalidInput.getCurrentSignContractOrderNo()))
                .findFirst();
        if (!currentSignContractInfoOpt.isPresent()) {
            return 0;
        }

        PaymentTransInfo currentSignContractInfo = currentSignContractInfoOpt.get();
        List<String> invlidOrderNoList = channelSuccessSignContractList.stream()
                .filter(signContract -> !currentSignContractInfo.getOrderNo().equals(signContract.getOrderNo()) && signContract.getCreatedAt().before(currentSignContractInfo.getCreatedAt()))
                .map(PaymentTransInfo::getOrderNo)
                .collect(Collectors.toList());
        return signContractRepository.abortSignContract(invlidOrderNoList, currentSignContractInfo.getThirdPartyChannel());
    }

    /**
     * 数据持久化
     * 重新签约记录
     *
     * @param paymentTransInfo      成功签约记录
     * @param reSignContractRouterOutput 重新签约策略输出结果
     * @return 影响行数
     */
    private int refreshNeedReSignFlag(PaymentTransInfo paymentTransInfo, ReSignContractRouterOutput reSignContractRouterOutput) {
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        if (signContractNoLog == null) {
            signContractNoLog = new PaymentTransInfo.SignContractNoLog();
            extend.setSignContractNoLog(signContractNoLog);
        }
        // 需要重新签约
        signContractNoLog.setNeedReSignFlag(reSignContractRouterOutput.isReSignContract());

        // 持久化
        PaymentTransInfo record = new PaymentTransInfo();
        record.setOrderNo(paymentTransInfo.getOrderNo());
        record.setExtend(extend);
        return paymentTransRepository.updateByPrimaryKeySelective(record);
    }

    /**
     * 是否需要添加重新签约标记规则校验
     * 1.协议签约记录存在
     * 2.协议签约记录为成功状态
     * 3.协议签约记录对应待重新签约标记为false，重新签约后会更新该标记为false
     *
     * @param reContractSignInput 重新签约请求
     * @return false:不需要添加,true:需要添加
     */
    private boolean needAddReSignContractFlagRuleValid(ReContractSignInput reContractSignInput, PaymentTransInfo paymentTransInfo) {
        if (!StringUtils.equals(paymentTransInfo.getThirdPartyChannel(), reContractSignInput.getThirdPartyChannel())) {
            // 渠道错误
            return false;
        }

        PaymentTransInfo.Extend extend = paymentTransInfo.getExtend();
        boolean needReSignFlag = false;
        if (extend != null && extend.getSignContractNoLog() != null) {
            // 重新签约标记
            PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
            needReSignFlag = signContractNoLog.getNeedReSignFlag();
        }
        if (TransResultStatus.SUCCESS.name().equals(paymentTransInfo.getResult())
                && !needReSignFlag) {
            // 签约成功 且 需要重新签约标记为false，则不需要重新打标
            return true;
        }

        return false;
    }

    /**
     * 将签约结果同步到payment_trans, trans_log
     *
     * @param orderNo
     * @param thirdPartyChannel
     * @param signContractResultQueryPayGwResponse
     * @param sourcePaymentTransInfo：当前DB中paymentTransInfo
     *
     * @return
     */
    private int updateSignContractResult(String orderNo, ThirdPartyChannel thirdPartyChannel, SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse, PaymentTransInfo sourcePaymentTransInfo) {
        Args.notBlank(orderNo, "orderNo");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        // update trans_log
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name());
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setResult(signContractResultQueryPayGwResponse.getTransResultStatusEnum());
        transLogInfo.setMessage(signContractResultQueryPayGwResponse.getThirdPartyMessage());
        transLogInfo.setThirdPartySerial(signContractResultQueryPayGwResponse.getThirdPartySerial());
        try {
            if (!StringUtils.isBlank(signContractResultQueryPayGwResponse.getThirdPartyCode())) {
                transLogInfo.setCode(Integer.valueOf(signContractResultQueryPayGwResponse.getThirdPartyCode()));
            }
        } catch (Exception e) {
            log.info("updateSignContractResult data format error return code={}", signContractResultQueryPayGwResponse.getThirdPartyCode(), e);
        }
        if (transLogRepository.updateByExampleSelective(transLogInfo, example) > 0) {
            // update payment_trans
            return this.updateSignPaymentTransInfo(orderNo, thirdPartyChannel, signContractResultQueryPayGwResponse, sourcePaymentTransInfo);
        }

        return 0;
    }

    private int updateSignPaymentTransInfo(String orderNo, ThirdPartyChannel thirdPartyChannel, SignContractResultQueryPayGwResponse signResultQueryResp, PaymentTransInfo sourcePaymentTransInfo) {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setOrderNo(orderNo);
        paymentTransInfo.setResult(signResultQueryResp.getTransResultStatusEnum().name());
        paymentTransInfo.setThirdPartyChannel(thirdPartyChannel.name());
        paymentTransInfo.setThirdPartyMessage(signResultQueryResp.getThirdPartyMessage());
        paymentTransInfo.setThirdPartySerial(signResultQueryResp.getThirdPartySerial());
        PaymentTransInfo.Extend extend = sourcePaymentTransInfo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        if (Objects.isNull(signContractNoLog)) {
            signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        }
        if (!StringUtils.isBlank(signResultQueryResp.getContractNo())) {
            if (!signResultQueryResp.getContractNo().equals(signContractNoLog.getContractNo())) {
                // 更新协议号
                signContractNoLog.setContractNo(signResultQueryResp.getContractNo());
            }
        }
        if (!Objects.isNull(signResultQueryResp.getExtend())) {
            signContractNoLog.setExtend(JSONObject.toJSONString(signResultQueryResp.getExtend()));
        }
        extend.setSignContractNoLog(signContractNoLog);
        paymentTransInfo.setExtend(extend);
        paymentTransInfo.setUpdatedAt(new Date());
        return paymentTransRepository.updateByPrimaryKeySelective(paymentTransInfo);
    }

    private int updateSignPaymentTransInfoFail(List<PaymentTransInfo> successSignTransInfos, SignContractResultQueryPayGwResponse signResultQueryResp) {
		if (CollectionUtils.isEmpty(successSignTransInfos)) {
			return 0;
		}

        String respExtend = Optional.ofNullable(signResultQueryResp.getExtend()).map(JSONAware::toJSONString).orElse(null);
        String transResult = signResultQueryResp.getTransResultStatusEnum().name();
        String thirdPartyMessage = signResultQueryResp.getThirdPartyMessage();

        List<PaymentTransInfo> updatedSignTransInfoList = successSignTransInfos.parallelStream()
                .map(e -> {
                    // 更新扩展信息
                    PaymentTransInfo.Extend extend = e.fetchExtend();
                    PaymentTransInfo.SignContractNoLog signContractNoLog =
                            Optional.ofNullable(extend.getSignContractNoLog())
                                    .orElse(new PaymentTransInfo.SignContractNoLog());
                    signContractNoLog.setExtend(respExtend);
                    extend.setSignContractNoLog(signContractNoLog);

                    PaymentTransInfo updatedSignTransInfo = new PaymentTransInfo();
                    updatedSignTransInfo.setOrderNo(e.getOrderNo());
                    updatedSignTransInfo.setResult(transResult);
                    updatedSignTransInfo.setThirdPartyMessage(thirdPartyMessage);
                    updatedSignTransInfo.setExtend(extend);
                    return updatedSignTransInfo;
                })
                .collect(Collectors.toList());

        return paymentTransRepository.updatePaymentTransInfoListByOrderNo(updatedSignTransInfoList);
    }

    /**
     * 将签约结果更新未废弃状态
     *
     * @param orderNo
     * @param thirdPartyChannel
     * @param signContractResultQueryPayGwResponse
     * @return
     */
    private int updateAbortedSignContractResult(String orderNo, ThirdPartyChannel thirdPartyChannel, SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse) {
        Args.notBlank(orderNo, "orderNo");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        // update trans_log
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andTransTypeEqualTo(TransType.SIGN_CONTRACT.name())
                .andResultEqualTo(TransResultStatus.SUCCESS.name())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name());
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setResult(signContractResultQueryPayGwResponse.getTransResultStatusEnum());
        transLogInfo.setMessage(signContractResultQueryPayGwResponse.getThirdPartyMessage());
        transLogRepository.updateByExampleSelective(transLogInfo, example);

        // update payement_trans
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setResult(signContractResultQueryPayGwResponse.getTransResultStatusEnum().name());
        paymentTransInfo.setThirdPartyMessage(signContractResultQueryPayGwResponse.getThirdPartyMessage());
        return paymentTransRepository.updateResultStatusOrderNoTransType(orderNo, TransType.SIGN_CONTRACT, TransResultStatus.SUCCESS, paymentTransInfo);
    }

    private SignContractInfoBo mapToSignContractInfoBo(PaymentTrans paymentTrans) {
        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();

        signContractInfoBo.setUid(paymentTrans.getUid());
        signContractInfoBo.setCardNo(paymentTrans.getCardNo());
        signContractInfoBo.setMobile(paymentTrans.getMobile());

        String realChannelFlag = String.format(CHANNEL_FLAG_FORMAT, paymentTrans.getThirdPartyChannel(), CONTRACT_CHANNEL_FLAG);
        String realChannelStr = paymentConfigs.getFlagChannelMap().get(realChannelFlag);
        ValidationChannel realChannel = Enums.getIfPresent(ValidationChannel.class, realChannelStr).toJavaUtil()
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ENUM_TYPE_TRANSFORM_FAIL, realChannelStr));
        signContractInfoBo.setSignContractChannelEnum(realChannel);
        signContractInfoBo.setCreatedAt(paymentTrans.getCreatedAt());

        return signContractInfoBo;
    }

    private PaymentTransInfo buildContractSignPaymentTrans(SignContractInput signContractInput) {
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(validationSequenceService.getValidationSerialNo());
        if (!StringUtils.isBlank(signContractInput.getBizSerial())) {
            paymentTransBo.setBizSerial(signContractInput.getBizSerial());
        }
        paymentTransBo.setBizCode(signContractInput.getBizCode());
        paymentTransBo.setResult(TransResultStatus.INIT.toString());
        paymentTransBo.setChannelList(StringUtils.join(signContractInput.getThirdPartyChannel().name(), "|"));
        paymentTransBo.setUid(signContractInput.getUid());
        paymentTransBo.setThirdPartyChannel(signContractInput.getThirdPartyChannel().name());
        paymentTransBo.setRealChannel(signContractInput.getThirdPartyChannel());
        paymentTransBo.setThirdPartyMerchId(signContractInput.getThirdPartyMerchId());
        paymentTransBo.setThirdPartyMerchDay(signContractInput.getApplyDate());
        paymentTransBo.setThirdPartyMerchSerial(signContractInput.getContractNo());
        paymentTransBo.setCreatedAt(signContractInput.getApplyDate());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        if (Objects.isNull(signContractNoLog)) {
            signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        }
        // 协议号
        signContractNoLog.setContractNo(signContractInput.getContractNo());
        if (!Objects.isNull(signContractInput.getFromScene())) {
            signContractNoLog.setFromScene(signContractInput.getFromScene());
        }
        if (!StringUtils.isBlank(signContractInput.getPersonalProductCode())) {
            signContractNoLog.setPersonalProductCode(signContractInput.getPersonalProductCode());
        }
        if (!StringUtils.isBlank(signContractInput.getSignScene())) {
            signContractNoLog.setSignScene(signContractInput.getSignScene());
        }
        if (!StringUtils.isBlank(signContractInput.getThirdPartyAppId())) {
            signContractNoLog.setAppId(signContractInput.getThirdPartyAppId());
        }
        extend.setSignContractNoLog(signContractNoLog);
        // 保存场景信息
        paymentTransBo.setExtend(extend);
        paymentTransBo.setTransactionChannelSource(signContractInput.getTransactionChannelSource());
        paymentTransBo.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTransBo.setAsyncFlag(AsyncFlag.SYNC);

        if (!StringUtils.isBlank(signContractInput.getCertificateNo())) {
            if (Objects.isNull(signContractInput.getCertificateTypeEnum())) {
                signContractInput.setCertificateTypeEnum(CertificateType.ID_CARD);
            }
            paymentTransBo.setCertificateType(signContractInput.getCertificateTypeEnum().name());
            paymentTransBo.setCertificateNo(signContractInput.getCertificateNo());
            paymentTransBo.setName(signContractInput.getUserNamePersonas());
        }
        return paymentTransBo;
    }

    private TransLogInfo buildContractSignTransLog(SignContractInput signContractInput) {
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(UUID.randomUUID().toString());

        if (!StringUtils.isBlank(signContractInput.getBizSerial())) {
            transLogInfo.setBizSerial(signContractInput.getBizSerial());
        }
        transLogInfo.setTransType(TransType.SIGN_CONTRACT);
        transLogInfo.setUid(signContractInput.getUid());
        transLogInfo.setBizCode(signContractInput.getBizCode());
        transLogInfo.setThirdPartyChannel(signContractInput.getThirdPartyChannel().name());
        transLogInfo.setRealChannel(signContractInput.getThirdPartyChannel());
        transLogInfo.setMerchDate(signContractInput.getApplyDate());
        transLogInfo.setMerchId(signContractInput.getThirdPartyMerchId());
        transLogInfo.setMerchSerial(signContractInput.getContractNo());
        transLogInfo.setResult(TransResultStatus.INIT);
        transLogInfo.setTransactionChannelSource(signContractInput.getTransactionChannelSource());
        return transLogInfo;
    }

    /**
     * 刷新代扣响应结果
     *
     * @param signContractResultQueryPayGwResponse
     * @param sourcePaymentTransInfo
     * @return
     */
    private void refreshSignContractStatus(SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse, PaymentTransInfo sourcePaymentTransInfo) {
        if (Objects.isNull(signContractResultQueryPayGwResponse)) {
            return;
        }
        // not found 处理
        if (TransResultStatus.NOT_FOUND.equals(signContractResultQueryPayGwResponse.getTransResultStatusEnum())) {
            refreshNotFoundStatus(signContractResultQueryPayGwResponse, sourcePaymentTransInfo);
            return;
        }

        // unknown 失败处理
        if (TransResultStatus.UNKNOWN.equals(signContractResultQueryPayGwResponse.getTransResultStatusEnum())) {
            refreshUnknownStatus(sourcePaymentTransInfo, signContractResultQueryPayGwResponse);
        }
    }

    /**
     * 处理 not found，by 渠道维度
     *
     * @param signContractResultQueryPayGwResponse
     * @param sourcePaymentTransInfo
     */
    private void refreshNotFoundStatus(SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse, PaymentTransInfo sourcePaymentTransInfo) {
        // not found
        if (retryNotFound(sourcePaymentTransInfo)) {
            //hold住一段时间
            signContractResultQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            if (StringUtils.isBlank(signContractResultQueryPayGwResponse.getThirdPartyMessage())) {
                signContractResultQueryPayGwResponse.setThirdPartyMessage(ErrorResponseConstants.PROCESSING_MESSAGE);
            }
        } else {
            signContractResultQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            if (StringUtils.isBlank(signContractResultQueryPayGwResponse.getThirdPartyCode())) {
                signContractResultQueryPayGwResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.TRANS_FAILED_CODE));
            }
            if (StringUtils.isBlank(signContractResultQueryPayGwResponse.getThirdPartyMessage())) {
                signContractResultQueryPayGwResponse.setThirdPartyMessage(ErrorResponseConstants.TRANS_FAILED_MESSAGE);
            }
        }
    }

    /**
     * not found是否继续查询
     *
     * @param sourcePaymentTransInfo
     * @return
     */
    private boolean retryNotFound(PaymentTransInfo sourcePaymentTransInfo) {
        // 交易创建时间
        DateTime createdTime = new DateTime(sourcePaymentTransInfo.getCreatedAt());

        SignContractConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getSignContractConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getNotFoundRetryTimeInterval() <= 0) {
            return true;
        }

        return createdTime.plusMinutes(thirdPartyChannelConfig.getNotFoundRetryTimeInterval()).isAfterNow();
    }

    private void refreshUnknownStatus(PaymentTransInfo sourcePaymentTransInfo, SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse) {

        // 渠道维度 unknown 置失败时间判断
        if (!retryUnknown4Channel(sourcePaymentTransInfo)) {
            // 渠道维度 unknown 置失败
            signContractResultQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            signContractResultQueryPayGwResponse.setThirdPartyMessage(ErrorResponseConstants.SIGNCONTRACT_TIMEOUT_MESSAGE);
            signContractResultQueryPayGwResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.SIGNCONTRACT_TIMEOUT_CODE));
            return;
        }
    }

    /**
     * unknown 超时 by 渠道维度
     *
     * @param sourcePaymentTransInfo
     * @return
     */
    private boolean retryUnknown4Channel(PaymentTransInfo sourcePaymentTransInfo) {

        SignContractConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getSignContractConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getUnknownRetryTimeInterval() <= 0) {
            return true;
        }

        // 交易创建时间
        DateTime createdTime = new DateTime(sourcePaymentTransInfo.getCreatedAt());
        return createdTime.plusMinutes(thirdPartyChannelConfig.getUnknownRetryTimeInterval()).isAfterNow();
    }

    /**
     * 查询请求参数构建
     *
     * @param sourcePaymentTransInfo
     * @return
     */
    private SignContractResultQueryPayGwRequest buildSignContractResultQueryPayGwRequest(PaymentTransInfo sourcePaymentTransInfo) {
        SignContractConfig.PayGwConfig payGwConfig = paymentConfigs.getSignContractConfig().getPayGwConfig(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()), SignContractStepEnum.QUERY);
        SignContractResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new SignContractResultQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setMerchSerial(sourcePaymentTransInfo.getThirdPartyMerchSerial());
        thirdChannelForm.setMerchId(sourcePaymentTransInfo.getThirdPartyMerchId());
        JSONObject extend = new JSONObject();
        extend.put(SignContractResultQueryPayGwRequest.EXTEND_KEY_SIGN_CONTRACT_INFO, sourcePaymentTransInfo.fetchExtend().getSignContractNoLog());
        thirdChannelForm.setExtend(extend);
        SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = SignContractResultQueryPayGwRequest.buildUserPayQueryPayGwRequest(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()), payGwConfig.getAppId(), payGwConfig.getInterfaceId(), thirdChannelForm);

        return signContractResultQueryPayGwRequest;
    }

    /**
     * 查询请求参数构建
     *
     * @param sourcePaymentTransInfo
     * @return
     */
    private SignContractResultQueryPayGwRequest buildSignContractResultSyncGwRequest(PaymentTransInfo sourcePaymentTransInfo) {
        SignContractConfig.PayGwConfig payGwConfig = paymentConfigs.getSignContractConfig().getPayGwConfig(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()), SignContractStepEnum.SYNC_STATUE);
        SignContractResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new SignContractResultQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setMerchSerial(sourcePaymentTransInfo.getThirdPartyMerchSerial());
        thirdChannelForm.setMerchId(sourcePaymentTransInfo.getThirdPartyMerchId());
        JSONObject extend = new JSONObject();
        extend.put(SignContractResultQueryPayGwRequest.EXTEND_KEY_SIGN_CONTRACT_INFO, sourcePaymentTransInfo.fetchExtend().getSignContractNoLog());
        thirdChannelForm.setExtend(extend);
        SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = SignContractResultQueryPayGwRequest.buildUserPayQueryPayGwRequest(ThirdPartyChannel.valueOf(sourcePaymentTransInfo.getThirdPartyChannel()), payGwConfig.getAppId(), payGwConfig.getInterfaceId(), thirdChannelForm);

        return signContractResultQueryPayGwRequest;
    }

    /**
     * 查询请求参数构建
     *
     * @param querySignContractResultInput
     * @return
     */
    private SignContractResultQueryPayGwRequest buildSignContractResultQueryPayGwRequest(QuerySignContractResultInput querySignContractResultInput) {
        SignContractConfig.PayGwConfig payGwConfig = paymentConfigs.getSignContractConfig().getPayGwConfig(querySignContractResultInput.getThirdPartyChannel(), SignContractStepEnum.QUERY);
        SignContractResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new SignContractResultQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setMerchSerial(querySignContractResultInput.getThirdPartyMerchSerial());
        thirdChannelForm.setMerchId(querySignContractResultInput.getThirdPartyMerchId());
        JSONObject extend = new JSONObject();
        extend.put(SignContractResultQueryPayGwRequest.EXTEND_KEY_SIGN_CONTRACT_INFO, querySignContractResultInput.getSignContractNoLog());
        thirdChannelForm.setExtend(extend);
        SignContractResultQueryPayGwRequest signContractResultQueryPayGwRequest = SignContractResultQueryPayGwRequest.buildUserPayQueryPayGwRequest(querySignContractResultInput.getThirdPartyChannel(), payGwConfig.getAppId(), payGwConfig.getInterfaceId(), thirdChannelForm);

        return signContractResultQueryPayGwRequest;
    }

    /**
     * signContractResultQueryPayGwResponse to SignContractResultBo
     *
     * @param signContractResultQueryPayGwResponse
     * @return
     */
    private SignContractResultBo mapResultQueryPayGwResponse2SignContractResultBo(SignContractResultQueryPayGwResponse signContractResultQueryPayGwResponse) {

        TransResultStatus transResultStatusEnum = signContractResultQueryPayGwResponse.getTransResultStatusEnum();
        SignContractResultBo signContractResultBo = new SignContractResultBo();
        signContractResultBo.setTransResultStatusEnum(transResultStatusEnum);

        return signContractResultBo;
    }

    /**
     * 根据cardId 从 card 获取卡信息
     * @param cardId
     * @return
     */
    private CardInfo getCardInfo(String cardId, String uid) {
        List<String> cardIdList = Lists.newArrayList(cardId);
        List<CardInfo> cardInfoList = cardDelegator.listCardInfo(cardIdList, uid);

        if (CollectionUtils.isEmpty(cardInfoList)) {
            log.info("card info not exist cardId={}", cardIdList);
            return null;
        }
        CardInfo cardInfo = cardInfoList.get(0);
        return cardInfo;
    }

    /**
     * 查询请求参数构建
     *
     * @param signContractFindInput
     * @return
     */
    private SignContractFindPayGwRequest buildSignContractFindGwRequest(SignContractFindInput signContractFindInput) {
        SignContractFindPayGwRequest.ThirdChannelForm thirdChannelForm = new SignContractFindPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setMerchId(signContractFindInput.getMerchId());
        SignContractFindPayGwRequest.UserInfo userInfo = new SignContractFindPayGwRequest.UserInfo();
        userInfo.setName(signContractFindInput.getName());
        userInfo.setCertificateNo(signContractFindInput.getCertificateNo());
        thirdChannelForm.setUserInfo(userInfo);
        SignContractFindPayGwRequest.CardInfo cardInfo = new SignContractFindPayGwRequest.CardInfo();
        cardInfo.setCardNo(signContractFindInput.getCardNo());
        cardInfo.setMobile(signContractFindInput.getMobile());
        thirdChannelForm.setCardInfo(cardInfo);

        ThirdPartyChannel thirdPartyChannel = signContractFindInput.getThirdPartyChannel();
        SignContractConfig.PayGwConfig payGwConfig = paymentConfigs.getSignContractConfig().getPayGwConfig(thirdPartyChannel, SignContractStepEnum.FIND);

        SignContractFindPayGwRequest signContractResultQueryPayGwRequest = SignContractFindPayGwRequest.buildUserPayQueryPayGwRequest(thirdPartyChannel, payGwConfig.getAppId(), payGwConfig.getInterfaceId(), thirdChannelForm);

        return signContractResultQueryPayGwRequest;
    }


    /**
     * 对比签约信息
     *
     * @param paymentTransList 签约信息
     * @param uid              用户id
     * @param cardNoList       银行卡号
     * @param statusEnum       状态
     */
    public void compareContractInfo(List<PaymentTrans> paymentTransList, String uid, List<String> cardNoList, TransResultStatus statusEnum) {
        try {
            List<PaymentTrans> paymentTransListNew = signContractRepository.listUidCardNoStatusNew(uid, cardNoList, statusEnum);
            List<PaymentTransInfo> paymentTransInfoList = paymentTransList.stream().map(info -> paymentContractInfoConverter.covertToPaymentTransInfo(info)).collect(Collectors.toList());
            List<PaymentTransInfo> paymentTransInfoListNew = paymentTransListNew.stream().map(info -> paymentContractInfoConverter.covertToPaymentTransInfo(info)).collect(Collectors.toList());
            boolean similar = isSimilar(paymentTransInfoList, paymentTransInfoListNew);
            if (!similar) {
                log.warn("compareContractInfo，新老表不一致，具体参数为,老逻辑:{}，新逻辑:{}", JSON.toJSONString(paymentTransList), JSON.toJSONString(paymentTransListNew));
            }
        } catch (Exception ex) {
            log.warn("双读数据比对时出现异常,具体信息为:", ex);
        }
    }


    /**
     * 对比数据
     *
     * @param paymentTransInfoList       比对数据列表
     * @param querySignContractInfoInput 查询参数
     */
    public void compareContractInfo(List<PaymentTransInfo> paymentTransInfoList, QuerySignContractInfoInput querySignContractInfoInput) {
        try {
            List<PaymentTransInfo> paymentTransInfos = signContractRepository.listContracts(querySignContractInfoInput);
            boolean similar = isSimilar(paymentTransInfoList, paymentTransInfos);
            if (!similar) {
                log.warn("compareContractInfo，新老表不一致，具体参数为,老逻辑:{}，新逻辑:{}", JSON.toJSONString(paymentTransInfoList), JSON.toJSONString(paymentTransInfos));
            }
        } catch (Exception ex) {
            log.warn("双读数据比对时出现异常,具体信息为:", ex);
        }
    }


    /**
     * 对比签约信息
     *
     * @param paymentTransInfo  签约信息
     * @param uid               用户id
     * @param cardNo            银行卡号
     * @param thirdPartyChannel 渠道
     * @param statusEnum        状态
     */
    public void compareContractInfo(PaymentTransInfo paymentTransInfo, String uid, String cardNo, ThirdPartyChannel thirdPartyChannel, TransResultStatus statusEnum) {
        try {
            PaymentTransInfo paymentTransInfoNew = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, thirdPartyChannel, statusEnum);
            // 进行数据比对 将其转成
            boolean similar = isSimilar(paymentTransInfo, paymentTransInfoNew);
            if (!similar) {
                log.warn("compareContractInfo，新老表不一致，具体参数为,老逻辑:{}，新逻辑:{}", JSON.toJSONString(paymentTransInfo), JSON.toJSONString(paymentTransInfoNew));
            }
        } catch (Exception ex) {
            log.warn("双读数据比对时出现异常,具体信息为:", ex);
        }
    }


    /**
     * 判断签约信息是否一致
     *
     * @param paymentTransInfoNew 新表签约信息
     * @param paymentTransInfo    旧表签约信息
     * @return 是否一致
     */
    public <T> boolean isSimilar(PaymentTransInfo paymentTransInfo, PaymentTransInfo paymentTransInfoNew) {
        // 都为空
        if (paymentTransInfo == null && paymentTransInfoNew == null) {
            return true;
        }
        // 不全为空
        if (paymentTransInfo == null || paymentTransInfoNew == null) {
            return false;
        }
        // 转换数据对象，去除无关参数，进行比对
        PaymentContractInfo contractInfo = paymentContractInfoConverter.convertToPaymentContractInfo(paymentTransInfo);
        PaymentContractInfo contractInfoNew = paymentContractInfoConverter.convertToPaymentContractInfo(paymentTransInfoNew);
        List<String> excludeFields = new ArrayList<>();
        excludeFields.add("createdAt");
        excludeFields.add("updatedAt");
        excludeFields.add("finishAt");
        return EqualsBuilder.reflectionEquals(contractInfo, contractInfoNew, excludeFields);
    }

    /**
     * 判断签约信息是否一致
     *
     * @param signContractInfoOutputListNew 新表签约信息
     * @param signContractInfoOutputList    旧表签约信息
     * @return 是否一致
     */
    public boolean isSimilar(List<PaymentTransInfo> signContractInfoOutputList,List<PaymentTransInfo> signContractInfoOutputListNew) {
        // 都为空
        if (CollectionUtil.isEmpty(signContractInfoOutputListNew) && CollectionUtil.isEmpty(signContractInfoOutputList)) {
            return true;
        }
        // 不全为空
        if (CollectionUtil.isEmpty(signContractInfoOutputListNew) || CollectionUtil.isEmpty(signContractInfoOutputList)) {
            return false;
        }
        signContractInfoOutputList = paymentTransRepository.getLastSuccessInfoList(signContractInfoOutputList);
        // 数目不一致
        if (signContractInfoOutputList.size() != signContractInfoOutputListNew.size()) {
            return false;
        }
        // 比较contractNo等关键字段，如果一致就可以认定为数据一致
        List<PaymentContractInfo> infos = signContractInfoOutputList.stream()
                .map(info -> paymentContractInfoConverter.convertToPaymentContractInfo(info))
                .sorted(Comparator.comparing(PaymentContractInfo::getContractNo, Comparator.nullsLast(String::compareTo))).collect(Collectors.toList());
        List<PaymentContractInfo> infosNew = signContractInfoOutputListNew.stream()
                .map(info -> paymentContractInfoConverter.convertToPaymentContractInfo(info))
                .sorted(Comparator.comparing(PaymentContractInfo::getContractNo, Comparator.nullsLast(String::compareTo))).collect(Collectors.toList());
        for (int i = 0; i < infos.size(); i++) {
            List<String> excludeFields = new ArrayList<>();
            excludeFields.add("createdAt");
            excludeFields.add("updatedAt");
            excludeFields.add("finishAt");
            boolean isEqual = EqualsBuilder.reflectionEquals(infos.get(i), infosNew.get(i), excludeFields);
            if (!isEqual) {
                return false;
            }
        }
        return true;
    }
}
