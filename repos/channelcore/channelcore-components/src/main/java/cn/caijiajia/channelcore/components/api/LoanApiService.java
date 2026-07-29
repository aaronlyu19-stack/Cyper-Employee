package cn.caijiajia.channelcore.components.api;

import cn.caijiajia.channelcore.components.common.LogMonitorService;
import cn.caijiajia.channelcore.components.config.Configs;
import cn.caijiajia.channelcore.components.constants.LogMonitorKey;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.domain.loan.LoanLogBO;
import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.lend.LendIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendParamEnhanceService;
import cn.caijiajia.channelcore.components.service.loan.LoanDbService;
import cn.caijiajia.channelcore.components.service.loan.LoanIntegrationService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * <pre>
 * 账务动作相关服务
 * 负责处理账务同步相关的业务逻辑
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Slf4j
@Service
public class LoanApiService {

    @Autowired
    private LoanDbService loanDbService;

    @Autowired
    private UserDbService userDbService;

    @Autowired
    private LendDbService lendDbService;

    @Autowired
    private LendIntegrationService lendIntegrationService;

    @Autowired
    private LoanIntegrationService loanIntegrationService;

    @Autowired
    private LendParamEnhanceService lendParamEnhanceService;

    @Autowired
    private Configs configs;

    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 账务同步
     * <p>支持幂等，已处理的请求直接返回历史结果</p>
     *
     * @param loanSyncBO 账务同步业务对象
     * @return 账务同步结果
     */
    public LoanSyncBO syncLoan(LoanSyncBO loanSyncBO) {
        String channel = loanSyncBO.getChannel();
        String requestSerial = loanSyncBO.getRequestSerial();

        // 幂等性检查：如果已处理则直接返回历史结果
        LoanSyncRecord existingRecord = loanDbService.getByRequestSerialAndChannel(requestSerial, channel);
        if (existingRecord != null) {
            log.info("账务同步请求已处理, channel={}, requestSerial={}, status={}",
                    channel, requestSerial, existingRecord.getSyncStatus());
            return buildResultFromRecord(loanSyncBO, existingRecord);
        }

        // 执行账务同步业务逻辑
        try {
            enrichLoanSyncData(loanSyncBO, channel);
            loanIntegrationService.syncLoan(loanSyncBO);
            log.info("账务同步成功, channel={}, requestSerial={}, orderNo={}",
                    channel, requestSerial, loanSyncBO.getOrderNo());
        } catch (CjjServerException e) {
            log.error("账务同步业务异常, channel={}, requestSerial={}, error={}",
                    channel, requestSerial, e.getMessage(), e);
            handleSyncFailure(loanSyncBO, e.getMessage());
        } catch (Exception e) {
            log.error("账务同步系统异常, channel={}, requestSerial={}",
                    channel, requestSerial, e);
            handleSyncFailure(loanSyncBO, null);
        } finally {
            // 保存同步记录（成功或失败都保存）
            loanDbService.saveLoanSyncRecord(loanSyncBO);
        }

        return loanSyncBO;
    }

    /**
     * 从历史记录构建返回结果
     *
     * @param loanSyncBO 账务同步业务对象
     * @param record     历史记录
     * @return 填充后的业务对象
     */
    private LoanSyncBO buildResultFromRecord(LoanSyncBO loanSyncBO, LoanSyncRecord record) {
        loanSyncBO.setLoanSyncStatus(LoanSyncStatus.valueOf(record.getSyncStatus()));
        Optional.ofNullable(record.getCode())
                .map(ChannelBusinessErrorEnum::valueOf)
                .ifPresent(it -> {
                    loanSyncBO.setErrorEnum(it);
                    loanSyncBO.setCode(it.name());
                });
        loanSyncBO.setErrorMessage(record.getMsg());
        loanSyncBO.setMsg(record.getMsg());
        loanSyncBO.setUid(record.getUid());
        loanSyncBO.setOrderNo(record.getOrderNo());
        return loanSyncBO;
    }

    /**
     * 补充账务同步所需的数据
     *
     * @param loanSyncBO 账务同步业务对象
     * @param channel    渠道
     */
    private void enrichLoanSyncData(LoanSyncBO loanSyncBO, String channel) {
        // 1. 补充用户 UID
        UserInfo userInfo = userDbService.queryUserInfo(channel, loanSyncBO.getOpenId(), loanSyncBO.getUid());
        Checker.checkTrueThrowSeverException(userInfo != null,
                ChannelBusinessErrorEnum.PARAM_ERROR,
                String.format("参数异常: 用户不存在, channel=%s, openId=%s", channel, loanSyncBO.getOpenId()));
        String uid = userInfo.getUid();
        loanSyncBO.setUid(uid);
        setUidForLoanComponents(loanSyncBO, uid);

        // 2. 补充订单号
        LendOrder lendOrder = lendDbService.findOneByChannelAndChannelOrderNo(channel, loanSyncBO.getChannelOrderNo());
        Checker.checkTrueThrowSeverException(lendOrder != null,
                ChannelBusinessErrorEnum.PARAM_ERROR,
                String.format("参数异常: 订单不存在, channel=%s, channelOrderNo=%s", channel, loanSyncBO.getChannelOrderNo()));
        String orderNo = lendOrder.getOrderNo();
        loanSyncBO.setOrderNo(orderNo);
        setOrderNoForLoanComponents(loanSyncBO, orderNo);

        // 3. 如果是放款入账场景，补充放款相关信息
        if (Indicator.Y.equals(loanSyncBO.getLendIncome())) {
            enrichLendIncomeData(loanSyncBO, lendOrder);
        }

        // 4. 映射资金包信息（bank 和 assetId）
        enrichBankAndAssetInfo(loanSyncBO, channel);

        // 5. 校验外部综合费率
        checkExternalComprehensiveRate(channel, loanSyncBO.getLoanLog());
    }

    /**
     * 补充银行和资金包信息
     * <p>如果 loanLog 为空，将跳过资金包映射。这种情况通常表示请求数据不完整。</p>
     *
     * @param loanSyncBO 账务同步业务对象
     * @param channel    渠道
     */
    private void enrichBankAndAssetInfo(LoanSyncBO loanSyncBO, String channel) {
        LoanLogBO loanLog = loanSyncBO.getLoanLog();
        if (loanLog == null) {
            log.info("账务同步数据中 loanLog 为空, 跳过资金包映射, channel={}, orderNo={}",
                    channel, loanSyncBO.getOrderNo());
            return;
        }

        lendParamEnhanceService.enhanceBankAndAssetId(
                cn.caijiajia.channelcore.constants.enums.Indicator.N,
                channel,
                loanLog.getBank(),
                loanLog.getAssetId(),
                (bank, assetId) -> {
                    loanLog.setBank(bank);
                    loanLog.setAssetId(assetId);
                });
    }

    /**
     * 为账务相关组件设置用户 UID
     *
     * @param loanSyncBO 账务同步业务对象
     * @param uid        用户 UID
     */
    private void setUidForLoanComponents(LoanSyncBO loanSyncBO, String uid) {
        Optional.ofNullable(loanSyncBO.getLoanLog()).ifPresent(log -> log.setUid(uid));
        Optional.ofNullable(loanSyncBO.getTermLogs())
                .ifPresent(logs -> logs.forEach(log -> log.setUid(uid)));
        Optional.ofNullable(loanSyncBO.getTermExtLogs())
                .ifPresent(logs -> logs.forEach(log -> log.setUid(uid)));
    }

    /**
     * 为账务相关组件设置订单号
     *
     * @param loanSyncBO 账务同步业务对象
     * @param orderNo    订单号
     */
    private void setOrderNoForLoanComponents(LoanSyncBO loanSyncBO, String orderNo) {
        Optional.ofNullable(loanSyncBO.getLoanLog()).ifPresent(log -> log.setOrderNo(orderNo));
        Optional.ofNullable(loanSyncBO.getTermLogs())
                .ifPresent(logs -> logs.forEach(log -> log.setOrderNo(orderNo)));
        Optional.ofNullable(loanSyncBO.getTermExtLogs())
                .ifPresent(logs -> logs.forEach(log -> log.setOrderNo(orderNo)));
    }

    /**
     * 补充放款入账相关数据
     *
     * @param loanSyncBO 账务同步业务对象
     * @param lendOrder  放款订单
     */
    private void enrichLendIncomeData(LoanSyncBO loanSyncBO, LendOrder lendOrder) {
        // 设置放款流水号
        loanSyncBO.setLendSerial(lendOrder.getSerial());

        // 查询放款卡信息
        LendApplyInfoBo lendApplyInfoBo = new LendApplyInfoBo();
        lendApplyInfoBo.setLendSerial(loanSyncBO.getLendSerial());
        lendApplyInfoBo.setOrderNo(loanSyncBO.getOrderNo());

        LendApplyResp lendApplyResp = lendIntegrationService.getApplyResultStatus(lendApplyInfoBo);
        Checker.checkTrueThrowSeverException(lendApplyResp != null,
                ChannelBusinessErrorEnum.PARAM_ERROR, "参数异常: 放款记录不存在");

        // 设置放款卡ID
        Optional.ofNullable(loanSyncBO.getLoanLog())
                .ifPresent(log -> log.setBankCardId(lendApplyResp.getLendCardId()));
    }

    /**
     * 处理同步失败情况
     *
     * @param loanSyncBO   账务同步业务对象
     * @param errorMessage 错误信息
     */
    private void handleSyncFailure(LoanSyncBO loanSyncBO, String errorMessage) {
        loanSyncBO.setCode(ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.name());
        loanSyncBO.setMsg(StringUtils.defaultIfBlank(
                errorMessage, ChannelBusinessErrorEnum.LOAN_SYNC_ERROR.getMsg()));
        loanSyncBO.setLoanSyncStatus(LoanSyncStatus.FAIL);
    }

    /**
     * 校验外部综合费率是否超限
     *
     * @param channel 渠道
     * @param loanLog 借据变更日志
     */
    private void checkExternalComprehensiveRate(String channel, LoanLogBO loanLog) {
        if (loanLog == null || loanLog.getExternalComprehensiveRate() == null) {
            return;
        }
        BigDecimal externalComprehensiveRate = loanLog.getExternalComprehensiveRate();
        BigDecimal rateLimit = configs.getExternalComprehensiveRateLimit();
        if (externalComprehensiveRate.compareTo(rateLimit) > 0) {
            logMonitorService.logMonitor(LogMonitorKey.LOAN_SYNC_EXTERNAL_RATE_EXCEED,
                    String.format("外部综合费率超限, channel=%s, rate=%s, limit=%s", channel, externalComprehensiveRate, rateLimit));
            Checker.throwSeverException(ChannelBusinessErrorEnum.EXTERNAL_COMPREHENSIVE_RATE_EXCEED);
        }
    }

}
