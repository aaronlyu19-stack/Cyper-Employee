package cn.caijiajia.channelcoreapi.service.riskaccount;

import cn.caijiajia.channelcoreapi.config.ChannelBaseConfig;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.ApiProductCdEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import cn.caijiajia.channelcoreapi.constants.riskaccount.LimitChangeType;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.*;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAdjustBO.AdjustPrice;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.repository.RiskAccountOperationRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.api.consumer.RiskAccountBlockCodeChangeConsumer.BLOCKED_OPERATE_TYPE_ADD;

/**
 * <pre>
 * 额度账户管理相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/10
 */
@Slf4j
@Service
public class RiskAccountOperationService {

    @Autowired
    private RiskAccountOperationRecordRepository riskAccountOperationRecordRepository;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepayRecordService repayRecordService;
    @Autowired
    private NodeCodeUtil nodeCodeUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private CreditCoreService creditCoreService;

    /**
     * 基于还款明细文件批量恢复额度
     *
     * @param channel            渠道
     * @param repayDetailFileMap 按还款流水号分组的还款明细文件Map
     * @param repayRecordMap     按还款流水号分组的还款记录Map
     */
    public void limitRecoverByRepayDetailFile(String channel, Map<String, List<LoanRepayDetailFile>> repayDetailFileMap, Map<String, List<RepayRecord>> repayRecordMap) {
        if (MapUtils.isEmpty(repayDetailFileMap)) {
            log.debug("还款明细文件为空，无需处理额度恢复");
            return;
        }

        // 遍历每个还款流水号对应的明细数据
        for (Map.Entry<String, List<LoanRepayDetailFile>> entry : repayDetailFileMap.entrySet()) {
            String repaySerialNo = entry.getKey();
            List<LoanRepayDetailFile> detailFiles = entry.getValue();
            LoanRepayDetailFile firstDetailFile = detailFiles.get(0);
            String uid = firstDetailFile.getUid();

            // 构建额度恢复请求对象
            LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
            limitRecoverBO.setChannel(channel);
            limitRecoverBO.setUid(uid);
            limitRecoverBO.setBizSerial(repaySerialNo);
            limitRecoverBO.setExtraBizNo(repaySerialNo);
            limitRecoverBO.setEventType(LimitChangeType.REPAY);

            try {
                // 幂等校验
                if (hasSuccessRecord(channel, repaySerialNo, uid, RiskAccountOperationEnum.LIMIT_RECOVER)) {
                    log.info("已存在执行成功的记录，跳过处理, repaySerialNo={}", repaySerialNo);
                    continue;
                }

                // 获取还款记录
                List<RepayRecord> repayRecords = repayRecordMap.get(repaySerialNo);
                if (CollectionUtils.isEmpty(repayRecords)) {
                    throw new ApiBizException(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED, "未找到还款记录");
                }

                // 计算还款本金总额
                int totalRepayPrin = detailFiles.stream()
                        .filter(file -> file.getRepayPrin() != null)
                        .mapToInt(LoanRepayDetailFile::getRepayPrin)
                        .sum();

                // 计算还款金额总额
                int totalRepayAmount = repayRecords.stream()
                        .filter(record -> record.getRepayAmount() != null)
                        .mapToInt(RepayRecord::getRepayAmount)
                        .sum();

                // 校验还款本金不能大于还款金额
                if (totalRepayPrin > totalRepayAmount) {
                    throw new ApiBizException(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED,
                            String.format("还款本金大于还款金额, totalRepayPrin=%d, totalRepayAmount=%d", totalRepayPrin, totalRepayAmount));
                }

                // 校验还款本金必须大于0
                if (totalRepayPrin <= 0) {
                    throw new ApiBizException(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED,
                            String.format("还款本金必须大于0, totalRepayPrin=%d", totalRepayPrin));
                }

                // 执行额度恢复
                limitRecoverBO.setAmount(totalRepayPrin);
                log.info("开始恢复额度, channel={}, repaySerialNo={}, uid={}, amount={}", channel, repaySerialNo, uid, totalRepayPrin);
                this.limitRecover(limitRecoverBO);

            } catch (Exception e) {
                log.error("额度恢复失败, channel={}, repaySerialNo={}, uid={}", channel, repaySerialNo, uid, e);
                String errorMsg = StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.NOTIFY_ERROR.getMsg());
                limitRecoverBO.setCode(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED);
                limitRecoverBO.setMsg(errorMsg);
                final RiskAccountOperationRecord riskAccountOperationRecord = this.findByChannelAndRequestSerial(channel, repaySerialNo, RiskAccountOperationEnum.LIMIT_RECOVER, uid);
                if (riskAccountOperationRecord == null) {
                    this.saveRiskAccountOperationRecord(RiskAccountOperationEnum.LIMIT_RECOVER, limitRecoverBO,
                            limitRecoverBO.getCode(), limitRecoverBO.getMsg());
                }
            } finally {
                // 更新额度账户操作记录状态
                final AccountAdjustBO accountAdjustBO = getAccountAdjustBO(limitRecoverBO);
                this.updateRiskAccountOperationStatus(accountAdjustBO);
            }
        }
    }

    /**
     * 额度恢复
     *
     * @param limitRecoverBO 额度恢复业务对象
     * @return 额度恢复业务对象
     */
    public LimitRecoverBO limitRecover(LimitRecoverBO limitRecoverBO) {
        try {
            // 获取用户id
            String uid = limitRecoverBO.getUid();
            if (StringUtils.isBlank(uid)) {
                uid = this.getUid(limitRecoverBO).orElseThrow(() -> new ApiBizException(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED, "用户不存在"));
                limitRecoverBO.setUid(uid);
            }

            // 组装交易流水号 和 额度账户节点
            final String channel = limitRecoverBO.getChannel();
            limitRecoverBO.setNodeCode(nodeCodeUtil.getHeavyNodeCode(ApiProductCdEnum.API_CREDIT_GUARANTEE.name(), channel));
            limitRecoverBO.setTransSerial(ApiProductCdEnum.API_CREDIT_GUARANTEE.name() + limitRecoverBO.getExtraBizNo());

            // 调用额度系统恢复额度
            final IRiskAccountDelegator riskAccountDelegator = delegatorFactory.getRiskAccountDelegator();
            riskAccountDelegator.limitRecover(limitRecoverBO);

            // 构建成功返回
            limitRecoverBO.setCode(ResponseEnum.SUCCESS);
            limitRecoverBO.setMsg(ResponseEnum.SUCCESS.getMsg());
        } catch (Exception e) {
            log.warn("limitRecover error", e);
            // 构建异常返回
            final String errorMsg = StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.NOTIFY_ERROR.getMsg());
            limitRecoverBO.setCode(ResponseEnum.CREDIT_ACCOUNT_LIMIT_RECOVER_FAILED);
            limitRecoverBO.setMsg(errorMsg);
        } finally {
            // 保存操作记录
            final RiskAccountOperationRecord riskAccountOperationRecord = this.findByChannelAndRequestSerial(limitRecoverBO.getChannel(), limitRecoverBO.getBizSerial(), RiskAccountOperationEnum.LIMIT_RECOVER, limitRecoverBO.getUid());
            if (riskAccountOperationRecord == null) {
                this.saveRiskAccountOperationRecord(RiskAccountOperationEnum.LIMIT_RECOVER, limitRecoverBO, limitRecoverBO.getCode(), limitRecoverBO.getMsg());
            }
        }

        return limitRecoverBO;
    }

    /**
     * 定价调整
     *
     * @param adjustPriceList 定价调整列表
     */
    public void pricingChange(List<AdjustPrice> adjustPriceList) {
        for (AdjustPrice adjustPrice : adjustPriceList) {
            final String channel = adjustPrice.getChannel();
            final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
            final String creditLimitChangeNotifyUrl = creditConfig.getQuotaAndFeeChangeNotify();
            if (StringUtils.isBlank(creditLimitChangeNotifyUrl)) {
                log.warn("定价变更回调地址未配置,忽略");
                continue;
            }
            // TODO: 2025/4/11
        }
    }

    /**
     * 额度有效期调整
     *
     * @param riskAccountExpireChangeBO 额度过期信息
     */
    public void accountExpireChange(RiskAccountExpireChangeBO riskAccountExpireChangeBO) {
        final String channel = riskAccountExpireChangeBO.getChannel();
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        final String quotaExpiredNotify = creditConfig.getQuotaExpiredNotify();
        if (StringUtils.isBlank(quotaExpiredNotify)) {
            log.warn("额度过期回调地址未配置,忽略");
            return;
        }
        riskAccountExpireChangeBO.setBizSerial(RandomUtil.uuid());
        // 回调渠道
        notifyRiskAccountChange(RiskAccountOperationEnum.EXPIRE_CHANGE, riskAccountExpireChangeBO, channel, quotaExpiredNotify);
    }


    /**
     * 管制码变更
     *
     * @param riskAccountBlockCodeChangeBO 管制码变更信息
     */
    public void blockCodeChange(RiskAccountBlockCodeChangeBO riskAccountBlockCodeChangeBO) {
        final String channel = riskAccountBlockCodeChangeBO.getChannel();
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        final String userBlockedNotify = creditConfig.getUserBlockedNotify();
        if (StringUtils.isBlank(userBlockedNotify)) {
            log.warn("用户被管制回调地址未配置,忽略");
            return;
        }

        // 获取管制过期时间
        final String uid = riskAccountBlockCodeChangeBO.getUid();
        final List<RiskAccountBlockCodeBO> riskAccountBlockCodeList = riskAccountService.queryRiskAccountBlockCodeList(uid);
        if (BLOCKED_OPERATE_TYPE_ADD.equals(riskAccountBlockCodeChangeBO.getOperateType()) && CollectionUtils.isEmpty(riskAccountBlockCodeList)) {
            log.warn("新增管制码但实际无管制码,忽略");
            return;
        }
        if (CollectionUtils.isNotEmpty(riskAccountBlockCodeList)) {
            riskAccountBlockCodeList.stream()
                    .filter(riskAccountBlockCodeBO -> riskAccountBlockCodeBO.getExpireDate() != null)
                    .max(Comparator.comparing(RiskAccountBlockCodeBO::getExpireDate))
                    .map(RiskAccountBlockCodeBO::getExpireDate)
                    .ifPresent(riskAccountBlockCodeChangeBO::setMaxExpireDate);
        }

        // 回调渠道
        notifyRiskAccountChange(RiskAccountOperationEnum.BLOCK_CODE_CHANGE, riskAccountBlockCodeChangeBO, channel, userBlockedNotify);
    }

    /**
     * 授信额度变更
     *
     * @param apiChangesDomList 调额明细
     */
    public void creditLimitChange(List<RiskAccountCreditLimitChangeDetailBO> apiChangesDomList) {
        for (RiskAccountCreditLimitChangeDetailBO riskAccountCreditLimitChangeDetailBO : apiChangesDomList) {
            final String channel = riskAccountCreditLimitChangeDetailBO.getChannel();
            final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
            final String creditLimitChangeNotifyUrl = creditConfig.getQuotaAndFeeChangeNotify();
            if (StringUtils.isBlank(creditLimitChangeNotifyUrl)) {
                log.warn("额度变更回调地址未配置,忽略");
                continue;
            }
            // 计算额度变更前值
            riskAccountCreditLimitChangeDetailBO.setBeforeCreditLimit(riskAccountCreditLimitChangeDetailBO.getCreditLimit() - riskAccountCreditLimitChangeDetailBO.getAdjustLimit());
            riskAccountCreditLimitChangeDetailBO.setBeforeAvailableLimit(riskAccountCreditLimitChangeDetailBO.getAvailableLimit() - riskAccountCreditLimitChangeDetailBO.getAdjustLimit());

            // 回调渠道
            notifyRiskAccountChange(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, riskAccountCreditLimitChangeDetailBO, channel, creditLimitChangeNotifyUrl);
        }
    }

    /**
     * 账户调整申请
     *
     * @param accountAdjustBO 额度调整信息
     */
    public void accountAdjustApply(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final String bizSerial = accountAdjustBO.getBizSerial();
        final RiskAccountOperationEnum operation = accountAdjustBO.getOperation();
        final String uid = accountAdjustBO.getUid();
        // 幂等检查
        final RiskAccountOperationRecord accountOperationRecord = riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, bizSerial, operation, uid);
        if (accountOperationRecord != null) {
            accountAdjustBO.setCode(accountOperationRecord.getCode());
            accountAdjustBO.setMsg(accountOperationRecord.getMessage());
            accountAdjustBO.setAdjustStatus(Optional.ofNullable(accountOperationRecord.getOperationStatus()).map(AccountAdjustStatus::valueOf).orElse(AccountAdjustStatus.PROCESSING));
        } else {
            // 调额通知
            this.creditLimitAndPricingAdjust(accountAdjustBO);
            // 更新额度调整状态
            if (ResponseEnum.SUCCESS.equals(accountAdjustBO.getCode())) {
                accountAdjustBO.setAdjustStatus(AccountAdjustStatus.PROCESSING);
            } else {
                accountAdjustBO.setAdjustStatus(AccountAdjustStatus.FAILED);
            }
            this.updateRiskAccountOperationStatus(accountAdjustBO);
        }
    }

    /**
     * 账户调整申请查询
     *
     * @param accountAdjustBO 额度调整信息
     */
    public void accountAdjustQuery(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final String bizSerial = accountAdjustBO.getBizSerial();
        final RiskAccountOperationEnum operation = accountAdjustBO.getOperation();
        final String uid = accountAdjustBO.getUid();
        final RiskAccountOperationRecord accountOperationRecord = riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, bizSerial, operation, uid);
        // 查询记录为空则抛出异常
        if (accountOperationRecord == null) {
            throw new ApiBizException(ResponseEnum.CREDIT_ACCOUNT_LIMIT_ADJUST_NULL);
        }

        accountAdjustBO.setCode(accountOperationRecord.getCode());
        accountAdjustBO.setMsg(accountOperationRecord.getMessage());

        // 终态直接返回结果
        if (AccountAdjustStatus.FAILED.toString().equals(accountOperationRecord.getOperationStatus())
                || AccountAdjustStatus.SUCCESS.toString().equals(accountOperationRecord.getOperationStatus())) {
            accountAdjustBO.setAdjustStatus(AccountAdjustStatus.valueOf(accountOperationRecord.getOperationStatus()));
            return;
        }

        // 渠道查询地址未配置的,返回处理中,等待渠道主动通知
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        final String quotaAndFeeChangeQueryUrl = creditConfig.getQuotaAndFeeChangeQueryUrl();
        if (StringUtils.isBlank(quotaAndFeeChangeQueryUrl)) {
            accountAdjustBO.setAdjustStatus(AccountAdjustStatus.PROCESSING);
            return;
        }

        // 查询渠道额度调账结果
        final AccountAdjustResponse accountAdjustResponse = channelGwService.sendMsg(channel, quotaAndFeeChangeQueryUrl, accountAdjustBO, AccountAdjustResponse.class);
        AccountAdjustStatus adjustStatus;
        if (accountAdjustResponse != null && ChannelGwStatus.SUCCESS.equals(accountAdjustResponse.getStatus())) {
            adjustStatus = accountAdjustResponse.getAdjustStatus();
        } else {
            // 渠道查询失败,返回处理中,等待渠道主动通知 或 重试请求
            adjustStatus = AccountAdjustStatus.PROCESSING;
        }

        // 更新渠道调整状态
        accountAdjustBO.setAdjustStatus(Optional.ofNullable(adjustStatus).orElse(AccountAdjustStatus.PROCESSING));
        this.updateRiskAccountOperationStatus(accountAdjustBO);
    }

    /**
     * 查询额度调整记录
     *
     * @param channel   渠道
     * @param bizSerial 业务流水号
     * @param operation 操作类型
     * @param uid 用户id
     * @return 额度调整记录
     */
    public RiskAccountOperationRecord findByChannelAndRequestSerial(String channel, String bizSerial, RiskAccountOperationEnum operation, String uid) {
        return riskAccountOperationRecordRepository.findOneByChannelAndSerialAndType(channel, bizSerial, operation, uid);
    }

    /**
     * 调额调价
     *
     * @param accountAdjustBO 调额明细
     */
    public void creditLimitAndPricingAdjust(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        final String creditLimitChangeNotifyUrl = creditConfig.getQuotaAndFeeChangeNotify();
        if (StringUtils.isBlank(creditLimitChangeNotifyUrl)) {
            log.warn("调额调价回调地址未配置,忽略");
            accountAdjustBO.setCode(ResponseEnum.SUCCESS);
            accountAdjustBO.setMsg(ResponseEnum.SUCCESS.getMsg());
            return;
        }

        // 回调渠道
        notifyRiskAccountChange(accountAdjustBO.getOperation(), accountAdjustBO, channel, creditLimitChangeNotifyUrl);
    }

    /**
     * 风险账户变更通知
     *
     * @param riskAccountOperationEnum 账户变更操作枚举
     * @param notifyData               通知数据
     * @param channel                  渠道
     * @param notifyUrl                通知地址
     */
    protected void notifyRiskAccountChange(RiskAccountOperationEnum riskAccountOperationEnum, BaseNotifyBO notifyData, String channel, String notifyUrl) {
        try {
            // 获取进件流水号
            final String uid = notifyData.getUid();
            if (StringUtils.isBlank(notifyData.getChannelCreditSerial())) {
                final CreditApplyRecord acceptApplyRecord = creditQueryService.findAcceptApplyRecord(channel, uid);
                if (acceptApplyRecord != null) {
                    notifyData.setCuid(acceptApplyRecord.getCuid());
                    notifyData.setChannelCreditSerial(acceptApplyRecord.getRequestSerial());
                    //增加授信额度信息查询
                    CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(channel, uid, notifyData.getChannelCreditSerial());
                    notifyData.setCreditLimitBO(creditLimitBO);
                }
            }
            // 推送渠道
            final BaseChannelGwResult baseChannelGwResult = channelGwService.sendMsg(channel, notifyUrl, notifyData, BaseChannelGwResult.class);
            if (baseChannelGwResult != null && ChannelGwStatus.SUCCESS.equals(baseChannelGwResult.getStatus())) {
                notifyData.setCode(ResponseEnum.SUCCESS);
                notifyData.setMsg(ResponseEnum.SUCCESS.getMsg());
            } else {
                notifyData.setCode(ResponseEnum.NOTIFY_ERROR);
                notifyData.setMsg(Optional.ofNullable(baseChannelGwResult).map(BaseChannelGwResult::getRetMsg).orElse(ResponseEnum.NOTIFY_ERROR.getMsg()));
            }
        } catch (Exception e) {
            log.error("额度账户变更回调异常", e);
            notifyData.setCode(ResponseEnum.NOTIFY_ERROR);
            notifyData.setMsg(StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.NOTIFY_ERROR.getMsg()));
        } finally {
            this.saveRiskAccountOperationRecord(riskAccountOperationEnum, notifyData, notifyData.getCode(), notifyData.getMsg());
        }
    }

    /**
     * 保存账户变更记录
     *
     * @param riskAccountOperationEnum 账户变更操作枚举
     * @param notifyData               通知数据
     * @param code                     响应码
     * @param message                  响应信息
     */
    protected void saveRiskAccountOperationRecord(RiskAccountOperationEnum riskAccountOperationEnum, BaseNotifyBO notifyData, ResponseEnum code, String message) {
        RiskAccountOperationRecord riskAccountOperationRecord = new RiskAccountOperationRecord();
        riskAccountOperationRecord.setOperationInfo(JSON.toJSONString(notifyData));
        riskAccountOperationRecord.setCode(code);
        riskAccountOperationRecord.setMessage(message);
        riskAccountOperationRecord.setChannel(notifyData.getChannel());
        riskAccountOperationRecord.setUid(notifyData.getUid());
        riskAccountOperationRecord.setBizSerial(notifyData.getBizSerial());
        riskAccountOperationRecord.setOperationType(riskAccountOperationEnum);
        riskAccountOperationRecordRepository.save(riskAccountOperationRecord);
    }

    /**
     * 保存账户变更记录
     *
     * @param riskAccountOperationEnum 账户变更操作枚举
     * @param notifyData               通知数据
     * @param code                     响应码
     * @param message                  响应信息
     * @param operationStatus          操作状态
     */
    protected void saveRiskAccountOperationRecord(RiskAccountOperationEnum riskAccountOperationEnum, BaseNotifyBO notifyData, ResponseEnum code, String message, String operationStatus) {
        RiskAccountOperationRecord riskAccountOperationRecord = new RiskAccountOperationRecord();
        riskAccountOperationRecord.setOperationInfo(JSON.toJSONString(notifyData));
        riskAccountOperationRecord.setCode(code);
        riskAccountOperationRecord.setMessage(message);
        riskAccountOperationRecord.setChannel(notifyData.getChannel());
        riskAccountOperationRecord.setUid(notifyData.getUid());
        riskAccountOperationRecord.setBizSerial(notifyData.getBizSerial());
        riskAccountOperationRecord.setOperationType(riskAccountOperationEnum);
        riskAccountOperationRecord.setOperationStatus(operationStatus);
        riskAccountOperationRecordRepository.save(riskAccountOperationRecord);
    }

    /**
     * 更新账户变更记录状态
     *
     * @param accountAdjustBO 额度变更详情
     */
    public void updateRiskAccountOperationStatus(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final String bizSerial = accountAdjustBO.getBizSerial();
        final RiskAccountOperationEnum operation = accountAdjustBO.getOperation();
        final String uid = accountAdjustBO.getUid();
        ValidateUtil.checkArgument(StringUtils.isNotBlank(channel), ResponseEnum.PARAM_ERROR, "渠道不能为空");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(bizSerial), ResponseEnum.PARAM_ERROR, "业务流水号不能为空");
        ValidateUtil.checkArgument(accountAdjustBO.getAdjustStatus() != null, ResponseEnum.PARAM_ERROR, "调整状态不能为空");
        // 查询账户变更记录
        List<RiskAccountOperationRecord> accountOperationRecordList;
        if (operation != null) {
            ValidateUtil.checkArgument(StringUtils.isNotBlank(uid), ResponseEnum.PARAM_ERROR, "用户ID不能为空");
            accountOperationRecordList = riskAccountOperationRecordRepository.findByChannelAndSerialAndType(channel, bizSerial, operation, uid);
        } else {
            accountOperationRecordList = riskAccountOperationRecordRepository.findByChannelAndRequestSerial(channel, bizSerial);
        }
        if (CollectionUtils.isEmpty(accountOperationRecordList)) {
            log.warn("渠道{}-流水号{}-账户变更记录不存在-忽略", channel, bizSerial);
            return;
        }

        for (RiskAccountOperationRecord accountOperationRecord : accountOperationRecordList) {
            final AccountAdjustStatus adjustStatus = accountAdjustBO.getAdjustStatus();
            if (AccountAdjustStatus.PROCESSING.equals(adjustStatus) && AccountAdjustStatus.PROCESSING.toString().equals(accountOperationRecord.getOperationStatus())) {
                log.warn("渠道{}-流水号{}-账户变更记录状态更新为处理中-忽略", channel, bizSerial);
                continue;
            }
            accountOperationRecord.setOperationStatus(adjustStatus.toString());
            Optional.ofNullable(accountAdjustBO.getCode()).ifPresent(accountOperationRecord::setCode);
            Optional.ofNullable(accountAdjustBO.getMsg()).ifPresent(accountOperationRecord::setMessage);
            riskAccountOperationRecordRepository.update(accountOperationRecord);
        }
    }

    /**
     * 账户调整申请
     *
     * @param accountAdjustBO 额度变更详情
     */
    public void riskAccountAdjustApply(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final String bizSerial = accountAdjustBO.getBizSerial();
        try {
            // 查询用户id
            final String uid = userService.getUidOrThrow(channel, accountAdjustBO.getCuid(), accountAdjustBO.getChannelCreditSerial());
            // 查询额度信息
            final CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(channel, uid);
            accountAdjustBO.setCreditLimitBO(creditLimitBO);
            accountAdjustBO.setUid(creditLimitBO.getUid());
            // 推送资信数据
            this.pushData(accountAdjustBO);
            // 风险审核
            final IRiskDelegator riskDelegator = delegatorFactory.getDelegator(IRiskDelegator.class);
            final RiskAccountAdjustBO riskAccountAdjustBO = riskDelegator.accountAdjust(accountAdjustBO);

            // 设置风险审核结果
            accountAdjustBO.setAdjustStatus(riskAccountAdjustBO.getStatus().getAdjustStatus());
            accountAdjustBO.setCode(ResponseEnum.SUCCESS);
            accountAdjustBO.setMsg(StringUtils.defaultIfBlank(riskAccountAdjustBO.getResponseMsg(), ResponseEnum.SUCCESS.getMsg()));
        } catch (Exception e) {
            log.error("渠道{}-流水号{}-账户调整申请异常", channel, bizSerial, e);
            if (e instanceof ApiBizException) {
                ApiBizException apiBizException = (ApiBizException) e;
                final ResponseEnum errorResponseEnum = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
                accountAdjustBO.setCode(errorResponseEnum);
                accountAdjustBO.setMsg(StringUtils.defaultIfBlank(apiBizException.getMessage(), errorResponseEnum.getMsg()));
            } else {
                accountAdjustBO.setCode(ResponseEnum.SYS_ERROR);
                accountAdjustBO.setMsg(StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.SYS_ERROR.getMsg()));
            }
            accountAdjustBO.setAdjustStatus(AccountAdjustStatus.FAILED);
        } finally {
            // 保存调额记录
            final AccountAdjustType adjustType = accountAdjustBO.getAdjustType();
            final String adjustStatus = Optional.ofNullable(accountAdjustBO.getAdjustStatus()).map(AccountAdjustStatus::toString).orElse(null);
            if (AccountAdjustType.creditLimitChangeIndicator(adjustType)) {
                this.saveRiskAccountOperationRecord(RiskAccountOperationEnum.CREDIT_LIMIT_CHANGE, accountAdjustBO, accountAdjustBO.getCode(), accountAdjustBO.getMsg(), adjustStatus);
            }
            // 保存调价记录
            if (AccountAdjustType.pricingChangeIndicator(adjustType)) {
                this.saveRiskAccountOperationRecord(RiskAccountOperationEnum.PRICING_CHANGE, accountAdjustBO, accountAdjustBO.getCode(), accountAdjustBO.getMsg(), adjustStatus);
            }
        }
    }

    /**
     * <strong>额度账户调整资信数据保存</strong>
     * <p>
     * 使用场景：调额调价场景下的资信数据推送到资信平台
     *
     * @param accountAdjustBO 额度账户调整业务对象
     * @throws IllegalArgumentException 如果 accountAdjustBO 为空
     * @throws ApiBizException          如果资信数据推送失败
     */
    public void pushData(AccountAdjustBO accountAdjustBO) {
        if (accountAdjustBO == null) {
            throw new IllegalArgumentException("accountAdjustBO cannot be null");
        }

        Map<String, Object> creditCoreData = accountAdjustBO.getCreditCoreData();

        // 推送资信数据到资信平台
        creditCoreService.pushCreditData(
                accountAdjustBO.getChannel(),
                accountAdjustBO.getUid(),
                accountAdjustBO.getBizSerial(),
                creditCoreData);
    }

    /**
     * 账户调整结果查询
     *
     * @param accountAdjustBO 额度变更详情
     */
    public void riskAccountAdjustQuery(AccountAdjustBO accountAdjustBO) {
        final String channel = accountAdjustBO.getChannel();
        final String bizSerial = accountAdjustBO.getBizSerial();
        try {
            // 查询用户id
            final String uid = userService.getUidOrThrow(channel, accountAdjustBO.getCuid(), accountAdjustBO.getChannelCreditSerial());
            // 查询风险审核记录
            final List<RiskAccountOperationRecord> accountOperationRecordList = riskAccountOperationRecordRepository.findByChannelAndRequestSerial(channel, bizSerial, uid);
            ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(accountOperationRecordList), ResponseEnum.CREDIT_ACCOUNT_LIMIT_ADJUST_NULL);
            // 设置风险审核结果
            final RiskAccountOperationRecord riskAccountOperationRecord = accountOperationRecordList.get(0);
            accountAdjustBO.setAdjustStatus(Optional.ofNullable(riskAccountOperationRecord.getOperationStatus())
                    .map(AccountAdjustStatus::valueOf).orElse(AccountAdjustStatus.PROCESSING));
            accountAdjustBO.setCode(riskAccountOperationRecord.getCode());
            accountAdjustBO.setMsg(StringUtils.defaultIfBlank(riskAccountOperationRecord.getMessage(), ResponseEnum.SUCCESS.getMsg()));
            // 查询额度信息
            final CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(channel, uid);
            accountAdjustBO.setCreditLimitBO(creditLimitBO);
            accountAdjustBO.setUid(creditLimitBO.getUid());
        } catch (Exception e) {
            log.error("渠道{}-流水号{}查询额度调整结果异常", channel, bizSerial, e);
            if (e instanceof ApiBizException) {
                ApiBizException apiBizException = (ApiBizException) e;
                final ResponseEnum errorResponseEnum = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
                accountAdjustBO.setCode(errorResponseEnum);
                accountAdjustBO.setMsg(StringUtils.defaultIfBlank(apiBizException.getMessage(), errorResponseEnum.getMsg()));
            } else {
                accountAdjustBO.setCode(ResponseEnum.SYS_ERROR);
                accountAdjustBO.setMsg(StringUtils.defaultIfBlank(e.getMessage(), ResponseEnum.SYS_ERROR.getMsg()));
            }
        }

    }

    /**
     * 获取用户ID
     *
     * @param limitRecoverBO 额度恢复请求
     * @return 用户ID
     */
    protected Optional<String> getUid(LimitRecoverBO limitRecoverBO) {
        final String channel = limitRecoverBO.getChannel();
        // 通过借款流水号获取用户ID
        final String channelLendSerial = limitRecoverBO.getChannelLendSerial();
        if (StringUtils.isNotBlank(channelLendSerial)) {
            final LendRecord lendRecord = lendRecordService.queryByChannelSerialAndChannel(channel, channelLendSerial);
            if (lendRecord != null) {
                return Optional.ofNullable(lendRecord.getUid());
            }
        }
        // 通过还款流水号获取用户ID
        final String channelRepaySerial = limitRecoverBO.getChannelRepaySerial();
        if (StringUtils.isNotBlank(channelRepaySerial)) {
            final RepayRecordBO repayRecordBO = repayRecordService.queryByChannelRepaySerial(channel, channelRepaySerial);
            if (repayRecordBO != null) {
                return Optional.ofNullable(repayRecordBO.getUid());
            }
        }
        return Optional.empty();
    }


    /**
     * 幂等校验：检查是否已存在执行成功的记录
     *
     * @param channel       渠道
     * @param bizSerial     业务流水号
     * @param uid           用户ID
     * @param operationType 操作类型
     * @return true-已存在成功记录，false-不存在
     */
    private boolean hasSuccessRecord(String channel, String bizSerial, String uid, RiskAccountOperationEnum operationType) {
        try {
            List<RiskAccountOperationRecord> existRecords = riskAccountOperationRecordRepository
                    .findByChannelAndRequestSerial(channel, bizSerial, uid);

            if (CollectionUtils.isEmpty(existRecords)) {
                return false;
            }

            // 检查是否有成功的记录
            boolean hasSuccess = existRecords.stream()
                    .anyMatch(record -> "SUCCESS".equals(record.getOperationStatus())
                            && operationType.equals(record.getOperationType()));

            if (hasSuccess) {
                log.info("幂等校验：发现已存在成功记录, bizSerial={}, uid={}", bizSerial, uid);
            }

            return hasSuccess;
        } catch (Exception e) {
            log.error("幂等校验异常, bizSerial={}", bizSerial, e);
            // 校验异常时，为了安全，返回false继续处理
            return false;
        }
    }

    /**
     * 转换账户调整BO
     *
     * @param limitRecoverBO 额度恢复请求
     * @return 账户调整BO
     */
    private AccountAdjustBO getAccountAdjustBO(LimitRecoverBO limitRecoverBO) {
        AccountAdjustStatus adjustStatus;
        if (ResponseEnum.SUCCESS.equals(limitRecoverBO.getCode())) {
            adjustStatus = AccountAdjustStatus.SUCCESS;
        } else {
            adjustStatus = AccountAdjustStatus.FAILED;
        }
        final AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setChannel(limitRecoverBO.getChannel());
        accountAdjustBO.setBizSerial(limitRecoverBO.getBizSerial());
        accountAdjustBO.setAdjustStatus(adjustStatus);
        accountAdjustBO.setCode(limitRecoverBO.getCode());
        accountAdjustBO.setMsg(limitRecoverBO.getMsg());
        return accountAdjustBO;
    }

}
