package cn.caijiajia.lendengine.service.impl.lend;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.PollingHoldConfig;
import cn.caijiajia.lendengine.configuration.PushHoldDecisionConf;
import cn.caijiajia.lendengine.constant.LendHoldTypeEnum;
import cn.caijiajia.lendengine.constant.MagicClientFaceConstants;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.service.middleware.async.LeCommonThreadPoolExecutor;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionGeneralPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.constants.BizDecisionPushHoldElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.dto.BizDecisionPushHoldReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.pushhold.resolver.output.BizDecisionPushHoldOutputHoldEndResolver;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendHoldConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.resolver.AbstractCommonLendResolver;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lend.bo.LendHoldConfigExplicit;
import cn.caijiajia.lendengine.service.lend.bo.LendHoldDecisionResult;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.service.lendenginelog.ILendengineLogService;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.redis.client.RedisClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
class LendHoldServiceImpl implements ILendHoldService {

    private final String holdOrderKey = "le:holdOrder:%s";
    private final String autoReleaseHoldDesc = "hold账自动释放";
    private final String releaseHoldDesc = "推至资方前hold帐结束";
    @Autowired
    protected FacadeLendApplyRepository facadeLendApplyRepository;
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private ILendHoldConfigService lendHoldConfigService;
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private CacheService cacheService;
    @Autowired
    private ILendConfigCommonService iLendConfigCommonService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private LoanMapService loanMapService;
    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;
    @Autowired
    private ILendengineLogService iLendengineLogService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private BizDecisionGeneralPerformer bizDecisionGeneralPerformer;

    @Autowired
    private LeCommonThreadPoolExecutor executor;

    @Autowired
    private BizDecisionPushHoldOutputHoldEndResolver bizDecisionPushHoldOutputHoldEndResolver;

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;

    @Override
    public LendHoldResult pushHoldV2Process(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApply lendApply = lendApplyService.getByBizSerial(input.getBizSerial(), false);
        // 如果是自动释放，直接返回
        if (autoReleaseHoldDesc.equals(lendApply.getStatusDesc())) {
            return LendHoldResult.continueLend;
        }
        if (LendApplyStatus.pushHold == lendApply.getApplyStatus()) {
            // 继续放款/继续hold账/hold账置为失败
            return releaseHoldV2(input, lendApplyBo, lendApply, LendApplyStatus.audited);
        } else {
            return pushHoldV2Process(input, lendApplyBo, lendApply);
        }
    }

    /**
     * 实现与该方法一致
     * {@link AbstractCommonLendResolver#isPollingHold(PayBo)}
     */
    @Override
    @SuppressWarnings("JavadocReference")
    public LendHoldDecisionResult isLendHoldV2(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        //二次风控拒绝
        if (LeLoanAuditStatusEnum.REJECT == lendApplyBo.fetchLoanAudit().getAuditStatusAfterDockingFailed()) {
            return LendHoldDecisionResult.notHold();
        }
        //重资方订单重建出的轻资产订单不能再走重建
        if (BooleanUtils.isTrue(lendApplyBo.getHeavyToLightLight())) {
            return LendHoldDecisionResult.notHold();
        }
        String lendHoldAssetId = calLendHoldAssertId(lendApplyBo);

        LendHoldConfigBo lendHoldConfigBo = lendHoldConfigService.queryHoldConfigByAssetId(lendHoldAssetId, LendHoldTypeEnum.POLLING.name());
        LendHoldConfigExplicit lendHoldConfigExplicit = calcLendHoldConfigExplicit(lendHoldConfigBo);
        if (!lendHoldConfigExplicit.isLendHoldNeeded()) {
            return LendHoldDecisionResult.notHold();
        }
        LendApply lendApply = lendApplyService.getByBizSerial(input.getBizSerial(), false);
        PollingHoldConfig pollingHoldConfig = configFunctions.pollingHoldConfig();
        //最大hold 截止时间，当前配置为3天
        Date deadLine = DateUtils.addDays(lendApply.getApplyTime(), pollingHoldConfig.getMaxHoldDays());
        Date currentDate = new Date();
        Date releaseTime = functions.calcReleaseTime(currentDate);
        if (deadLine.after(currentDate) && deadLine.after(releaseTime)) {
            boolean isSend = lendApplyService.safeUpdateApplyStatus(input.getBizSerial(), LendApplyStatus.lendHold, lendApply.getApplyStatus(), "借款hold账", currentDate, lendApply.getLendApplyNo(), null);
            if (holdOrderRedis(lendApply.getOrderNo(), lendHoldAssetId) && isSend) {
                functions.sendDataToMagic(lendHoldAssetId, MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate,
                        (long) BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, lendApplyBo.fetchAccount().getAccountType());
            }
            loanMapService.needHold(input.getUid(), input.getBizSerial());
            return LendHoldDecisionResult.needHold();
        }
        return LendHoldDecisionResult.notHold();
    }

    // 状态是1 才会hold
    private LendHoldConfigExplicit calcLendHoldConfigExplicit(LendHoldConfigBo lendHoldConfigBo) {
        if (lendHoldConfigBo == null) {
            return LendHoldConfigExplicit.notHold();
        }
        if (!StringUtils.equals(lendHoldConfigBo.getHoldStatus(), LEConstants.LEND_HOLD_STATUS)) {
            return LendHoldConfigExplicit.notHold();
        }
        return LendHoldConfigExplicit.needHold();
    }

    /**
     * 轻资产hold资方为：assetIDPOLLING
     * {@link cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.TLendHoldConfigService#createHoldConfig(LendHoldConfigReq)}
     *
     * @param lendApplyBo   借款申请单
     * @return  hold key计算结果
     */
    private String calLendHoldAssertId(LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        if (UserAccTypeCode.isLightAsset(lendRecordDataBo.getUserAccType())) {
            return StringUtils.join(lendRecordDataBo.getAssetId(), LendHoldTypeEnum.POLLING.name());
        }
        return LendHoldTypeEnum.POLLING.name();
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_WAIT_LOAN_HOLD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public boolean releaseLendHoldV2(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendApply lendApply, LendApplyBo lendApplyBo) {
        Date currentDate = new Date();
        String lendHoldAssetId = calLendHoldAssertId(lendApplyBo);

        if (currentDate.after(functions.calcReleaseTime(lendApply.getHoldTime()))) {
            boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.lending, lendApply.getApplyStatus(), "等待重建订单", null, lendApply.getLendApplyNo(), null);
            lendApply.setApplyStatus(LendApplyStatus.lending);
            if (releaseOrderRedis(lendApply.getOrderNo(), lendHoldAssetId) && isSend) {
                functions.sendDataToMagic(lendHoldAssetId, MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, -lendApply.getLendAmount().longValue(), true, null, lendApply.getAccountType());
            }
            return isSend;
        }

        LendHoldConfigBo lendHoldConfigBo = lendHoldConfigService.queryHoldConfigByAssetId(lendHoldAssetId, LendHoldTypeEnum.POLLING.name());
        if (lendHoldConfigBo == null) {
            //打日志
            return false;
        }

        /**
         * 入口-单次小批量放款放款
         * {@link cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.TLendHoldConfigService#updateHoldConfig(LendHoldConfigReq)}
         */
        //判断是否有单批次放款
        if (lendHoldConfigBo.getReleaseLimitTotal() != null
                && lendHoldConfigBo.getReleaseLimitTotal() > 0) {
            String releaseLimitStr = cacheService.get(lendHoldConfigBo.getBatchNumber());
            if (StringUtils.isNotBlank(releaseLimitStr)
                    && Long.parseLong(releaseLimitStr) > 0) {
                if (cacheService.increment(lendHoldConfigBo.getBatchNumber(), -lendApply.getLendAmount().longValue()) >= 0) {
                    boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.lending, lendApply.getApplyStatus(), "等待重建订单", null, lendApply.getLendApplyNo(), null);
                    lendApply.setApplyStatus(LendApplyStatus.lending);
                    if (releaseOrderRedis(lendApply.getOrderNo(), lendHoldAssetId) && isSend) {
                        //推送总金额到魔方  如果重试也不能重复推
                        functions.sendDataToMagic(lendHoldAssetId, MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, -lendApply.getLendAmount().longValue(), isSend, null, lendApply.getAccountType());
                    }
                    return isSend;
                }
            }
        }
        // by 订单数据进行推单
        if (lendHoldConfigBo.getReleaseOrderTotal() != null && lendHoldConfigBo.getReleaseOrderTotal() > 0) {
            String key = lendHoldConfigBo.getBatchNumber() + "orders";
            String releaseOrderStr = cacheService.get(key);
            if (StringUtils.isNotBlank(releaseOrderStr) && Integer.parseInt(releaseOrderStr) > 0) {
                if (cacheService.increment(key, -1L) >= 0) {
                    boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.lending, lendApply.getApplyStatus(), "等待重建订单", null, lendApply.getLendApplyNo(), null);
                    lendApply.setApplyStatus(LendApplyStatus.lending);
                    if (releaseOrderRedis(lendApply.getOrderNo(), lendHoldAssetId) && isSend) {
                        //推送总金额到魔方  如果重试也不能重复推
                        functions.sendDataToMagic(lendHoldAssetId, MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, -lendApply.getLendAmount().longValue(), isSend, null, lendApply.getAccountType());
                    }
                    return isSend;
                }
            }
        }
        return false;
    }

    @Override
    public void releaseOrder(String orderNo, String bank, String assetId) {
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assetId);
        // （如果推单总开关是打开 或 当前资方是否在黑暗期）则不释放，继续hold，返回true
        if (lendHoldConfigService.isAllOrderHold() || lendHoldConfigService.isDarkPeriod(bank, assetId, lendConfig)) {
            return;
        }
        Date currentDate = new Date();
        LendHoldConfigBo lendHoldConfigBo = lendHoldConfigService.queryHoldConfigByAssetId(assetId, LendHoldTypeEnum.PUSH_ORDER.name());
        // 直接放款
        LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
        boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.audited, lendApply.getApplyStatus(), autoReleaseHoldDesc, null, lendApply.getLendApplyNo(), null);
        if (releaseOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
            //推送总金额到魔方  如果重试也不能重复推
            functions.sendDataToMagic(assetId, MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, -lendApply.getLendAmount().longValue(), true, null, lendApply.getAccountType());
        }
    }

    @Override
    public Set<String> getHoldOrders(String assetId) {
        String key = String.format(holdOrderKey, assetId);
        return redisClient.getRedisOps().opsForSet().members(key);
    }

    private boolean updateAndSendV2(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendApplyStatus applyStatus,
                                    LendApplyStatus targetStatus, Date currentDate, LendApply lendApply, String statusDesc) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        boolean isSend = lendApplyService.safeUpdateApplyStatus(input.getBizSerial(), targetStatus, applyStatus, "推至资方前hold帐结束", null, lendApply.getLendApplyNo(), lendRecordDataBo.getBizSerial());
        //推送总金额到魔方  如果重试也不能重复推
        if (releaseOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
            functions.sendDataToMagic(lendRecordDataBo.getAssetId(), MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, (long) -BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, account.getAccountType());
        }
        return !isSend;
    }

    /**
     * 释放hold
     *
     * @return false:可以推单  true:不释放
     */
    @Deprecated
    private LendHoldResult releaseHoldV2(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendApply lendApply, LendApplyStatus targetStatus) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(lendApply.getAssetBank(), lendApply.getAssetProductId());
        // （如果推单总开关是打开 或 当前资方是否在黑暗期）则不释放，继续hold，返回true
        if (lendHoldConfigService.isAllOrderHold() || lendHoldConfigService.isDarkPeriod(lendApply.getAssetBank(), lendApply.getAssetProductId(), lendConfig)) {
            return LendHoldResult.pushHold;
        }

        Date currentDate = new Date();

        // 是否还需要继续hold （hold帐配置状态是1 或者 还在预约期内）
        boolean assetBankHoldFlag = iLendConfigCommonService.isInHoldReservePeriod(lendRecordDataBo.getAssetId());

        //hold帐状态没打开直接放款
        if (!assetBankHoldFlag) {
            boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), targetStatus, lendApply.getApplyStatus(), "推至资方前hold帐结束", null, lendApply.getLendApplyNo(), lendRecordDataBo.getBizSerial());
            if (releaseOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
                //推送总金额到魔方  如果重试也不能重复推
                functions.sendDataToMagic(lendRecordDataBo.getAssetId(), MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, currentDate, (long) -BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, account.getAccountType());
            }
            return convertLendHoldResult(!isSend);
        }

        LendHoldConfigBo lendHoldConfigBo = lendHoldConfigService.queryHoldConfigByAssetId(lendRecordDataBo.getAssetId(), LendHoldTypeEnum.PUSH_ORDER.name());
        if (lendHoldConfigBo == null) {
            return LendHoldResult.continueLend;
        }

        // 需要hold帐状态
        if (lendHoldConfigBo.getReleaseLimitTotal() != null && lendHoldConfigBo.getReleaseLimitTotal() > 0) {
            String releaseLimitStr = cacheService.get(lendHoldConfigBo.getBatchNumber());
            if (StringUtils.isNotBlank(releaseLimitStr)
                    && Long.parseLong(releaseLimitStr) > 0) {
                if (cacheService.increment(lendHoldConfigBo.getBatchNumber(), -Long.valueOf(lendApply.getLendAmount())) >= 0L) {
                    return convertLendHoldResult(updateAndSendV2(input, lendApplyBo, lendApply.getApplyStatus(),
                            targetStatus, currentDate, lendApply, releaseHoldDesc));
                }
            }
        }
        // by 订单数据进行推单
        if (lendHoldConfigBo.getReleaseOrderTotal() != null && lendHoldConfigBo.getReleaseOrderTotal() > 0) {
            String key = lendHoldConfigBo.getBatchNumber() + "orders";
            String releaseOrderStr = cacheService.get(key);
            if (StringUtils.isNotBlank(releaseOrderStr) && Integer.parseInt(releaseOrderStr) > 0) {
                if (cacheService.increment(key, -1L) >= 0) {
                    return convertLendHoldResult(updateAndSendV2(input, lendApplyBo, lendApply.getApplyStatus(),
                            targetStatus, currentDate, lendApply, releaseHoldDesc));
                }
            }
        }
        // 小批量置为失败
        LendHoldResult failHoldResult = toFail(lendHoldConfigBo, input, lendApplyBo, currentDate, lendApply);
        if (Objects.nonNull(failHoldResult)) {
            return failHoldResult;
        }
        return LendHoldResult.pushHold;
    }

    /**
     * 释放hold：通过小批量放款、失败配置
     * @param lendApplyBo       借款上下文
     * @return  hold结果
     */
    @Override
    public LendHoldResult releaseOrderByReleaseConfig(LendApplyBo lendApplyBo) {
        LendApply lendApply = lendApplyService.getByOrderNo(lendApplyBo.getStageOrderNo(), false);
        // 自动释放
        if (autoReleaseHoldDesc.equals(lendApply.getStatusDesc())) {
            return LendHoldResult.continueLend;
        }
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(lendApply.getAssetBank(), lendApply.getAssetProductId());
        // （如果推单总开关是打开 或 当前资方是否在黑暗期）则不释放，继续hold，返回true
        if (lendHoldConfigService.isAllOrderHold() || lendHoldConfigService.isDarkPeriod(lendApply.getAssetBank(), lendApply.getAssetProductId(), lendConfig)) {
            return LendHoldResult.pushHold;
        }
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        // hold 配置缺失，继续hold单
        LendHoldConfigBo lendHoldConfigBo = lendHoldConfigService.queryHoldConfigByAssetId(lendRecordDataBo.getAssetId(), LendHoldTypeEnum.PUSH_ORDER.name());
        if (lendHoldConfigBo == null) {
            return LendHoldResult.pushHold;
        }
        // 需要hold帐状态
        if (lendHoldConfigBo.getReleaseLimitTotal() != null && lendHoldConfigBo.getReleaseLimitTotal() > 0) {
            String releaseLimitStr = cacheService.get(lendHoldConfigBo.getBatchNumber());
            if (StringUtils.isNotBlank(releaseLimitStr) && Long.parseLong(releaseLimitStr) > 0) {
                if (cacheService.increment(lendHoldConfigBo.getBatchNumber(),-Long.valueOf(lendApply.getLendAmount())) >= 0L) {
                    return LendHoldResult.continueLend;
                }
            }
        }
        // by 订单数据进行推单
        if (lendHoldConfigBo.getReleaseOrderTotal() != null && lendHoldConfigBo.getReleaseOrderTotal() > 0) {
            String key = lendHoldConfigBo.getBatchNumber() + "orders";
            String releaseOrderStr = cacheService.get(key);
            if (StringUtils.isNotBlank(releaseOrderStr) && Integer.parseInt(releaseOrderStr) > 0) {
                if (cacheService.increment(key, -1L) >= 0) {
                    return LendHoldResult.continueLend;
                }
            }
        }
        // 小批量置为失败
        // 检查失败订单总数是否已设置且大于0，否则直接返回null
        if (Objects.isNull(lendHoldConfigBo.getFailOrderTotal()) || lendHoldConfigBo.getFailOrderTotal() <= 0) {
            return LendHoldResult.pushHold;
        }
        // 构建失败订单计数的缓存键名，并获取当前剩余失败订单数
        String key = lendHoldConfigBo.getBatchNumber() + "failOrders";
        String failOrdersStr = cacheService.get(key);

        // 如果失败订单字符串为空或剩余失败订单数<=0，直接返回null
        if (StringUtils.isBlank(failOrdersStr) || Integer.parseInt(failOrdersStr) <= 0) {
            return LendHoldResult.pushHold;
        }
        // 如果失败订单计数减1后仍>=0，则尝试更新借贷申请状态并发送消息
        if (cacheService.increment(key, -1L) >= 0) {
            return LendHoldResult.pushFail;
        }
        return LendHoldResult.pushHold;
    }


    /**
     * 处理置失败的订单逻辑
     *
     * @param lendHoldConfigBo 配置信息，用于判断和处理失败的订单
     * @param input            借贷申请提交的输入参数
     * @param lendApplyBo      当前借贷申请的业务对象
     * @param currentDate      当前日期，用于借贷申请状态更新
     * @param lendApply        借贷申请对象，包含申请相关信息
     * @return 返回 {@link LendHoldResult} 指示持有结果，可能为成功推送持有、失败或null
     */
    private LendHoldResult toFail(LendHoldConfigBo lendHoldConfigBo, LendApplyCommitInput input, LendApplyBo lendApplyBo,
                                  Date currentDate, LendApply lendApply) {
        // 检查失败订单总数是否已设置且大于0，否则直接返回null
        if (Objects.isNull(lendHoldConfigBo.getFailOrderTotal()) || lendHoldConfigBo.getFailOrderTotal() <= 0) {
            return null;
        }

        // 构建失败订单计数的缓存键名，并获取当前剩余失败订单数
        String key = lendHoldConfigBo.getBatchNumber() + "failOrders";
        String failOrdersStr = cacheService.get(key);

        // 如果失败订单字符串为空或剩余失败订单数<=0，直接返回null
        if (StringUtils.isBlank(failOrdersStr) || Integer.parseInt(failOrdersStr) <= 0) {
            return null;
        }

        // 如果失败订单计数减1后仍>=0，则尝试更新借贷申请状态并发送消息
        if (cacheService.increment(key, -1L) >= 0) {
            // 更新借贷申请状态和发送消息成功，则返回持有结果成功，否则返回失败
            if (updateAndSendV2(input, lendApplyBo, lendApply.getApplyStatus(), LendApplyStatus.lending,
                    currentDate, lendApply, LEConstants.releaseHoldToFailDesc)) {
                return LendHoldResult.pushHold;
            } else {
                return LendHoldResult.pushFail;
            }
        }

        // 如果失败订单计数操作失败，则返回null
        return null;
    }

    /**
     * 放款前推送Hold
     *
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    public Pair<LendHoldResult, String> pushHoldV2(LendApplyBo lendApplyBo) {
        return pushHoldV2(null, lendApplyBo);
    }

    /**
     * 放款前推送Hold（带白名单校验）
     *
     * @param input 借款申请输入参数，可为null
     * @param lendApplyBo   借款申请上下文信息
     * @return  <hold结果, hold原因>
     */
    public Pair<LendHoldResult, String> pushHoldV2(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        boolean allOrderHold = lendHoldConfigService.isAllOrderHold();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
        boolean isDarkPeriod = lendHoldConfigService.isDarkPeriod(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId(), lendConfig);
        boolean assetBankHoldFlag = iLendConfigCommonService.isInHoldReservePeriod(lendRecordDataBo.getAssetId());
        // 判断推单总开关是否打开 或当前资方是否在黑暗期 或者 （不在hold帐）
        if (!allOrderHold && !isDarkPeriod && !assetBankHoldFlag) {
            return Pair.of(LendHoldResult.continueLend, null);
        }
        // 白名单用户不HOLD单
        if (input != null && isWhiteListUser(input.getUid())) {
            LELog.info(log, () -> LogPayLoad.of("白名单用户不HOLD单", lendRecordDataBo.getAssetId(), "uid:" + input.getUid()));
            return Pair.of(LendHoldResult.continueLend, null);
        }
        LELog.info(log, () -> LogPayLoad.of("订单pushHold处理中", lendRecordDataBo.getAssetId(), "isDarkPeriod:" + isDarkPeriod, "holdConfig:" + assetBankHoldFlag));
        return Pair.of(LendHoldResult.pushHold, calPushHoldDesc(allOrderHold, isDarkPeriod, assetBankHoldFlag));
    }

    /**
     * 判断用户是否在白名单中
     *
     * @param uid 用户ID
     * @return true-在白名单中，false-不在白名单中
     */
    private boolean isWhiteListUser(String uid) {
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        try {
            return magicQueryFunctionService.whiteListCheck(uid);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("白名单查询异常", uid));
            return false;
        }
    }

    /**
     * 推单hold处理，如果hold了，修改订单状态及描述
     *
     * @param input 借款申请输入参数
     * @param lendApplyBo   借款申请单上下文信息
     * @param lendApply 借款申请单
     * @return boolean true:不推单 false:正常推单
     */
    @Deprecated
    private LendHoldResult pushHoldV2Process(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendApply lendApply) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        Pair<LendHoldResult, String> lendHoldResultStringPair = pushHoldV2(input, lendApplyBo);
        if (lendHoldResultStringPair.getLeft() == LendHoldResult.continueLend) {
            return lendHoldResultStringPair.getLeft();
        }
        //hold住 更新apply表，retry，
        boolean isSend = lendApplyService.safeUpdateApplyStatus(lendApply.getBizSerial(), LendApplyStatus.pushHold, lendApply.getApplyStatus(), lendHoldResultStringPair.getRight(), null, lendApply.getLendApplyNo(), lendRecordDataBo.getBizSerial());
        if (holdOrderRedis(lendApply.getOrderNo(), lendApply.getAssetProductId()) && isSend) {
            //统计已hold帐金额
            functions.sendDataToMagic(lendRecordDataBo.getAssetId(), MagicClientFaceConstants.SEND_LEND_HOLD_AMOUNT, new Date(), (long) BizFlowFieldGetter.lendAmount(input, lendApplyBo), true, null, account.getAccountType());
        }
        return convertLendHoldResult(isSend);
    }

    /**
     * 计算推单hold描述
     *
     * @param allOrderHold       是否所有订单hold
     * @param isDarkPeriod       是否黑暗期
     * @param assetBankHoldFlag  资方是否在hold帐
     * @return 推单hold描述
     */
    private String calPushHoldDesc(boolean allOrderHold, boolean isDarkPeriod, boolean assetBankHoldFlag) {
        String suffix = StringUtils.EMPTY;
        if (allOrderHold) {
            suffix = "推单总开关配置打开";
        } else if (isDarkPeriod) {
            suffix = "当前资方在黑暗期中";
        } else if (assetBankHoldFlag) {
            suffix = "当前资方推单开关配置打开或在预约期内";
        }
        return StringUtils.join("推至资方前hold帐:", suffix);
    }

    @Override
    public Pair<LendHoldResult, String> pushHoldByDecision(ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyCommitContext context = processContext.getRequestParam();
        GeneralStrategyReq<BizDecisionPushHoldReq> generalStrategyReq = buildPushHoldStrategyReq(context);
        CompletableFuture<GeneralStrategyResp> future = CompletableFuture.supplyAsync(() ->
                bizDecisionGeneralPerformer.launch(generalStrategyReq, processContext.getFacts()), executor.executorImmediate());
        PushHoldDecisionConf pushHoldDecisionConf = configs.getPushHoldDecisionConf();
        GeneralStrategyResp generalStrategyResp;
        try {
            generalStrategyResp = future.get(pushHoldDecisionConf.getTimeoutMilliseconds(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("pushHold决策执行超时: " + pushHoldDecisionConf.getTimeoutMilliseconds(), generalStrategyReq));
            return null;
        } catch (InterruptedException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("pushHold决策执行时被中断", generalStrategyReq));
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("pushHold决策执行时异常", generalStrategyReq));
            return null;
        }
        Boolean hold = bizDecisionPushHoldOutputHoldEndResolver.resolve(generalStrategyResp.getParamRespMap());
        return Pair.of(BooleanUtils.isTrue(hold) ? LendHoldResult.pushHold : LendHoldResult.continueLend, "客群hold策略输出hold单");
    }

    /**
     * 构建pushHold决策请求
     * @param context   上下文
     * @return  决策请求
     */
    private GeneralStrategyReq<BizDecisionPushHoldReq> buildPushHoldStrategyReq(LendApplyCommitContext context) {
        GeneralStrategyReq<BizDecisionPushHoldReq> generalStrategyReq = new GeneralStrategyReq<>();
        generalStrategyReq.setBizSerial(context.getInput().getBizSerial());
        generalStrategyReq.setBizFlowBizSerial(IDUtils.genId());
        generalStrategyReq.setBizDecisionGeneralEnum(BizDecisionGeneralEnum.PUSH_HOLD);
        generalStrategyReq.setBizContext(BizDecisionPushHoldReq.of(context));
        generalStrategyReq.setElementReqList(Lists.newArrayList(
                BizDecisionPushHoldElementEnum.ASSET_ID,
                BizDecisionPushHoldElementEnum.BANK,
                BizDecisionPushHoldElementEnum.TC_ZYB_BOTTOM,
                BizDecisionPushHoldElementEnum.LEND_ROUTE_WAY

        ));
        generalStrategyReq.setElementRespList(Lists.newArrayList(
                BizDecisionPushHoldElementEnum.PUSH_HOLD,
                BizDecisionPushHoldElementEnum.HOLD_END_TIME
        ));
        return generalStrategyReq;
    }

    /**
     * hold订单
     *
     * @param orderNo 订单编号
     * @param assetId 资产编号
     * @return boolean true:成功 false:失败
     */
    @Override
    public boolean holdOrderRedis(String orderNo, String assetId) {
        String key = String.format(holdOrderKey, assetId);
        final Long add = redisClient.getRedisOps().opsForSet().add(key, orderNo);
        return add != null && add > 0L;
    }

    /**
     * 释放hold订单
     *
     * @param orderNo 订单编号
     * @param assetId 资产编号
     * @return boolean true:成功 false:失败
     */
    @Override
    public boolean releaseOrderRedis(String orderNo, String assetId) {
        String key = String.format(holdOrderKey, assetId);
        final Long remove = redisClient.getRedisOps().opsForSet().remove(key, orderNo);
        return remove != null && remove > 0L;
    }

    /**
     * 转换为hold枚举
     *
     * @param result 操作结果，true表示继续hold，false表示继续借款
     * @return 返回LendHoldResult类型的枚举值，用于指示具体操作结果
     */
    private LendHoldResult convertLendHoldResult(boolean result) {
        // 当操作成功时，返回持有操作结果
        if (result) {
            return LendHoldResult.pushHold;
        } else {
            // 当操作未成功时，返回继续借阅的结果
            return LendHoldResult.continueLend;
        }
    }

}

