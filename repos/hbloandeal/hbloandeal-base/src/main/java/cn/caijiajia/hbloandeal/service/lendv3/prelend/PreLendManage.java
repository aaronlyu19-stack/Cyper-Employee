package cn.caijiajia.hbloandeal.service.lendv3.prelend;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.hbloandeal.bo.ConvenientLendV2Config;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.lend.v4.LendLimitCacheBo;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LandBankRepayTrialService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv4.DeadLineIntercept;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.*;
import static cn.caijiajia.hbloandeal.service.LendPrepositionRecordService.LEND_STEP_PRE_LEND;

/**
 * 借款提交处理
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/4 5:16 下午
 */

@Slf4j
@Service
public class PreLendManage {

    @Autowired
    private LandBankRepayTrialService landBankRepayTrialService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private UnionLoanService unionLoanService;

    @Resource
    private PreLendV3Service preLendV3Service;

    @Autowired
    private BusinessSupplementRecordService recordService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private LoanAmountService loanAmountService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private DeadLineIntercept deadLineIntercept;

    @Autowired
    private LightTrialSchemeService lightTrialSchemeService;

    /**
     * 借款提交
     *
     * @param preLendV2Req 借款提交请求参数
     * @return PreLendV2Resp 借款提交返回参数
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_PRELEND_CLICK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public PreLendV2Resp preLend(@FlowNodeBizData(type = ContextBizDataType.PROXY) PreLendV2Req preLendV2Req) {

        // 借款提交资方bank处理
        dealPreLendBankAndAssetId(preLendV2Req);

        // 借款2.0/3.0下线拦截
        ConfirmInfo confirmInfo = deadLineIntercept.deadLineIntercept(LEND_STEP_PRE_LEND, preLendV2Req.getLoanLifeToken(), null, preLendV2Req.getScene());
        if (null != confirmInfo) {
            return PreLendV2Resp.builder()
                    .confirmInfo(confirmInfo)
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .build();
        }
        // 重资产对客额度校验
        PreLendV2Resp heavyLimitCheck = flowTraceProxyUtil.getBean(this.getClass()).dealLendAmountCustomerCheck(preLendV2Req);
        if (null != heavyLimitCheck) {
            return heavyLimitCheck;
        }
        // 提交时校验时效性（极速借款需求）
        ConfirmInfo convenientConfirm = checkConvenientPrescription(preLendV2Req);
        if (null != convenientConfirm) {
            //记录前置表
            lendPrepositionRecordService.lendSubmitInitRecord(preLendV2Req, true, convenientConfirm.getMessage(), CONVENIENT_SUBMIT_ERROR_CODE);
            return PreLendV2Resp.builder()
                    .confirmInfo(convenientConfirm)
                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .reasonDesc(CONVENIENT_SUBMIT_ERROR_CODE)
                    .reasonDesc(convenientConfirm.getMessage())
                    .build();
        }
        // 借款全流程记录
        lendPrepositionRecordService.lendSubmitInitRecord(preLendV2Req, false, null, null);

        // 只使用储蓄卡，客户端只会传借款卡；
        if (StringUtils.isBlank(preLendV2Req.getRepayCardId())) {
            preLendV2Req.setRepayCardId(preLendV2Req.getLendCardId());
        }

        // 处理联合贷资金方产品替换
        handleUnionLoan(preLendV2Req);

        // 如果是大地保险，需要储存/更新当前时间
        landBankRepayTrialService.landBankForAgrSignTime(preLendV2Req.getLoanLifeToken());

        // 初始化业务补件流水表
        BusinessSupplementRecord record = recordService.initRecord(preLendV2Req);
        record.setProcesses("new");
        recordService.storageRecord(record);
        return preLendV3Service.preLend(preLendV2Req);
    }

    /**
     * 处理借款提交资方
     * 背景：轻资产借款提交时，缓存中存储的资方可能不对，故此需要从请求参数中获取
     * 原因：轻资产资方在路由时，如果露出了资方A,资方B 资方A试算成功了展示相关试算信息，用户切换资方B进行借款试算
     * 此时试算失败，缓存中存储的是资方B,此时页面表现上用户回到资方A的试算结果（不会重新调用试算），用户点击提交此
     * 时应该以资方A进行提交由于缓存中缓存的还是资方B,与实际提交资方不一致，导致提交借款异常
     *
     * @param req 借款提交请求参数
     */
    private void dealPreLendBankAndAssetId(PreLendV2Req req) {

        try {
            String accountType = lendV2CacheService.getAccountType(req.getLoanLifeToken());
            if (!AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType) || StringUtils.isBlank(req.getLightOfBankAndAssetId())) {
                return;
            }
            // 从参数获取借款提交的资方信息
            String assetBank = lightTrialSchemeService.getAssetBank(req.getLightOfBankAndAssetId());
            String assetId = lightTrialSchemeService.getAssetId(req.getLightOfBankAndAssetId());
            if (StringUtils.isBlank(assetBank) || StringUtils.isBlank(assetId)) {
                return;
            }

            // 更新缓存中借款资方信息
            lendV2CacheService.cacheAssetIdAndBank(req.getLoanLifeToken(), assetId, assetBank);
        } catch (Exception e) {
            log.error("dealPreLendBankAndAssetId error", e);
        }
    }


    /**
     * 处理联合贷资金方产品替换
     * 针对马上消费联合贷的逻辑处理
     */
    private void handleUnionLoan(PreLendV2Req preLendV2Req) {
        String assetBank = lendV2CacheService.getAssetBank(preLendV2Req.getLoanLifeToken());
        String assetProductId = lendV2CacheService.getAssetProductId(preLendV2Req.getLoanLifeToken());

        // 联合贷资金方产品替换
        UnionLoanReq unionLoanReq = UnionLoanReq.builder().uid(preLendV2Req.getUid()).loanLifeToken(preLendV2Req.getLoanLifeToken()).amount(preLendV2Req.getLendAmount()).bank(assetBank).stage(preLendV2Req.getStage()).build();
        if (configs.getUnionLendV2Switch() == 1 && unionLoanService.checkUnion(unionLoanReq)) {
            Map<String, UnionLoanBo> unionLoanMap = configs.getUnionLoanConfig();
            UnionLoanBo unionLoanBo = unionLoanMap.get(assetBank);
            if (unionLoanBo != null) {
                String assetId = BooleanUtils.isNotTrue(preLendV2Req.isQueueLoan()) ? unionLoanBo.getUnionLoanAssetId() : unionLoanBo.getDefaultAssetId();
                //优先使用新流程缓存
                if (1 == configs.getCacheAssetIdBankSwitch()) {
                    lendV2CacheService.cacheAssetIdAndBank(preLendV2Req.getLoanLifeToken(), assetId, assetBank);
                } else {
                    lendV2CacheService.cacheAssetProductId(preLendV2Req.getLoanLifeToken(), assetId);
                }
            }
        } else {
            List<String> unionLoanAssetConfig = configs.getUnionLoanAssetConfig();
            if (CollectionUtils.isNotEmpty(unionLoanAssetConfig) && unionLoanAssetConfig.contains(assetProductId)) {
                //优先使用新流程缓存
                if (1 == configs.getCacheAssetIdBankSwitch()) {
                    lendV2CacheService.cacheAssetIdAndBank(preLendV2Req.getLoanLifeToken(), unionLoanService.getAssetId(unionLoanReq), assetBank);
                } else {
                    lendV2CacheService.cacheAssetProductId(preLendV2Req.getLoanLifeToken(), unionLoanService.getAssetId(unionLoanReq));
                }
            }
        }
    }

    /**
     * 校验极速借款时效性
     *
     * @param preLendV2Req 请求入参
     */
    private ConfirmInfo checkConvenientPrescription(PreLendV2Req preLendV2Req) {
        if (null == preLendV2Req.getScene()) {
            return null;
        }
        if (!LendSchemeSceneEnum.isConvenientLend(preLendV2Req.getScene().name())) {
            return null;
        }
        // 极速三期 - 不校验订单失效
        if (LendSchemeSceneEnum.isConvenientLendV3(preLendV2Req.getScene())) {
            return null;
        }
        String completeTime = lendV2CacheService.queryCompletionLendOrderTime(preLendV2Req.getUid());
        if (StringUtil.isNullOrEmpty(completeTime)) {
            return null;
        }
        Date completeDate = DateUtil.String2Date(completeTime, DateUtil.ALL);
        if (null == completeDate) {
            return null;
        }
        //一期配置
        ConvenientLendConfig config = configs.getConvenientLendInfo();
        Integer orderTime;
        //获取极速借款版本
        String version = lendV2CacheService.queryConvenientLendV2Version(preLendV2Req.getLoanLifeToken());
        if (StringUtil.isNotEmpty(version)) {
            //二期配置
            ConvenientLendV2Config convenientLendV2Config = null;
            String convenientBizScene = lendV2CacheService.queryConvenientLendBizScene(preLendV2Req.getLoanLifeToken());
            if (StringUtil.isNullOrEmpty(convenientBizScene) || ConvenientBizSceneEnum.isPreciseRecovery(convenientBizScene)) {
                convenientLendV2Config = configs.getConvenientLendV2Config();
            } else if (ConvenientBizSceneEnum.isLendCapital(convenientBizScene)) {
                convenientLendV2Config = configs.getConvenientLendV2LendResultAdjustInfoConfig();
            }
            assert convenientLendV2Config != null;
            orderTime = convenientLendV2Config.getCompletionLendOrderTime();
        } else {
            orderTime = config.getCompletionLendOrderTime();
        }
        int diffDaysMinute = DateUtil.getDiffDaysMinute(completeDate, new Date());
        //需要弹框
        if (diffDaysMinute > orderTime) {
            return buildConvenientConfirm(config.getConvenientConfirmConfig());
        }
        return null;
    }

    public ConfirmInfo buildConvenientConfirm(ConvenientLendConfig.ConvenientConfirmConfig confirmConfig) {
        if (null == confirmConfig) {
            return null;
        }
        ConvenientLendConfig.ConvenientConfirmConfig.NegativeInfo negativeConfig = confirmConfig.getNegativeInfo();
        ConvenientLendConfig.ConvenientConfirmConfig.PositiveInfo positiveConfig = confirmConfig.getPositiveInfo();
        return ConfirmInfo.builder()
                .title(confirmConfig.getTitle())
                .message(confirmConfig.getMessage())
                .trackName(confirmConfig.getTrackName())
                .negativeInfo(ConfirmInfo.NegativeInfo.builder().url(negativeConfig.getUrl()).text(negativeConfig.getText()).build())
                .positiveInfo(ConfirmInfo.PositiveInfo.builder().url(positiveConfig.getUrl()).text(positiveConfig.getText()).build())
                .build();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_VALIDATE_ACCOUNT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public PreLendV2Resp dealLendAmountCustomerCheck(PreLendV2Req preLendV2Req) {
        try {
            String accountType = lendV2CacheService.getAccountType(preLendV2Req.getLoanLifeToken());
            if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                LendLimitCacheBo lendLimitCacheBo = lendV2CacheService.queryLendLimitCache(preLendV2Req.getLoanLifeToken());
                if (null != lendLimitCacheBo) {
                    Integer lendAmount = preLendV2Req.getLendAmount();
                    Integer availableLimit = lendLimitCacheBo.getAvailableLimit();
                    Integer customerAvailableLimit = lendLimitCacheBo.getCustomerAvailableLimit();
                    if (null != availableLimit && null != customerAvailableLimit && lendAmount > availableLimit && lendAmount <= customerAvailableLimit) {
                        hbloandealLoanMapService.validateAccountQuit();
                        Map<String, MatchErrorCodeMsgInfo> lendV3ErrorCodeMessage = configs.getLendV3ErrorCodeMessage();
                        Integer minLend = lendLimitCacheBo.getMinLend() == null ? 50000 : lendLimitCacheBo.getMinLend();
                        if (availableLimit >= minLend) {
                            MatchErrorCodeMsgInfo errorCodeMsgInfo = lendV3ErrorCodeMessage.get(LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V1_CODE);
                            if (null == errorCodeMsgInfo || null == errorCodeMsgInfo.getConfirmInfo()) {
                                return null;
                            }
                            String message = errorCodeMsgInfo.getConfirmInfo().getMessage();
                            //金额处理
                            String bizType = "";
                            try {
                                bizType = lendV2CacheService.getBizType(preLendV2Req.getLoanLifeToken());
                            } catch (Exception e) {
                                log.info("借款提交环节-重资产额度拦截获取业务类型异常");
                            }
                            //新借款单位
                            Integer minAmountUnit = loanAmountService.buildAmountUnit(preLendV2Req.getLoanLifeToken(), bizType);
                            Integer availableLimitAmount = (lendLimitCacheBo.getAvailableLimit() / minAmountUnit) * minAmountUnit;
                            String customerMessage = String.format(message, MoneyUtil.fenInteger2YuanBigDecimal(availableLimitAmount).stripTrailingZeros().toPlainString());
                            errorCodeMsgInfo.getConfirmInfo().setMessage(customerMessage);
                            //记录前置表
                            lendPrepositionRecordService.lendSubmitInitRecord(preLendV2Req, true, customerMessage, LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V1_CODE);
                            return PreLendV2Resp.builder().confirmInfo(errorCodeMsgInfo.getConfirmInfo())
                                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_RETRY_CONFIRM_TOOLTIP)
                                    .reasonCode(LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V1_CODE)
                                    .reasonDesc(customerMessage)
                                    .build();
                        } else {
                            MatchErrorCodeMsgInfo errorCodeMsgInfo = lendV3ErrorCodeMessage.get(LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V2_CODE);
                            //记录前置表
                            lendPrepositionRecordService.lendSubmitInitRecord(preLendV2Req, true, errorCodeMsgInfo.getAlertInfo().getMessage(), LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V2_CODE);
                            return PreLendV2Resp.builder().alertInfo(errorCodeMsgInfo.getAlertInfo())
                                    .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_ALERT_TOOLTIP)
                                    .reasonCode(LEND_AMOUNT_GREATER_THAN_USER_AVAILABLE_LESS_MIN_CUSTOMER_V2_CODE)
                                    .reasonDesc(errorCodeMsgInfo.getAlertInfo().getMessage())
                                    .build();
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 异常放行，后续借款提交LE有拦截
            log.error("借款提交对客额度拦截异常", e);
            return null;
        }
        return null;
    }
}
