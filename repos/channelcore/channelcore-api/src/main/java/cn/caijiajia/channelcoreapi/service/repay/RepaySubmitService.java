package cn.caijiajia.channelcoreapi.service.repay;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.google.common.collect.Maps;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmBO;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.processor.repay.multiple.RepayMultipleSubmitContext;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 还款提交服务
 *
 * @author wuqingwu
 * @create 2025/02/13 15:52
 */
@Slf4j
@Service("apiRepaySubmitService")
public class RepaySubmitService {
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private RepayRecordRepository repayRecordRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private QueryCardService queryCardService;


    /**
     * 还款提交处理
     *
     * @param repaySubmitBO      请求对象
     * @param repaySubmitContext 还款申请上下文
     * @return 提交结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_API, respFunction = "fillTrackingByRepaySubmitResp")
    public RepaySubmitResp repaySubmit(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, RepaySubmitContext repaySubmitContext) {
        String channelRepaySerial = repaySubmitBO.getChannelRepaySerial();
        //幂等校验
        RepaySubmitResp repaySubmitIdempotent = checkRepaySubmitIdempotent(repaySubmitBO.getChannel(), channelRepaySerial);
        if (repaySubmitIdempotent != null) {
            return repaySubmitIdempotent;
        }

        // 校验卡信息
        this.repaySubmitCardCheck(repaySubmitContext.getRepayCardBo(), repaySubmitBO);
        // 执行bizFlow
        String bizFlowKey = channelConfigService.getBizFlowKeyMapping().get(Method.REPAY_SUBMIT.getMethod());
        // 执行bizFlow
        final BizflowResp<RepaySubmitContext> bizFlowResp = bizFlowService.runBizFlowV5(bizFlowKey, repaySubmitBO.getRepaySerial(), repaySubmitContext, null);
        if (!BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult()) && !BizFlowStatus.PAUSED.equals(bizFlowResp.getResult())) {
            return RespUtil.createResp(repaySubmitBO.getCode().getCode(), repaySubmitBO.getMsg()
                    , new RepaySubmitResp()
                            .setRepaySerial(repaySubmitBO.getRepaySerial())
                            .setChannelRepaySerial(channelRepaySerial)
                            .setRepayStatus(RepayStatusEnum.SUBMIT_FAILED.getRepayStatus()));
        }
        return RepayMapping.INSTANCE.convertRepaySubmitResponse(repaySubmitBO);

    }
    
    /**
     * 还款提交处理
     *
     * @param repayMultipleSubmitBO      请求对象
     * @param repayMultipleSubmitContext 还款申请上下文
     * @return 提交结果
     */
    public RepaySubmitResp repayMultipleSubmit(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepayMultipleSubmitBO repayMultipleSubmitBO, RepayMultipleSubmitContext repayMultipleSubmitContext) {
        String channelRepaySerial = repayMultipleSubmitBO.getChannelRepaySerial();
        //幂等校验
        RepaySubmitResp repaySubmitIdempotent = checkRepaySubmitIdempotent(repayMultipleSubmitBO.getChannel(), channelRepaySerial);
        if (repaySubmitIdempotent != null) {
            return repaySubmitIdempotent;
        }
        // 校验卡信息
        this.repaySubmitCardCheck(repayMultipleSubmitContext.getRepayCardBo(), new RepaySubmitBO().setUid(repayMultipleSubmitBO.getUid()));
        // 执行bizFlow
        String bizFlowKey = channelConfigService.getBizFlowKeyMapping().get(Method.REPAY_MULTIPLE_ORDER_SUBMIT.getMethod());
        // 执行bizFlow
        final BizflowResp<RepayMultipleSubmitContext> bizFlowResp = bizFlowService.runBizFlowV5(bizFlowKey, repayMultipleSubmitBO.getRepaySerial(), repayMultipleSubmitContext, null);
        if (!BizFlowStatus.SUCCESS.equals(bizFlowResp.getResult()) && !BizFlowStatus.PAUSED.equals(bizFlowResp.getResult())) {
            return RespUtil.createResp(repayMultipleSubmitBO.getCode().getCode(), repayMultipleSubmitBO.getMsg()
                    , new RepaySubmitResp()
                            .setRepaySerial(repayMultipleSubmitBO.getRepaySerial())
                            .setChannelRepaySerial(channelRepaySerial)
                            .setRepayStatus(RepayStatusEnum.SUBMIT_FAILED.getRepayStatus()));
        }
        return RepayMapping.INSTANCE.convertRepayMultipSubmitResponse(repayMultipleSubmitBO);

    }

    /**
     * 还款提交卡信息校验
     *
     * @param repayCardBo   还款卡
     * @param repaySubmitBO 还款申请
     */
    private void repaySubmitCardCheck(BindCardBO repayCardBo, RepaySubmitBO repaySubmitBO) {
        ValidateUtil.checkArgument(repayCardBo != null, "还款卡不能为空");
        // 从客户中心补充绑卡四要素
        if (Indicator.isTrue(repayCardBo.getQueryCustomer()) && StringUtils.isNotBlank(repaySubmitBO.getUid())) {
            final CustomerMainBO customerMainBO = customerService.queryMainInfo(repaySubmitBO.getUid());
            if (customerMainBO != null) {
                if (StringUtils.isBlank(repayCardBo.getMobile()) && StringUtils.isNotBlank(customerMainBO.getLatestMobile())) {
                    repayCardBo.setMobile(customerMainBO.getLatestMobile());
                }
                if (StringUtils.isBlank(repayCardBo.getUserName()) && StringUtils.isNotBlank(customerMainBO.getName())) {
                    repayCardBo.setUserName(customerMainBO.getName());
                }
                if (StringUtils.isBlank(repayCardBo.getIdentificationNo()) && StringUtils.isNotBlank(customerMainBO.getCertificateNo())) {
                    repayCardBo.setIdentificationNo(customerMainBO.getCertificateNo());
                }
            }
        }
        // 从卡信息补充绑卡四要素
        if (Indicator.isTrue(repayCardBo.getQueryCard()) && StringUtils.isNotBlank(repayCardBo.getBankCardNo())) {
            final CardBO cardBO = queryCardService.getCardByBankCardNo(repayCardBo.getBankCardNo());
            if (cardBO != null) {
                if (StringUtils.isBlank(repayCardBo.getMobile()) && StringUtils.isNotBlank(cardBO.getMobile())) {
                    repayCardBo.setMobile(cardBO.getMobile());
                }
                if (StringUtils.isBlank(repayCardBo.getUserName()) && StringUtils.isNotBlank(cardBO.getName())) {
                    repayCardBo.setUserName(cardBO.getName());
                }
                if (StringUtils.isBlank(repayCardBo.getIdentificationNo()) && StringUtils.isNotBlank(cardBO.getCertificateNo())) {
                    repayCardBo.setIdentificationNo(cardBO.getCertificateNo());
                }
            }
        }
        ValidateUtil.checkArgument(StringUtils.isNotBlank(repayCardBo.getIdentificationNo()), ResponseEnum.PARAM_ERROR, "还款卡参数不能为空-身份证号");
        if (Indicator.isTrue(repayCardBo.getCardDataSync())) {
            ValidateUtil.checkArgument(StringUtils.isNotBlank(repayCardBo.getContractNo()), ResponseEnum.PARAM_ERROR, "还款卡参数不能为空-协议号");
            ValidateUtil.checkArgument(StringUtils.isNotBlank(repayCardBo.getPayChannel()), ResponseEnum.PARAM_ERROR, "还款卡参数不能为空-签约支付通道");
        } else {
            ValidateUtil.checkArgument(StringUtils.isNotBlank(repayCardBo.getMobile()), ResponseEnum.PARAM_ERROR, "还款卡参数不能为空-手机号");
            ValidateUtil.checkArgument(StringUtils.isNotBlank(repayCardBo.getUserName()), ResponseEnum.PARAM_ERROR, "还款卡参数不能为空-用户姓名");
        }
    }

    /**
     * 还款提交-验卡流程
     *
     * @param repaySubmitReq 请求对象
     * @return 提交结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_CARD_SIGN, respFunction = "fillTrackingByRepaySubmitResp")
    public RepaySubmitResp repayVerifyCodeRetry(@TrackingParam(method = "fillTrackingByRepayRecordBO") RepayRecordBO repayRecordBO, RepaySubmitReq repaySubmitReq) {
        String channelRepaySerial = repaySubmitReq.getChannelRepaySerial();
        //有验码提交流程，进行验码
        if (repayRecordBO == null) {
            return RespUtil.createResp(ResponseEnum.REPAY_RECORD_NOT_EXIST, new RepaySubmitResp()
                    .setChannelRepaySerial(channelRepaySerial)
                    .setRepayStatus(RepayStatusEnum.SUBMIT_FAILED.getRepayStatus()));
        }
        if (repayRecordBO.getRepayStatus() != null && repayRecordBO.getRepayStatus().isFinishedStatus()) {
            return RespUtil.createResp(ResponseEnum.BIND_CARD_SMS_CHECK_ERROR, new RepaySubmitResp()
                    .setChannelRepaySerial(channelRepaySerial)
                    .setRepayStatus(repayRecordBO.getRepayStatus().getRepayStatus()));
        }
        final String repaySerial = repayRecordBO.getRepaySerial();
        final RepayExtendInfo repayInfo = repayRecordBO.getRepayInfo();
        BindCardConfirmBO bindCardConfirmBO = new BindCardConfirmBO()
                .setChannel(repaySubmitReq.getChannel())
                .setVerifyCode(repaySubmitReq.getVerifyCode())
                .setChannelRepaySerial(channelRepaySerial)
                .setChannelBindCardSerial(repayInfo.getChannelBindCardSerial())
                .setTransSerial(repayInfo.getTransSerial());

        Map<String, Object> facts = Maps.newHashMap();
        facts.put(BizFactConstant.BIND_CARD_CONFIRM.getCode(), Indicator.Y.name());
        facts.put(BizFactConstant.BIND_CARD_CONFIRM_IN_BO.getCode(), bindCardConfirmBO);

        //拉起验码流程
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(bindCardConfirmBO.getChannelBindCardSerial(), bizFlowKey, facts);
        //验码状态校验
        Object signStatus = Optional.ofNullable(bizflowResp)
                .map(BizflowResp::getFacts)
                .map(map -> map.get(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode()))
                .orElse(null);
        if (!Objects.equals(String.valueOf(signStatus), SignStatus.S.name())) {
            if (!Indicator.isTrue(repaySubmitReq.getVerifyCodeFailedRetry())) {
                // 短信校验失败不支持失败重试的更新还款记录为提交失败
                repayRecordBO.setCode(ResponseEnum.REPAY_SMS_CHECK_ERROR);
                repayRecordBO.setMessage(ResponseEnum.REPAY_SMS_CHECK_ERROR.getMsg());
                repayRecordBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);
                this.repayUpdate(repayRecordBO);
            }
            // 返回提交失败响应
            return RespUtil.createResp(ResponseEnum.BIND_CARD_SMS_CHECK_ERROR.getCode(), bizflowResp.getMessage(), new RepaySubmitResp()
                    .setChannelRepaySerial(channelRepaySerial)
                    .setRepayStatus(RepayStatusEnum.SUBMIT_FAILED.getRepayStatus()));
        }
        //默认返回提交成功
        return RespUtil.createSuccessResp(new RepaySubmitResp()
                .setChannelRepaySerial(channelRepaySerial)
                .setRepaySerial(repaySerial)
                .setRepayStatus(RepayStatusEnum.PROCESSING.getRepayStatus()));
    }


    /**
     * 幂等校验
     *
     * @param channel            渠道
     * @param channelRepaySerial 渠道流水号
     * @return 校验结果
     */
    public RepaySubmitResp checkRepaySubmitIdempotent(String channel, String channelRepaySerial) {
        RepayRecordBO repayRecordBO = this.queryRepayRecordByChannelAndChannelRepaySerial(channel, channelRepaySerial);
        return (RepaySubmitResp) Optional.ofNullable(repayRecordBO).map(recordBO -> new RepaySubmitResp()
                        .setRepaySerial(recordBO.getRepaySerial())
                        .setChannelRepaySerial(recordBO.getChannelRepaySerial())
                        .setRepayStatus(recordBO.getRepayStatus().getRepayStatus())
                        .setCode(ObjectUtils.defaultIfNull(recordBO.getCode().getCode(), ResponseEnum.SUCCESS.getCode()))
                        .setMsg(ObjectUtils.defaultIfNull(recordBO.getMessage(), ResponseEnum.SUCCESS.getMsg())))
                .orElse(null);
    }


    /**
     * 初始化还款记录
     *
     * @param repaySubmitBO 还款提交业务对象
     */
    public void initRepayRecord(RepaySubmitBO repaySubmitBO) {
        if (StringUtils.isBlank(repaySubmitBO.getRequestSource())) {
            repaySubmitBO.setRequestSource(repaySubmitBO.getChannel());
        }
        RepayRecordBO repayRecordBO = RepayMapping.INSTANCE.convertRepayRecordBO(repaySubmitBO);
        repayRecordBO.setCode(ResponseEnum.SUCCESS)
                .setMessage(RepayStatusEnum.INIT.getMessage())
                .setRepayStatus(RepayStatusEnum.INIT);
        final RepayRecord repayRecord = RepayMapping.INSTANCE.convertRepayRecord(repayRecordBO);
        repayRecordRepository.save(repayRecord);
    }

    /**
     * <strong>插入还款记录</strong>
     * 
     * @param repayMultipleSubmitBO 还款提交业务对象
     * @param responseEnum 异常码
     * @param repayStatusEnum 还款状态
     */
    @Transactional(transactionManager = "transactionManager")
    public void insertMultipleOrderRepayRecord(RepayMultipleSubmitBO repayMultipleSubmitBO, ResponseEnum responseEnum, RepayStatusEnum repayStatusEnum) {
        if (StringUtils.isBlank(repayMultipleSubmitBO.getRequestSource())) {
            repayMultipleSubmitBO.setRequestSource(repayMultipleSubmitBO.getChannel());
        }
        List<RepayRecord> repayRecordList = RepayMapping.INSTANCE.convertRepayMultipleSubmitBO2RepayRecordPOList(repayMultipleSubmitBO);
        repayRecordList = repayRecordList.stream().map( record -> {
            return record.setCode(responseEnum).setMessage(responseEnum.getMsg()).setRepayStatus(repayStatusEnum);
        }).collect(Collectors.toList());
        repayRecordRepository.batchSave(repayRecordList);
    }

    /**
     * 还款申请提交
     *
     * @param repaySubmitBO     还款提交请求
     * @param repayTrialOrderBO 还款试算请求
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT)
    public void repayApplySubmit(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, RepayTrialOrderBO repayTrialOrderBO) {
        //根据卡号获取银行卡信息
        ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
        CardBO cardBO = customerCenterDelegator.getCardInfoByCardNo(repaySubmitBO.getBankCardNo());
        if (cardBO == null) {
            throw new ApiBizException(ResponseEnum.BIND_CARD_RECORD_NOT_EXIST);
        }
        //发起还款请求
        IRepayEngineDelegator repayEngineDelegator = delegatorFactory.getDelegator(IRepayEngineDelegator.class);
        RepayApplyResultBO repaySubmitResultBO;
        try {
            repaySubmitResultBO = repayEngineDelegator.repaySubmit(repaySubmitBO, repayTrialOrderBO, cardBO);
        } catch (Exception e) {
            //异常按照提交成功处理。避免重复扣款
            repaySubmitResultBO = new RepayApplyResultBO().setRepayStatus(RepayStatusEnum.PROCESSING);
            log.warn("提交RE还款异常:{}", e.getMessage());
        }

        if (RepayStatusEnum.PROCESSING == repaySubmitResultBO.getRepayStatus()) {
            repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_SUCCESS);
        } else {
            repaySubmitBO.setRepayStatus(RepayStatusEnum.SUBMIT_FAILED);
        }
        //更新数据库
        this.repayUpdate(repaySubmitBO);
    }
    
    /**
     * 还款额度恢复
     * @param repayMultipleSubmitBO
     * @return 还款额度恢复状态
     */
    public boolean repayLimitRecover(RepayMultipleSubmitBO repayMultipleSubmitBO) {
        //发起还款请求
        IRepayEngineDelegator repayEngineDelegator = delegatorFactory.getDelegator(IRepayEngineDelegator.class);
        try {
            RepayApplyResultBO result = repayEngineDelegator.synApplySubmit(repayMultipleSubmitBO);
            if (result.getRepayStatus() == RepayStatusEnum.SUCCESS) {
                repayMultipleSubmitBO.setCode(ResponseEnum.SUCCESS)
                                     .setMsg(ResponseEnum.SUCCESS.getMsg());
                repayMultipleSubmitBO.setRepayStatus(RepayStatusEnum.SUCCESS);
            }
            return result.getRepayStatus() == RepayStatusEnum.SUCCESS;
        } catch (Exception e) {
            log.warn("提交RE还款额度恢复异常", e);
            repayMultipleSubmitBO.setCode(ResponseEnum.CALL_EXTERNAL_ERROR)
             .setMsg("提交RE还款额度恢复异常");
            repayMultipleSubmitBO.setRepayStatus(RepayStatusEnum.PROCESSING);
            return Boolean.FALSE;
        }
    }

    /**
     * 根据内部还款流水号查询还款记录
     *
     * @param channel     渠道
     * @param repaySerial 内部还款流水号
     * @return 还款记录
     */
    public RepayRecordBO queryRepayRecordByChannelAndRepaySerial(String channel, String repaySerial) {
        final RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerial(channel, repaySerial);
        return Optional.ofNullable(repayRecord).map(RepayMapping.INSTANCE::convertRepayRecordBO).orElse(null);
    }

    /**
     * 根据内部还款流水号查询还款记录
     *
     * @param repaySerial 内部还款流水号
     * @return 还款记录
     */
    public List<RepayRecordBO> queryListRepayRecordByRepaySerial(String repaySerial) {
        final List<RepayRecord> repayRecordList = repayRecordRepository.queryListByRepaySerial(repaySerial);
        return Optional.ofNullable(repayRecordList).map(RepayMapping.INSTANCE::convertRepayRecordBOList).orElse(Lists.newArrayList());
    }
    /**
     * 根据内部还款流水号查询还款记录
     * @param channel channel
     * @param channelRepaySerial 还款流水号
     * @return 还款记录
     */
    public List<RepayRecordBO> queryRepayMultipleSubmitRecordByChannelRepaySerial(String channel,String channelRepaySerial){
        final List<RepayRecord> repayRecordList = repayRecordRepository.queryListByChannelSerialAndChannel(channel,channelRepaySerial);
        if (CollectionUtils.isEmpty(repayRecordList)) {
            return Lists.newArrayList();
        }
        return repayRecordList.stream().map(repayRecord -> {
            return RepayMapping.INSTANCE.convertRepayMultipleRecordPO2RepayRecordBO(repayRecord,repayRecord.getChannelLoanId());
         }).collect(Collectors.toList());
    }

    /**
     * 根据渠道还款流水号查询还款记录
     *
     * @param channel            渠道
     * @param channelRepaySerial 渠道还款流水号
     * @return 还款记录
     */
    public RepayRecordBO queryRepayRecordByChannelAndChannelRepaySerial(String channel, String channelRepaySerial) {
        final RepayRecord repayRecord = repayRecordRepository.queryByChannelSerialAndChannel(channel, channelRepaySerial);
        return Optional.ofNullable(repayRecord).map(RepayMapping.INSTANCE::convertRepayRecordBO).orElse(null);
    }

    /**
     * 根据渠道还款流水号、渠道查询还款记录
     *
     * @param channel            渠道
     * @param channelRepaySerail 渠道还款流水号
     * @return 还款记录
     */
    public RepayRecordBO queryByChannelRepaySerial(String channel, String channelRepaySerail) {
        final RepayRecord repayRecord = repayRecordRepository.queryByChannelSerialAndChannel(channel, channelRepaySerail);
        return Optional.ofNullable(repayRecord).map(RepayMapping.INSTANCE::convertRepayRecordBO).orElse(null);
    }

    /**
     * 根据渠道、还款通知流水查询还款记录
     *
     * @param channel           渠道
     * @param repayNotifySerial 还款通知流水号
     * @return 还款记录
     */
    public RepayRecordBO queryByRepayNotifySerial(String channel, String repayNotifySerial) {
        final RepayRecord repayRecord = repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial);
        return Optional.ofNullable(repayRecord).map(RepayMapping.INSTANCE::convertRepayRecordBO).orElse(null);
    }


    /**
     * 根据还款流水号更新还款记录
     *
     * @param repayRecordBO 还款记录更新对象
     */
    public void repayUpdate(RepayRecordBO repayRecordBO) {
        final RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerial(repayRecordBO.getChannel(), repayRecordBO.getRepaySerial());
        ValidateUtil.checkArgument(repayRecord != null, "还款记录不存在");
        RepayMapping.INSTANCE.updateRepayRecord(repayRecord, repayRecordBO);
        repayRecordRepository.update(repayRecord);
    }

    /**
     * 根据还款流水号更新还款记录
     * 
     * @param repayRecordBO 还款记录更新对象
     */
    public void repayUpRepayStatus(RepayRecordBO repayRecordBO) {
        final List<RepayRecord> repayRecordList = repayRecordRepository.queryBychannelAndRepaySerialList(repayRecordBO.getChannel(), repayRecordBO.getRepaySerial());
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(repayRecordList), "还款记录不存在");
        repayRecordList.stream().forEach(repayRecord -> {
            RepayMapping.INSTANCE.updateRepayRecord(repayRecord, repayRecordBO);
            repayRecordRepository.update(repayRecord);
        });
    }
    
    /**
     * 根据还款流水号更新还款记录
     * 
     * @param repayMultipleSubmitBO 还款记录更新对象
     */
    @Transactional(transactionManager = "transactionManager")
    public void repayUpRepayStatus(RepayMultipleSubmitBO repayMultipleSubmitBO) {
        List<RepayRecordBO> list  = RepayMapping.INSTANCE.convertRepayMultipleSubmitBO2RepayRecordBOList(repayMultipleSubmitBO);
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(list), "还款记录不存在");
        list.forEach(repayRecordBO -> {
            final RepayRecord repayRecord = repayRecordRepository.queryByChannelAndRepaySerialAndOrderNo(repayMultipleSubmitBO.getChannel(), repayMultipleSubmitBO.getRepaySerial()
                    , repayRecordBO.getOrderNo());
            RepayMapping.INSTANCE.updateRepayRecord(repayRecord, repayRecordBO);
            repayRecordRepository.update(repayRecord);
        });
    }

    /**
     * 根据还款流水号更新还款记录
     *
     * @param repaySubmitBO 还款记录更新对象
     */
    public void repayUpdate(RepaySubmitBO repaySubmitBO) {
        final RepayRecordBO repayRecordBO = RepayMapping.INSTANCE.convertRepayRecordBO(repaySubmitBO);
        this.repayUpdate(repayRecordBO);
    }
    
    /**
     * 更新还款状态
     *
     * @param channel         渠道
     * @param repaySerial     还款流水号
     * @param repayStatusEnum 还款状态
     */
    public void repayStatusUpdate(String channel, String repaySerial, RepayStatusEnum repayStatusEnum) {
        RepayRecordBO repayRecordBO = new RepayRecordBO()
                .setChannel(channel)
                .setRepaySerial(repaySerial)
                .setRepayStatus(repayStatusEnum)
                .setMessage(repayStatusEnum.getMessage());
        this.repayUpdate(repayRecordBO);
    }

    /**
     * 更新还款通知流水号
     *
     * @param id           主键ID
     * @param repayNotifySerial 还款通知流水号
     */
    public void updateRepayNotifySerial(Long id, String repayNotifySerial) {
        repayRecordRepository.updateRepayNotifySerial(id, repayNotifySerial);
    }

    /**
     * 补充还款扩展信息
     * @param repaySubmitBO 还款提交对象
     */
    public void enhanceExtendInfo(RepaySubmitBO repaySubmitBO) {
        final RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repaySubmitBO.getExtendInfo(), new RepayExtendInfo());
        extendInfo.setBankCardNo(repaySubmitBO.getBankCardNo());
        repaySubmitBO.setExtendInfo(extendInfo);
    }
    
    /**
     * 补充还款扩展信息
     * @param repayMultipleSubmitBO 还款提交对象
     */
    public void enhanceExtendInfo(RepayMultipleSubmitBO repayMultipleSubmitBO) {
        final RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repayMultipleSubmitBO.getExtendInfo(), new RepayExtendInfo());
        extendInfo.setBankCardNo(repayMultipleSubmitBO.getBankCardNo());
        repayMultipleSubmitBO.setExtendInfo(extendInfo);
    }
}
