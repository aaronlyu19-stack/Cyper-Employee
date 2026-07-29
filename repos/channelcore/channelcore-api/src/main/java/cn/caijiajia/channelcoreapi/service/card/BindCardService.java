package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardConfirmResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.BindCardResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.BindCardConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.*;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.card.*;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.paymentengine.IPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.NonNull;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.BizFactConstant.BIND_CARD_CONFIRM_STATUS;
import static cn.caijiajia.channelcoreapi.constants.Method.LEND_SUBMIT;
import static cn.caijiajia.channelcoreapi.constants.Method.REPAY_SUBMIT;

/**
 * @author 黄士民
 * @date 2025/2/24 14:43
 */
@Slf4j
@Service("apiBindCardService")
public class BindCardService {

    @Autowired
    private CardService cardService;
    @Autowired
    private CheckBindCardService checkBindCardService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    @Qualifier("bindCardCallbackExecutor")
    private ThreadPoolTaskExecutor bindCardCallbackExecutor;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private QueryCardService queryCardService;
    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 绑卡申请幂等校验检查
     *
     * @param channel        渠道
     * @param cuid           渠道用户低
     * @param bindCardSerial 渠道绑卡流水号
     * @return BindCardResp
     */
    public BindCardResp checkBindCardIdempotent(String channel, String cuid, String bindCardSerial) {
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndCuidAndBindCardSerial(channel, cuid, bindCardSerial);
        return (BindCardResp) Optional.ofNullable(bindCardRecord).map(card -> new BindCardResp()
                        .setChannelBindCardSerial(bindCardSerial)
                        .setBindStatus(bindCardRecord.getBindCardStatus())
                        .setMsg(bindCardRecord.getMessage())
                        .setCode(Optional.ofNullable(bindCardRecord.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode())))
                .orElse(null);
    }

    /**
     * 绑卡发验证码
     *
     * @param bindCardBO 绑卡申请信息
     * @return BindCardBO
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD_BIND, respFunction = "fillTrackingByBindCardSubmitBO")
    public BindCardSubmitBO tryBindCard(@TrackingParam(method = "fillTrackingByBindCardBO") BindCardBO bindCardBO) {
        // payment绑卡申请
        final BindCardSubmitBO bindCardSubmitBO = delegatorFactory.getPaymentEngineDelegator().tryBindCard(bindCardBO);
        ValidateUtil.checkArgument(bindCardSubmitBO != null, ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
        // 已签约走vcode发码
        if (PaymentBindCardCode.BIND_CARD_TRY_BOUND.getHbCode().equals(bindCardSubmitBO.getHbCode())) {
            String seqNo = delegatorFactory.getVCodeDelegator().sendVCode(bindCardBO.getMobile(), VcodeTemplateEnum.BIND_DEBIT, null);
            ValidateUtil.checkArgument(StringUtils.isNotBlank(seqNo), ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
            return new BindCardSubmitBO().setSmsSender(SmsSender.VCODE).setHbCode(bindCardSubmitBO.getHbCode()).setTransSerial(seqNo);
        }
        bindCardSubmitBO.setSmsSender(SmsSender.PAYMENT);
        return bindCardSubmitBO;
    }

    /**
     * 预借款绑卡发验证码
     *
     * @param bindCardBO 绑卡申请信息
     * @return BindCardBO
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD_BIND, respFunction = "fillTrackingByBindCardSubmitBO")
    public BindCardSubmitBO preLendTryBindCard(@TrackingParam(method = "fillTrackingByBindCardBO") BindCardBO bindCardBO) {
        IPaymentEngineDelegator paymentEngineDelegator = delegatorFactory.getPaymentEngineDelegator();
        // 无uid预借款绑卡
        final BindCardSubmitBO bindCardSubmitBO = paymentEngineDelegator.trySignContract(bindCardBO);
        ValidateUtil.checkArgument(bindCardSubmitBO != null, ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
        // 已签约走vcode发码
        if (Objects.equals(PaymentBindCardCode.BIND_CARD_TRY_BOUND.getHbCode(), bindCardSubmitBO.getHbCode())) {
            String seqNo = delegatorFactory.getVCodeDelegator().sendVCode(bindCardBO.getMobile(), VcodeTemplateEnum.BIND_DEBIT, null);
            ValidateUtil.checkArgument(StringUtils.isNotBlank(seqNo), ResponseEnum.BIND_CARD_SMS_SEND_ERROR);
            return new BindCardSubmitBO().setSmsSender(SmsSender.VCODE).setHbCode(bindCardSubmitBO.getHbCode()).setTransSerial(seqNo);
        }
        return bindCardSubmitBO.setSmsSender(SmsSender.PAYMENT);
    }

    /**
     * 绑卡确认
     *
     * @param bindCardConfirmBO 绑卡确认信息
     */
    public void confirmBindCard(BindCardConfirmBO bindCardConfirmBO) {
        // 查询本次绑卡流水
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndBindCardSerial(bindCardConfirmBO.getChannel(), bindCardConfirmBO.getChannelBindCardSerial());
        ValidateUtil.checkArgument(bindCardRecord != null, ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
        // 判断发码渠道-绑卡验证
        BindCardConfirmSubmitBO bindCardConfirmSubmitBO = null;
        if (SmsSender.PAYMENT.equals(bindCardRecord.getSmsSender())) {
            bindCardConfirmSubmitBO = delegatorFactory.getPaymentEngineDelegator().confirmBindCard(bindCardConfirmBO);
        }
        if (SmsSender.VCODE.equals(bindCardRecord.getSmsSender())) {
            // vcode验码
            delegatorFactory.getVCodeDelegator().verifyVCode(bindCardConfirmBO.getVerifyCode(), bindCardRecord.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
            // 无码绑卡
            bindCardConfirmSubmitBO = delegatorFactory.getPaymentEngineDelegator().confirmNoCodeBindCard(bindCardConfirmBO);
        }
        afterConfirmCard(bindCardConfirmBO, bindCardConfirmSubmitBO);
    }

    private void afterConfirmCard(BindCardConfirmBO bindCardConfirmBO, BindCardConfirmSubmitBO bindCardConfirmSubmitBO) {
        if (bindCardConfirmSubmitBO == null) {
            throw new ApiBizException(ResponseEnum.BIND_CARD_SMS_CHECK_ERROR);
        }
        // 更新绑卡记录-绑卡结果
        boolean bindCardResult = PaymentBindCardCode.paymentBindCardSuccess(bindCardConfirmSubmitBO.getHbCode());
        bindCardConfirmBO.setCode(bindCardResult ? ResponseEnum.SUCCESS : ResponseEnum.BIND_CARD_SMS_CHECK_ERROR);
        bindCardConfirmBO.setSignStatus(bindCardResult ? SignStatus.S : SignStatus.P);
        bindCardConfirmBO.setCardId(bindCardConfirmSubmitBO.getCardId());
        bindCardConfirmBO.setMsg(bindCardConfirmSubmitBO.getMessage());
        this.updateConfirmCard(bindCardConfirmBO);
    }


    /**
     * 预借款绑卡确认
     *
     * @param bindCardConfirmBO 绑卡确认信息
     */
    public void preConfirmBindCard(BindCardConfirmBO bindCardConfirmBO) {
        // 查询本次绑卡流水
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndBindCardSerial(bindCardConfirmBO.getChannel(), bindCardConfirmBO.getChannelBindCardSerial());
        ValidateUtil.checkArgument(bindCardRecord != null, ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
        // 判断发码渠道-绑卡验证
        BindCardConfirmSubmitBO bindCardConfirmSubmitBO = null;
        if (SmsSender.PAYMENT.equals(bindCardRecord.getSmsSender())) {
            bindCardConfirmSubmitBO = delegatorFactory.getPaymentEngineDelegator().confirmSignContract(bindCardConfirmBO);
        }
        if (SmsSender.VCODE.equals(bindCardRecord.getSmsSender())) {
            // vcode验码
            delegatorFactory.getVCodeDelegator().verifyVCode(bindCardConfirmBO.getVerifyCode(), bindCardRecord.getMobile(), VcodeTemplateEnum.BIND_DEBIT.name());
            // 无码绑卡
            bindCardConfirmSubmitBO = delegatorFactory.getPaymentEngineDelegator().confirmNoCodeBindCard(bindCardConfirmBO);
        }
        afterConfirmCard(bindCardConfirmBO, bindCardConfirmSubmitBO);
    }

    /**
     * 更新绑卡记录
     *
     * @param bindCardBO 绑卡对象
     */
    public void updateBindCardRecord(BindCardBO bindCardBO) {
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndBindCardSerial(bindCardBO.getChannel(), bindCardBO.getChannelBindCardSerial());
        ValidateUtil.checkArgument(bindCardRecord != null, ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
        if (bindCardBO.getUid() != null) {
            bindCardRecord.setUid(bindCardBO.getUid());
        }
        if (bindCardBO.getCuid() != null) {
            bindCardRecord.setCuid(bindCardBO.getCuid());
        }
        if (bindCardBO.getBusinessType() != null) {
            bindCardRecord.setBusinessType(bindCardBO.getBusinessType());
        }
        if (bindCardBO.getBindStatus() != null) {
            bindCardRecord.setBindCardStatus(bindCardBO.getBindStatus());
        }
        if (bindCardBO.getSmsSender() != null) {
            bindCardRecord.setSmsSender(bindCardBO.getSmsSender());
        }
        if (bindCardBO.getTransSerial() != null) {
            bindCardRecord.setTransSerial(bindCardBO.getTransSerial());
        }
        if (bindCardBO.getCode() != null) {
            bindCardRecord.setCode(bindCardBO.getCode());
        }
        if (bindCardBO.getMsg() != null) {
            bindCardRecord.setMessage(bindCardBO.getMsg());
        }
        if (bindCardBO.getAssetBank() != null) {
            bindCardRecord.setAssetBank(bindCardBO.getAssetBank());
        }
        cardService.updateBindCardRecordByPrimaryKey(bindCardRecord);
    }

    /**
     * 更新验卡结果
     *
     * @param bindCardConfirmBO 绑卡验证对象
     */
    public void updateConfirmCard(BindCardConfirmBO bindCardConfirmBO) {
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndCuidAndBindCardSerial(bindCardConfirmBO.getChannel(),
                null, bindCardConfirmBO.getChannelBindCardSerial());
        ValidateUtil.checkArgument(bindCardRecord != null, ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
        if (bindCardConfirmBO.getCode() != null) {
            bindCardRecord.setCode(bindCardConfirmBO.getCode());
        }
        if (bindCardConfirmBO.getMsg() != null) {
            bindCardRecord.setMessage(bindCardConfirmBO.getMsg());
        }
        if (bindCardConfirmBO.getSignStatus() != null) {
            bindCardRecord.setSignStatus(bindCardConfirmBO.getSignStatus());
        }
        if (bindCardConfirmBO.getCardId() != null) {
            bindCardRecord.setCardId(bindCardConfirmBO.getCardId());
        }
        if (bindCardConfirmBO.getChannelLendSerial() != null) {
            bindCardRecord.setChannelLendSerial(bindCardConfirmBO.getChannelLendSerial());
        }
        if (bindCardConfirmBO.getChannelRepaySerial() != null) {
            bindCardRecord.setChannelRepaySerial(bindCardConfirmBO.getChannelRepaySerial());
        }
        cardService.updateBindCardRecordByPrimaryKey(bindCardRecord);
    }

    /**
     * 绑卡验证环节获取绑卡记录
     *
     * @param channel        渠道
     * @param bindCardSerial 绑卡流水
     * @return BindCardConfirmResp
     */
    public BindCardConfirmResp queryBindCardConfirmResult(String channel, String bindCardSerial, String transSerial) {
        BindCardRecord bindCardRecord = null;
        if (StringUtils.isNotBlank(bindCardSerial)) {
            bindCardRecord = queryCardService.findByChannelAndBindCardSerial(channel, bindCardSerial);
        } else if (StringUtils.isNotBlank(transSerial)) {
            bindCardRecord = queryCardService.findByChannelAndTransSerial(channel, transSerial);
        }
        if (bindCardRecord != null) {
            return (BindCardConfirmResp) new BindCardConfirmResp()
                    .setChannelBindCardSerial(bindCardRecord.getRequestSerial())
                    .setTransSerial(bindCardRecord.getTransSerial())
                    .setBindCardScene(bindCardRecord.getBindCardScene())
                    .setBankCardNo(bindCardRecord.getBankCardNo())
                    .setUid(bindCardRecord.getUid())
                    .setSignStatus(bindCardRecord.getSignStatus())
                    .setMsg(bindCardRecord.getMessage())
                    .setCode(Optional.ofNullable(bindCardRecord.getCode()).map(ResponseEnum::getCode).orElse(ResponseEnum.SUCCESS.getCode()))
                    ;
        }
        return null;
    }

    /**
     * 初始化绑卡记录
     *
     * @param bindCardBO 绑卡对象
     */
    public void initBindCardRecord(BindCardBO bindCardBO) {
        BindCardRecord bindCardRecord = new BindCardRecord();
        bindCardRecord.setRequestSerial(bindCardBO.getChannelBindCardSerial());
        bindCardRecord.setCuid(bindCardBO.getCuid());
        bindCardRecord.setChannel(bindCardBO.getChannel());
        bindCardRecord.setUid(bindCardBO.getUid());
        bindCardRecord.setIdNo(bindCardBO.getIdentificationNo());
        bindCardRecord.setMobile(bindCardBO.getMobile());
        bindCardRecord.setName(bindCardBO.getUserName());
        bindCardRecord.setBankCardNo(bindCardBO.getBankCardNo());
        bindCardRecord.setCardType(bindCardBO.getCardType());
        bindCardRecord.setBindCardScene(bindCardBO.getBindScene());
        bindCardRecord.setSignStatus(SignStatus.P);
        bindCardRecord.setBindCardStatus(BindCardStatus.P);
        bindCardRecord.setBusinessType(bindCardBO.getBusinessType());
        bindCardRecord.setCode(ResponseEnum.SUCCESS);
        bindCardRecord.setMessage(BindCardStatus.P.getDesc());
        cardService.saveBindCardRecord(bindCardRecord);
    }

    /**
     * 校验短信发送间隔
     *
     * @param bindCardRecord 上一次绑卡记录
     * @param bindCardConfig 绑卡业务配置
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD_BIND_INTERVAL_CHECK)
    public void checkVcodeInterval(@TrackingParam(method = "fillTrackingByBindCardBO") BindCardBO bindCardBO, BindCardRecord bindCardRecord, BindCardConfig bindCardConfig) {
        if (bindCardConfig == null || bindCardRecord == null) {
            return;
        }
        Integer checkVcodeInterval = bindCardConfig.getCheckVcodeInterval();
        if (checkVcodeInterval == null || checkVcodeInterval <= 0) {
            return;
        }
        try {
            LocalDateTime lastBindRecord = bindCardRecord.getCreatedAt();
            LocalDateTime plusTime = DateUtil.plus(lastBindRecord, checkVcodeInterval.longValue(), ChronoUnit.SECONDS);
            ValidateUtil.checkArgument(LocalDateTime.now().isAfter(plusTime), ResponseEnum.BIND_CARD_SMS_TOO_FREQUENTLY);
        } catch (Exception e) {
            // 记录日志或采取其他措施
            log.error(String.format("channelBindCardSerial %s :Error occurred while checking vcode interval", bindCardBO.getChannelBindCardSerial()), e);
        }
    }

    /**
     * 重复绑卡校验
     *
     * @param bindCardBO     绑卡对象
     * @param bindCardConfig 绑卡配置
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_CARD_BIND_REPEAT_CHECK)
    public void repeatBindCardCheck(@TrackingParam(method = "fillTrackingByBindCardBO") BindCardBO bindCardBO, BindCardConfig bindCardConfig) {
        //不支持重复绑卡 ，则查询卡系统校验
        if (!bindCardConfig.isSignedAndSendCode()) {
            final List<BindCardTransBO> bindCardTransBOList = checkBindCardService.queryBindCardSuccessTrans(bindCardBO.getChannel(), bindCardBO.getBankCardNo(), bindCardBO.getUid(),
                    bindCardBO.getAssetBank(), bindCardBO.getAssetId());
            ValidateUtil.checkArgument(CollectionUtils.isEmpty(bindCardTransBOList), ResponseEnum.CARD_HAS_SIGNED);
        }
    }

    /**
     * 绑卡验证环节结束后回调动作
     *
     * @param bindCardConfirmBO 绑卡验证对象
     */
    public void afterBindCardConfirmAction(BindCardConfirmBO bindCardConfirmBO) {
        // 借款异步回调
        BindCardRecord bindCardRecord = queryCardService.findByChannelAndBindCardSerial(bindCardConfirmBO.getChannel(), bindCardConfirmBO.getChannelBindCardSerial());
        if (StringUtils.isNotBlank(bindCardConfirmBO.getChannelLendSerial()) && BindCardScene.LEND.equals(bindCardRecord.getBindCardScene())) {
            final LendRecord lendRecord = lendRecordService.queryByChannelSerialAndChannel(bindCardConfirmBO.getChannel(), bindCardConfirmBO.getChannelLendSerial());
            if (lendRecord == null) {
                log.warn("afterBindCardConfirmAction lendRecord is null, channelLendSerial:{}", bindCardConfirmBO.getChannelLendSerial());
                return;
            }
            ThreadUtil.execute(bindCardCallbackExecutor,
                    () -> bizFlowService.callBackBizFlowV2(lendRecord.getLendSerial(), buildBindCardConfirmStatusFacts(SignStatus.S)),
                    LEND_SUBMIT.getMethod());
        }
        // 还款异步回调
        if (StringUtils.isNotBlank(bindCardConfirmBO.getChannelRepaySerial()) && BindCardScene.REPAY.equals(bindCardRecord.getBindCardScene())) {
            final RepayRecordBO repayRecordBO = repaySubmitService.queryByChannelRepaySerial(bindCardConfirmBO.getChannel(), bindCardConfirmBO.getChannelRepaySerial());
            if (repayRecordBO == null) {
                log.warn("afterBindCardConfirmAction repayRecord is null, channelRepaySerial:{}", bindCardConfirmBO.getChannelRepaySerial());
                return;
            }
            ThreadUtil.execute(bindCardCallbackExecutor,
                    () -> bizFlowService.callBackBizFlowV2(repayRecordBO.getRepaySerial(), buildBindCardConfirmStatusFacts(SignStatus.S)),
                    REPAY_SUBMIT.getMethod());
        }
    }

    /**
     * 构建绑卡确认状态facts, 用于异步回调
     *
     * @param signStatus 绑卡签约状态
     * @return facts
     */
    public Map<String, Object> buildBindCardConfirmStatusFacts(@NonNull SignStatus signStatus) {
        Map<String, Object> facts = new HashMap<>(2);
        facts.put(BIND_CARD_CONFIRM_STATUS.getCode(), signStatus.name());
        return facts;
    }

    /**
     * 针对预借款绑卡，同步uid，并为绑卡纪录设置cardId
     *
     * @param channel 渠道
     * @param cuid    渠道用户ID
     * @param uid     还呗用户ID
     */
    public void refreshPreLendBindCard(String channel, String cuid, String uid) {
        // 查询预借款绑卡纪录
        List<BindCardRecord> bindCardRecordList = queryCardService.findByChannelAndCuid(channel, cuid, BindCardScene.PRE_LEND, null);
        if (CollectionUtils.isEmpty(bindCardRecordList)) {
            return;
        }
        // 过滤出uid或cardId为空的预借款绑卡纪录
        List<BindCardRecord> needRefreshBindCardRecordList = bindCardRecordList.stream()
                .filter(bindCardRecord -> StringUtils.isBlank(bindCardRecord.getUid())
                        || StringUtils.isBlank(bindCardRecord.getCardId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(needRefreshBindCardRecordList)) {
            log.info("preLendRefreshSignedCard:无待处理预借款绑卡记录, cuid:{},channel:{}", cuid, channel);
            return;
        }
        // 赋值uid
        setUidForPreLendBindCard(uid, needRefreshBindCardRecordList);
        // 过滤出绑卡签约成功的
        needRefreshBindCardRecordList = needRefreshBindCardRecordList.stream()
                .filter(bindCardRecord -> Objects.equals(bindCardRecord.getSignStatus(), SignStatus.S))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(needRefreshBindCardRecordList)) {
            log.info("preLendRefreshSignedCard:无签约成功的预借款绑卡记录, cuid:{},channel:{}", cuid, channel);
            return;
        }
        // payment绑卡记录，更新签约卡，并赋值卡id
        List<BindCardRecord> paymentSignedBindCardList = this.refreshSignCardToPutCardId(uid, needRefreshBindCardRecordList);
        // vcode绑卡记录，无码绑卡，并赋值卡id
        List<BindCardRecord> vcodeBindCardList = this.fillPreLendCardIdByVcode(needRefreshBindCardRecordList);
        List<BindCardRecord> updatedBindCardRecordList = new ArrayList<>();
        updatedBindCardRecordList.addAll(paymentSignedBindCardList);
        updatedBindCardRecordList.addAll(vcodeBindCardList);
        // 校验卡id是否都已赋值
        final boolean cardIdEmpty = updatedBindCardRecordList.stream().anyMatch(it -> StringUtils.isBlank(it.getCardId()));
        if (cardIdEmpty) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), String.format("刷新卡ID异常:cardId存在为空,channel:%s,uid:%s,cuid:%s", channel, uid, cuid));
        }
        // 更新绑卡记录
        updatedBindCardRecordList.forEach(cardService::updateBindCardRecordByPrimaryKey);
    }

    private void setUidForPreLendBindCard(String uid, List<BindCardRecord> preLendBindCardRecordList) {
        if (StringUtils.isBlank(uid)) {
            return;
        }
        List<Long> updateBindCardIdList = new ArrayList<>();
        for (BindCardRecord bindCardRecord : preLendBindCardRecordList) {
            if (StringUtils.isBlank(bindCardRecord.getUid())) {
                bindCardRecord.setUid(uid);
                updateBindCardIdList.add(bindCardRecord.getId());
            }
        }
        if (CollectionUtils.isNotEmpty(updateBindCardIdList)) {
            cardService.updateUidByPrimaryKey(uid, updateBindCardIdList);
        }
    }

    /**
     * 更新签约卡，并将更新成功的cardId填充至绑卡纪录
     *
     * @param uid                       用户ID
     * @param preLendBindCardRecordList 预借款绑卡纪录
     * @return cardId填充成功的绑卡纪录
     */
    public List<BindCardRecord> refreshSignCardToPutCardId(String uid, List<BindCardRecord> preLendBindCardRecordList) {
        final List<BindCardRecord> bindCardByPaymentList = preLendBindCardRecordList.stream()
                .filter(it -> Objects.equals(it.getSmsSender(), SmsSender.PAYMENT))
                .filter(it -> StringUtils.isBlank(it.getCardId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bindCardByPaymentList)) {
            return new ArrayList<>();
        }
        final List<String> requestSerialList = bindCardByPaymentList.stream()
                .map(BindCardRecord::getRequestSerial).distinct().collect(Collectors.toList());

        RefreshSignCardBO refreshSignCardBO = new RefreshSignCardBO();
        refreshSignCardBO.setUid(uid);
        refreshSignCardBO.setBizSerialList(requestSerialList);
        RefreshSignCardResultBO refreshSignCardResultBO = delegatorFactory.getPaymentEngineDelegator().refreshSignCard(refreshSignCardBO);
        if (refreshSignCardResultBO == null || CollectionUtils.isEmpty(refreshSignCardResultBO.getSignCardBOList())) {
            return bindCardByPaymentList;
        }
        final Map<String, List<RefreshSignCardResultBO.SignCardBO>> signCardMap = refreshSignCardResultBO.getSignCardBOList()
                .stream().collect(Collectors.groupingBy(RefreshSignCardResultBO.SignCardBO::getBizSerial));
        bindCardByPaymentList.forEach(bindCardRecord -> {
            final String requestSerial = bindCardRecord.getRequestSerial();
            List<RefreshSignCardResultBO.SignCardBO> signCardList = signCardMap.get(requestSerial);
            if (CollectionUtils.isNotEmpty(signCardList)) {
                RefreshSignCardResultBO.SignCardBO signCardBO = signCardList.get(0);
                Optional.ofNullable(signCardBO).ifPresent(v -> bindCardRecord.setCardId(v.getCardId()));
            }
        });
        return bindCardByPaymentList;
    }

    /**
     * vcode绑卡纪录，进行无码绑卡，并将成功的cardId填充至绑卡纪录
     *
     * @param preLendBindCardRecordList 预借款绑卡纪录
     * @return cardId填充成功的绑卡纪录
     */
    public List<BindCardRecord> fillPreLendCardIdByVcode(List<BindCardRecord> preLendBindCardRecordList) {
        List<BindCardRecord> noCodeBindCardList = preLendBindCardRecordList.stream()
                .filter(it -> Objects.equals(it.getSmsSender(), SmsSender.VCODE))
                .filter(it -> StringUtils.isBlank(it.getCardId()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(noCodeBindCardList)) {
            return new ArrayList<>();
        }
        noCodeBindCardList.forEach(bindCard -> {
            final String cardId = this.noCodeBindCard(bindCard);
            if (StringUtils.isNotBlank(cardId)) {
                bindCard.setCardId(cardId);
            }
        });
        return noCodeBindCardList;
    }

    /**
     * 无码绑卡
     *
     * @param bindCardRecord 绑卡记录
     * @return 绑卡ID
     */
    public String noCodeBindCard(BindCardRecord bindCardRecord) {
        SyncCardDataBO syncCardDataBO = new SyncCardDataBO();
        syncCardDataBO.setBizSerial(UUID.randomUUID().toString())
                .setUid(bindCardRecord.getUid())
                .setUserName(bindCardRecord.getName())
                .setMobile(bindCardRecord.getMobile())
                .setCardNo(bindCardRecord.getBankCardNo())
                .setCardType(bindCardRecord.getCardType())
                .setIdentificationNo(bindCardRecord.getIdNo())
                .setChannel(bindCardRecord.getChannel());
        return delegatorFactory.getPaymentEngineDelegator().syncCardData(syncCardDataBO);
    }
}
