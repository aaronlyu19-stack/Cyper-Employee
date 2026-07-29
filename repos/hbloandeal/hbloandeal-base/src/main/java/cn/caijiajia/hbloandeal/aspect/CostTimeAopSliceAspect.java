package cn.caijiajia.hbloandeal.aspect;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.common.bo.LendCostTimingRecord;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.constants.LendMethodName;
import cn.caijiajia.hbloandeal.constants.LendNodeName;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.producer.HbLoanDealTrackingProducer;
import cn.caijiajia.hbloandeal.producer.KafkaLendCostProducer;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 借款5.0耗时切面逻辑
 *
 * @author gyk
 * @date 2024/08/05 05:39 PM
 */
@Slf4j
@Aspect
@Component
public class CostTimeAopSliceAspect {

    @Autowired
    private KafkaLendCostProducer producer;

    @Autowired
    private HbLoanDealTrackingProducer trackingProducer;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendUpgradeConfigs configs;

    private static final String LEVEL_ONE = "1";

    private static final String LEVEL_TWO = "2";


    /**
     * 切点
     * 标注 @CostTime 将被截获
     */
    @Pointcut("@annotation(costTimeAopSlice)")
    public void annotationAspect(CostTimeAopSlice costTimeAopSlice) {
    }


    @Around("annotationAspect(costTimeAopSlice)")
    public Object doAround(ProceedingJoinPoint joinPoint, CostTimeAopSlice costTimeAopSlice) throws Throwable {
        if (costTimeAopSlice == null || 0 == configs.getLendCostKafkaGrayConfig()) {
            return joinPoint.proceed();
        }

        // 记录起始时间
        long start = System.currentTimeMillis();

        // 原流程
        Object resp = joinPoint.proceed();

        // 耗时监控处理
        try {
            doTimingProcess(joinPoint.getArgs(), joinPoint.getSignature().getName(), start);
        } catch (Exception e) {
            log.info("发送5.0耗时监控失败:", e);
        }
        return resp;
    }

    /**
     * 根据不同的方法名执行相应的耗时处理
     *
     * @param args       方法参数数组，用于传递给耗时处理方法
     * @param methodName 要处理的方法名，用于决定执行哪种耗时处理
     * @param start      方法开始执行的时间戳，用于计算耗时
     */
    public void doTimingProcess(Object[] args, String methodName, long start) {
        switch (methodName) {
            case LendMethodName.TRY_LEND:
                sendTryLendCostTime(args, start);
                break;
            case LendMethodName.QUERY_ACCOUNT_TYPE:
                sendAccountTypeCostTime(args, start);
                break;
            case LendMethodName.LEND_MATCH:
                sendLendMatchCostTime(args, start);
                break;
            case LendMethodName.TRIAL_SCHEME:
                sendTrialSchemeCostTime(args, start);
                break;
            case LendMethodName.QUERY_COUPON_NO_BANK:
                sendCouponCostTimeNoBank(args, start);
                break;
            case LendMethodName.LEND_ROUTE:
                sendLendRouteCostTime(args, start);
                break;
            case LendMethodName.QUERY_COUPON_HAVE_BANK:
                sendCouponCostTimeHaveBank(args, start);
                break;
            case LendMethodName.DEAL_LEND_SCHEME:
                sendLendSchemeCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_CARD:
                sendLendCardCostTime(args, start);
                costLogMonitor(args, start, LendMethodName.QUERY_LEND_CARD);
                break;
            case LendMethodName.QUERY_LEND_DISCOUNT:
                sendLendDiscountCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_PURPOSE:
                sendLendPurposeCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_LOCATION:
                sendLendLocationCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_OCCUPATION:
                sendLendOccupationCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_PERSONAL_SUPPLEMENT:
                sendLendPersonalSupplementCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_COUPON_MARKET:
                sendLendCouponMarketCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_AGREEMENT:
                sendLendAgreementCostTime(args, start);
                break;
            case LendMethodName.QUERY_LEND_RATE:
                sendLenRateCostTime(args, start);
                break;
            default:
                break;
        }
    }

    /**
     * 初始化耗时记录对象
     *
     * @param loanLifeToken 借款生命周期，用于标识特定的贷款生命周期
     * @return 返回初始化的记录耗时对象
     */
    private LendCostTimingRecord initRecord(String loanLifeToken) {
        LendCostTimingRecord record = new LendCostTimingRecord();
        record.setUid(ParameterThreadLocal.getUid());
        record.setCjjId(ParameterThreadLocal.getCjjId());
        record.setOsType(ParameterThreadLocal.getOs());
        record.setChannel(ParameterThreadLocal.getRequestChannel());
        record.setLoanLifeToken(loanLifeToken);
        record.setBorrowVersion(String.valueOf(ParameterThreadLocal.getBorrowVersion()));
        record.setInnerVersion(String.valueOf(ParameterThreadLocal.getIv()));
        return record;
    }

    /**
     * 借款第一步耗时埋点
     *
     * @param args     方法参数数组，预计包含尝试出借请求对象
     * @param costTime 操作耗时，单位为毫秒
     *                 <p>
     *                 本函数的目的是为了记录和发送尝试出借操作的相关信息，包括业务ID、账户类型、业务类型、出借类型、出借场景等，
     *                 以及该操作的耗时情况。通过初始化并填充一个LendCostTimingRecord对象，最终将其转换为JSON格式字符串发送到Kafka。
     */
    private void sendTryLendCostTime(Object[] args, long costTime) {
        TryLendV2Req req = JSON.parseObject(JSON.toJSONString(args[0]), TryLendV2Req.class);
        // 初始化公参
        LendCostTimingRecord record = initRecord(req.getLoanLifeToken());
        // 设置当前节点编号
        record.setBizId(req.getCostTrackBizId());
        String lendScene = Objects.isNull(req.getScene()) ? null : req.getScene().name();
        String lendType = null == req.getLendType() ? LendTypeEnum.LOAN.name() : req.getLendType().name();
        String accountType = req.getAccountType();
        // 处理loanDeal执行前置补件耗时
        sendTryLendLoanDeal(req.getCostTrackBizId(), req.getLoanLifeToken(), accountType, req.getBizType(), lendType,
                LendPrepositionRecordService.LEND_STEP_TRY_LEND, lendScene);
        // 处理其他信息并发送kafka
        sendKafka(record, accountType, req.getBizType(), lendType,
                LendPrepositionRecordService.LEND_STEP_TRY_LEND, lendScene,
                LEVEL_ONE, costTime, LendNodeName.TRY_LEND_NODE, TrackingEventCode.TRADE_SERVER_FIRSTTOTAL);
    }

    /**
     * 发送执行前置补件耗时
     *
     * @param parentBizId   父流水
     * @param loanLifeToken 贷款生命周期令牌，用于标识一笔贷款的整个生命周期
     * @param accountType   账户类型，标识用户账户的类别
     * @param bizType       业务类型，标识出借业务的类型
     * @param lendType      出借类型，标识出借的具体类型
     * @param lendStep      出借步骤，标识出借流程中的具体步骤
     * @param lendScene     出借场景，标识出借发生的场景
     */
    private void sendTryLendLoanDeal(String parentBizId, String loanLifeToken, String accountType, String bizType, String lendType,
                                     String lendStep, String lendScene) {
        // 查询贷款匹配完成时间，如果未找到则不进行后续操作
        Long lendMatchFinishTime = cacheService.queryLendMatchFinishTime(loanLifeToken);
        if (null == lendMatchFinishTime) {
            return;
        }
        // 初始化公参
        LendCostTimingRecord record = initRecord(loanLifeToken);
        record.setBizId(UUID.randomUUID().toString());
        record.setParentBizId(parentBizId);
        // 发送Kafka消息，包含出借记录、各类标识和出借匹配完成时间
        sendKafka(record, accountType, bizType, lendType, lendStep, lendScene, LEVEL_TWO,
                lendMatchFinishTime, LendNodeName.DO_SUPPLEMENT_NODE, TrackingEventCode.TRADE_SERVER_FIRSTSUPPLEMENT);
    }


    /**
     * 借款第一步轻重类型兜底获取埋点
     * 仅当参数数组中的元素是LendMatchV2Req类型时，才会处理该元素
     *
     * @param args     对象数组，可能包含多个请求对象
     * @param costTime 匹配过程的耗时（毫秒）
     */
    private void sendAccountTypeCostTime(Object[] args, long costTime) {
        for (Object arg : args) {
            if (arg instanceof TryLendV2Req) {
                TryLendV2Req req = (TryLendV2Req) arg;
                // 初始化公参
                LendCostTimingRecord record = initRecord(null);
                // 设置当前节点编号
                record.setBizId(UUID.randomUUID().toString());
                // 获取父节点信息并设置
                record.setParentBizId(req.getCostTrackBizId());
                // 处理其他信息并发送kafka
                sendKafka(record, req.getAccountType(), req.getBizType(),
                        null == req.getLendType() ? LendTypeEnum.LOAN.name() : req.getLendType().name(),
                        LendPrepositionRecordService.LEND_STEP_TRY_LEND,
                        null == req.getScene() ? null : req.getScene().name(),
                        LEVEL_TWO, costTime, LendNodeName.QUERY_LIGHT_OR_HEAVY_NODE,
                        TrackingEventCode.TRADE_SERVER_FIRSTSIGN);

            }
        }
    }

    /**
     * 借款第一步撮合耗时埋点
     * 仅当参数数组中的元素是LendMatchV2Req类型时，才会处理该元素
     *
     * @param args     对象数组，可能包含多个请求对象
     * @param costTime 匹配过程的耗时（毫秒）
     */
    private void sendLendMatchCostTime(Object[] args, long costTime) {
        for (Object arg : args) {
            if (arg instanceof LendMatchV2Req) {
                LendMatchV2Req req = (LendMatchV2Req) arg;
                // 初始化公参
                LendCostTimingRecord record = initRecord(req.getBizSerial());
                // 设置当前节点编号
                record.setBizId(String.valueOf(req.getExtendInfo().get("costTimeBizId")));
                // 获取父节点信息并设置
                record.setParentBizId(String.valueOf(req.getExtendInfo().get("tryLendCostTimeBizId")));
                // 缓存借款撮合完成时间
                cacheService.cacheLendMatchFinishTime(req.getBizSerial(), System.currentTimeMillis());
                // 处理其他信息并发送kafka
                sendKafka(record, convertAccountType(req.getAssetType()), req.getBizType(), req.getLendType(),
                        LendPrepositionRecordService.LEND_STEP_TRY_LEND, null,
                        LEVEL_TWO, costTime, LendNodeName.LEND_MATCH, TrackingEventCode.TRADE_SERVER_FIRSTMATCH);

            }
        }
    }

    /**
     * 借款第二步试算耗时埋点
     *
     * @param args     方法参数数组，预计包含尝试出借请求对象
     * @param costTime 操作耗时，单位为毫秒
     *                 <p>
     *                 本函数的目的是为了记录和发送尝试出借操作的相关信息，包括业务ID、账户类型、业务类型、出借类型、出借场景等，
     *                 以及该操作的耗时情况。通过初始化并填充一个LendCostTimingRecord对象，最终将其转换为JSON格式字符串发送到Kafka。
     */
    private void sendTrialSchemeCostTime(Object[] args, long costTime) {
        TrialSchemeV2Req req = JSON.parseObject(JSON.toJSONString(args[0]), TrialSchemeV2Req.class);
        // 初始化公参
        LendCostTimingRecord record = initRecord(req.getLoanLifeToken());
        // 设置当前节点编号
        record.setBizId(req.getCostTrackBizId());
        String lendScene = Objects.isNull(req.getScene()) ? null : req.getScene().name();
        String lendType = null == req.getLendType() ? LendTypeEnum.LOAN.name() : req.getLendType();
        String accountType = cacheService.getAccountType(req.getLoanLifeToken());
        String bizType = cacheService.getBizType(req.getLoanLifeToken());
        // 处理其他信息并发送kafka
        sendKafka(record, accountType, bizType, lendType,
                LendPrepositionRecordService.LEND_STEP_TRIAL_SCHEME, lendScene,
                LEVEL_ONE, costTime, LendNodeName.LEND_SCHEME_NODE, TrackingEventCode.TRADE_SERVER_TRIALTOTAL);
    }

    /**
     * 无资方 - 获取优惠券列表耗时埋点
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendCouponCostTimeNoBank(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_COUPON_NO_BANK_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALCOUPONNOBANK);
    }

    /**
     * 有资方 - 获取优惠券列表耗时埋点
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendCouponCostTimeHaveBank(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_COUPON_HAVE_BANK_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALCOUPONBYBANK);
    }

    /**
     * 处理并记录其他类型的数据
     * 本方法主要负责将传入的各类数据设置到记录对象中，并记录该记录的创建和更新时间，最后将记录异步发送
     *
     * @param record        借贷成本计费记录对象，用于记录借贷操作的相关信息
     * @param accountType   账户类型，标识资金来源的类型
     * @param bizType       业务类型，标识具体业务场景
     * @param lendType      借贷类型，标识借贷的方式或类别
     * @param lendStep      借贷步骤，标识借贷流程中的具体步骤
     * @param lendScene     借贷场景，标识具体的借贷使用场景
     * @param level         级别，可能指风险级别或业务级别
     * @param interval      间隔，可能指借贷操作的时间间隔
     * @param bizActionCode 节点名称，可能指借贷流程中的某个节点或操作环节
     */
    public void sendKafka(LendCostTimingRecord record, String accountType, String bizType, String lendType,
                          String lendStep, String lendScene, String level, long interval, String bizActionCode, TrackingEventCode eventCode) {
        TrackingMessage param = trackingProducer.buildTracking(interval, accountType, bizType, lendType, lendStep, lendScene, level,
                record.getUid(), record.getLoanLifeToken(), eventCode, bizActionCode, record.getParentBizId());
        trackingProducer.calc(param);
        // producer.sendAsync(JSON.toJSONString(record));
    }

    /**
     * 借款路由耗时埋点
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendRouteCostTime(Object[] args, long costTime) {
        for (Object arg : args) {
            if (arg instanceof Map) {
                Map<String, String> req = (Map) arg;
                // 初始化公参
                LendCostTimingRecord record = initRecord(req.get("bizSerial"));
                // 设置当前节点编号
                record.setBizId(req.get("costTrackBizId"));
                // 获取父节点信息并设置
                record.setParentBizId(cacheService.queryLendCostParentBizId(req.get("bizSerial"),
                        LendNodeName.LEND_SCHEME_CACHE_KEY));
                // 缓存路由完成时间
                cacheService.cacheLendRouteFinishTime(req.get("bizSerial"), System.currentTimeMillis());
                // 处理其他信息并发送kafka
                sendKafka(record, convertAccountType(req.get("AssetType")), req.get("bizType"), req.get("lendType"),
                        LendPrepositionRecordService.LEND_STEP_TRIAL_SCHEME, null,
                        LEVEL_TWO, costTime, LendNodeName.DO_BANK_ROUTE_NODE,
                        TrackingEventCode.TRADE_SERVER_TRIALFUNDROUTE);
            }
        }
    }

    /**
     * 执行路由后的撮合发送
     * 该方法负责初始化记录、查询相关业务信息，并根据这些信息发送Kafka消息，以执行贷款撮合流程
     * 主要处理路由完成后的贷款撮合逻辑
     *
     * @param req 请求对象
     */
    public void sendLendRouteLoanDeal(TrialSchemeV2Req req) {
        try {
            // 初始化公参
            String loanLifeToken = req.getLoanLifeToken();
            LendCostTimingRecord record = initRecord(loanLifeToken);
            // 设置当前节点编号
            record.setBizId(UUID.randomUUID().toString());
            // 获取父节点信息并设置
            record.setParentBizId(req.getCostTrackBizId());
            // 查询路由完成时间，若无则返回
            Long lendRouteFinishTime = cacheService.queryLendRouteFinishTime(loanLifeToken);
            if (null == lendRouteFinishTime) {
                return;
            }
            // 处理空值和获取枚举名称
            String lendScene = Objects.isNull(req.getScene()) ? null : req.getScene().name();
            String lendType = null == req.getLendType() ? LendTypeEnum.LOAN.name() : req.getLendType();
            // 从缓存中获取账户类型和业务类型
            String accountType = cacheService.getAccountType(req.getLoanLifeToken());
            String bizType = cacheService.getBizType(req.getLoanLifeToken());
            // 处理其他信息并发送kafka
            sendKafka(record, accountType, bizType, lendType,
                    LendPrepositionRecordService.LEND_STEP_TRIAL_SCHEME, lendScene,
                    LEVEL_TWO, lendRouteFinishTime, LendNodeName.DO_BANK_ROUTE_LOAN_DEAL_NODE,
                    TrackingEventCode.TRADE_SERVER_TRIALMATCH);
        } catch (Exception e) {
            log.warn("sendLendRouteLoanDeal warn:{}", e.getMessage());
        }
    }


    /**
     * 执行资方还款计划
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendSchemeCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.DO_REPAY_PLAN_SCHEME_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALREPAYPLAN);
    }

    // 下面开始是组件循环构建，每个组件的level暂定3, 父节点都需要重新获取

    /**
     * 获取银行卡信息
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendCardCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_CARD_INFO_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALCARD);
    }

    /**
     * 获取提额降息（优惠总计）
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendDiscountCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_DISCOUNT_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALDISCOUNT);
    }


    /**
     * 获取借款用途
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendPurposeCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_PURPOSE_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALPURPOSE);
    }

    /**
     * 获取借款居住地
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendLocationCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_ADDRESS_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALRESIDENCE);
    }

    /**
     * 获取职业信息
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendOccupationCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_OCCUPATION_NODE, LEVEL_TWO, args, costTime,
                TrackingEventCode.TRADE_SERVER_TRIALOCCUPATION);
    }

    /**
     * 获取个人信息
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendPersonalSupplementCostTime(Object[] args, long costTime) {
        // 目前婚姻，收入，公司，统一逻辑处理，耗时暂不区分开
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_PERSONAL_SUPPLEMENT_NODE, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALMARRIAGE);
    }

    /**
     * 获取借款营销优惠券
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendCouponMarketCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_COUPON_MARKET, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALCOUPONMARKET);
    }

    /**
     * 获取借款静态协议
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLendAgreementCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_LEND_AGREEMENT, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALAGREEMENT);
    }

    /**
     * 获取借款利率
     * 它通过Kafka将耗时数据发送出去，以便进行进一步的监控和分析
     *
     * @param args     一个包含多个请求对象的数组，这些请求对象用于提取耗时信息
     * @param costTime 本次操作的耗时，单位为毫秒
     */
    private void sendLenRateCostTime(Object[] args, long costTime) {
        dealSchemeCommonNode(LendNodeName.QUERY_FUND, LEVEL_TWO, args,
                costTime, TrackingEventCode.TRADE_SERVER_TRIALBANKRATE);
    }

    /**
     * 处理试算环节公共组件逻辑
     * 该方法主要用于处理方案评估过程中各节点的通用逻辑，如初始化记录对象、设置业务ID、父节点ID等，并将处理后的数据发送到Kafka
     *
     * @param nodeName 当前节点名称，标识当前处理的节点
     * @param level    节点层级，用于区分节点的层次结构
     * @param args     传入的参数数组，可能包含多个参数，但仅关注TrialSchemeV2Req类型的参数
     * @param costTime 处理当前节点耗费的时间，单位为毫秒
     */
    private void dealSchemeCommonNode(String nodeName, String level, Object[] args,
                                      long costTime, TrackingEventCode eventCode) {
        for (Object arg : args) {
            if (arg instanceof TrialSchemeV2Req) {
                TrialSchemeV2Req req = (TrialSchemeV2Req) arg;
                // 初始化公参
                LendCostTimingRecord record = initRecord(req.getLoanLifeToken());
                // 设置当前节点编号
                record.setBizId(UUID.randomUUID().toString());
                // 获取父节点信息并设置
                record.setParentBizId(req.getCostTrackBizId());
                String lendScene = Objects.isNull(req.getScene()) ? null : req.getScene().name();
                String lendType = null == req.getLendType() ? LendTypeEnum.LOAN.name() : req.getLendType();
                String accountType = cacheService.getAccountType(req.getLoanLifeToken());
                String bizType = cacheService.getBizType(req.getLoanLifeToken());
                // 处理其他信息并发送kafka
                sendKafka(record, accountType, bizType, lendType,
                        LendPrepositionRecordService.LEND_STEP_TRIAL_SCHEME, lendScene,
                        level, costTime, nodeName, eventCode);
            }
        }
    }

    /**
     * 将资产类型转换为账户类型
     *
     * @param assetType 资产类型，对应于AssetTypeEnum中的name属性
     * @return 转换后的账户类型，对应于AccountType中的ACCOUNT_TYPE_*属性，如果无法转换则返回null
     */
    private static String convertAccountType(String assetType) {
        // 检查输入的资产类型是否为空
        if (StringUtils.isEmpty(assetType)) {
            return null;
        }
        // 根据资产类型名称判断并返回对应的账户类型
        if (assetType.equals(AssetTypeEnum.HEAVY.name())) {
            return AccountType.ACCOUNT_TYPE_HEAVY;
        } else if (assetType.equals(AssetTypeEnum.LIGHT.name())) {
            return AccountType.ACCOUNT_TYPE_LIGHT;
        }
        // 如果输入的资产类型不在预定义范围内，返回null
        return null;
    }

    /**
     * 打印借款相关耗时（监控面板使用）
     *
     * @param args      参数信息
     * @param startTime 方法执行起始时间
     */
    public void costLogMonitor(Object[] args, long startTime, String lendMethodName) {
        try {
            for (Object arg : args) {
                if (arg instanceof TrialSchemeV2Req) {
                    TrialSchemeV2Req req = (TrialSchemeV2Req) arg;
                    String accountType = cacheService.getAccountType(req.getLoanLifeToken());
                    Map<String, Object> jsonMap = new HashMap<>();
                    jsonMap.put("accountType", accountType);
                    jsonMap.put("cost", System.currentTimeMillis() - startTime);
                    jsonMap.put("lendMethodName", lendMethodName);
                    MetricsLogger.logJson("hbloandeal_lend_method_cost_time", jsonMap);
                }
            }
        } catch (Exception e) {
            log.error("hbloandeal_lend_method_cost_time打印借款耗时异常", e);
        }
    }
}
