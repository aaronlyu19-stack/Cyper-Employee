package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.ChannelInterceptConfBo;
import cn.caijiajia.hbloandeal.bo.equity.EquityBuyPageConfBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.EquityCommonService;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.TryLendLightHeavyManage;
import cn.caijiajia.hbloandeal.service.lendv4.AccountTypeSupportService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.loanproduct.common.constant.AccountStatusEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * @author: gyk
 * @describle: 丘比特（借款3.0）
 **/
@Slf4j
@Service
public class LendV3Resolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private Configs configs;

    @Autowired
    private AccountTypeSupportService accountTypeSupportService;

    @Autowired
    private TryLendLightHeavyManage tryLendLightHeavyManage;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private HbloandealLoanMapService loanMapService;

    @Autowired
    private EquityCommonService equityCommonService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private EventProducer eventProducer;


    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req req) {

        // 初始化流程记录
        initProcessStorageRecord(req);

        // 借款撮合前置校验
        TryLendV2Resp resp = lendMatchPreCheck(req);
        if (Objects.nonNull(resp)) {
            return resp;
        }

        // 生成借款唯一流水号
        createLoanLifeToken(req);

        // 权益资格判断
        judgeEquityQualification(req);

        // 获取路由资方&获取风险阻断结果
        lendMatchManage.lendMatch(req);

        // 撮合超时校验
        lendMatchManage.checkMatchTimeOut(req);

        // 撮合结果处理，轻重分开
        return tryLendLightHeavyManage.tryLend(req);
    }

    /**
     * 借款撮合前置校验
     *
     * @param req 借款撮合参数
     * @return 校验不通过返回的trylend结果
     */
    private TryLendV2Resp lendMatchPreCheck(TryLendV2Req req) {

        TryLendV2Resp resp = null;

        // 渠道拦截校验
        resp = checkChannelIntercept(req);
        if (Objects.nonNull(resp)) {
            return resp;
        }

        // 查询是否存在权益hold单订单，如存在则引导购买权益
        OrderInfoBo orderInfo = equityCommonService.getOrderInfo();
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())
                && Objects.nonNull(orderInfo)
                && EquityCommonService.isEquityProduct(orderInfo.getExposeEquityProductClass())) {
            // 记录拦截埋点数据
            cacheInterceptRecord();

            // 记录拦截log,后续可配置告警，存在权益订单正常不应能走到这里
            logMonitorService.tryLendPreCheckIntercept(req, LogMonitorService.EQUITY_HOLD_ORDER_INTERCEPT);

            // 构建拦截引导弹窗 小于开关版本配置由于不支持前端不支持自动跳转，需要返回单按钮弹窗，高于版本的，则toast弹窗自动跳转
            EquityBuyPageConfBo equityBuyPageConfBo = configs.getEquityBuyPageConfBo();
            AlertInfo alertInfo = AlertInfo.builder()
                    .title(equityBuyPageConfBo.getEquityInterceptConf().getTitle())
                    .message(equityBuyPageConfBo.getEquityInterceptConf().getMessage())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().url(equityBuyPageConfBo.getEquityInterceptConf().getUrl())
                            .text(equityBuyPageConfBo.getEquityInterceptConf().getText()).build())
                    .build();
            if (1 == configs.getEquityBuyInterceptSwitch()) {
                resp = TryLendV2Resp.builder()
                        .nextStep(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP)
                        .toastInfo(equityBuyPageConfBo.getEquityInterceptConf())
                        .build();
            } else {
                resp = TryLendV2Resp.builder()
                        .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                        .alertInfo(alertInfo)
                        .build();
            }
            resp.setReasonCode(HbloandealConstants.TRY_LEND_EQUITY_HOLD_CODE);
            resp.setReasonDesc(HbloandealConstants.TRY_LEND_EQUITY_HOLD_MSG);
        }
        return resp;
    }

    /**
     * 记录拦截埋点数据
     */
    private void cacheInterceptRecord() {
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonCode(HbloandealConstants.TRY_LEND_EQUITY_HOLD_CODE);
        record.setReasonDesc("已有权益hold订单");
        recordService.sendMetricsLogger(record);
    }

    /**
     * 渠道拦截校验
     * <p>
     * 根据配置的渠道列表，拦截符合条件的用户并弹出toast弹窗
     *
     * @param req 借款撮合参数
     * @return 命中拦截时返回toast弹窗响应，否则返回null
     */
    private TryLendV2Resp checkChannelIntercept(TryLendV2Req req) {
        ChannelInterceptConfBo channelInterceptConf = configs.getChannelInterceptConf();
        if (channelInterceptConf == null || !BooleanUtils.isTrue(channelInterceptConf.getEnabled())) {
            return null;
        }

        if(CollectionUtils.isEmpty(channelInterceptConf.getAccountTypes())){
            return null;
        }

        // 当前用户账户类型不在配置的拦截账户类型列表中，则不处理拦截逻辑
        if(!channelInterceptConf.getAccountTypes().contains(req.getAccountType())){
            return null;
        }

        String requestChannel = ParameterThreadLocal.getRequestChannel();
        if (StringUtils.isBlank(requestChannel)
                || CollectionUtils.isEmpty(channelInterceptConf.getInterceptChannels())
                || !channelInterceptConf.getInterceptChannels().contains(requestChannel)) {
            return null;
        }

        log.info("[checkChannelIntercept] 命中渠道拦截, channel={}, uid={}", requestChannel, req.getUid());

        // 发用户拦截事件
        try {
            Map<String, Object> msgParam = Maps.newHashMap();
            msgParam.put("trigger", "HBLOANDEAL_TRYLEND_CHECK_INTERCEPT");
            msgParam.put("uid", req.getUid());
            eventProducer.send("usr_ent_loan_1st_step_channel_rej", (new Date()).getTime(), req.getUid(),
                    msgParam);
        } catch (Exception e) {
            log.warn("[checkChannelIntercept] 发用户拦截事件异常", e);
        }

        // 记录拦截埋点数据
        LendPrepositionRecord record = recordService.queryRecord();
        record.setReasonCode(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_CODE);
        record.setReasonDesc("渠道拦截: " + requestChannel);
        recordService.sendMetricsLogger(record);

        // 记录拦截日志
        logMonitorService.tryLendPreCheckIntercept(req, LogMonitorService.CHANNEL_INTERCEPT);

        // 构建toast弹窗响应
        TryLendV2Resp resp = TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_TOAST_TOOLTIP)
                .toastInfo(channelInterceptConf.getToastInfo())
                .build();
        resp.setReasonCode(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_CODE);
        resp.setReasonDesc(HbloandealConstants.TRY_LEND_CHANNEL_INTERCEPT_MSG);
        return resp;
    }

    /**
     * 生成借款流水号
     *
     * @param req 借款第一步请求参数
     */
    private void createLoanLifeToken(TryLendV2Req req) {

        String loanLifeToken = req.getLoanLifeToken();
        if (StringUtils.isEmpty(loanLifeToken)) {
            loanLifeToken = UUID.randomUUID().toString();
            FlowTraceContextThreadLocal.addNo(loanLifeToken);
            req.setLoanLifeToken(loanLifeToken);
            req.setFirstEntry(true);
            // 缓存请求req
            lendV2CacheService.cacheTryLendV2Req(loanLifeToken, req);
        }
    }


    /**
     * 初始化流程埋点记录
     *
     * @param req 借款第一步请求参数
     */
    private void initProcessStorageRecord(TryLendV2Req req) {

        // 前置借款流水
        LendPrepositionRecord record = recordService.queryRecord();

        // 动态流程埋点
        dealTrackData(req.getAccountType());

        // 借款流程流水埋点
        dealLendProcessStorageRecord(req, record);
    }

    /**
     * 判断p24权益资格
     *
     * @param req 借款第一步请求参数
     */
    private void judgeEquityQualification(TryLendV2Req req) {

        // 极速借款不支持权益
        boolean convenientLend = req.getScene() != null && LendSchemeSceneEnum.isConvenientLend(req.getScene().name());
        if (convenientLend) {
            return;
        }
        // 是否支持开关配置，由产品维护,轻重分开
        boolean supportEquity;
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())) {
            // 重
            supportEquity = 1 == configs.getP24EquitySupportSwitch();
        } else {
            // 轻
            supportEquity = 1 == configs.getLightEquitySupportConfig();
        }

        // 缓存是否命中24+权益资格
        lendV2CacheService.cacheSupportEquity(req.getLoanLifeToken(), supportEquity);
    }

    /**
     * 处理借款流程埋点流水信息
     *
     * @param req    借款第一步请求参数
     * @param record 埋点信息对象
     */
    private void dealLendProcessStorageRecord(TryLendV2Req req, LendPrepositionRecord record) {

        record.setIsOldLend("否");
        record.setLendProcessVersion(buildLendVersion(req.getLendV5Flag()));
        record.setContinueLend(BooleanUtils.isTrue(req.isContinueLend()));
        lendV2CacheService.cacheLendVersionByRequestId(ParameterThreadLocal.getRequestId(), buildLendVersion(req.getLendV5Flag()));

        // 极速借款入口直调，需要添加埋点
        dealConvenientAccountType(req, record);

        // 记录流水信息
        recordService.storageRecord(record);
    }

    /**
     * 构建借款版本号
     * <p>
     * 如果lendV5Flag指示使用V5版本，则返回"5"，否则返回"4"
     *
     * @param lendV5Flag 指示是否使用V5版本借款功能的布尔标志
     * @return 对应的借款版本号字符串，"5"表示V5版本，"4"表示借款4.0版本
     */
    private String buildLendVersion(Boolean lendV5Flag) {
        if (BooleanUtils.isTrue(lendV5Flag)) {
            return "5";
        }
        return "4";
    }


    /**
     * 处理动态流程埋点
     *
     * @param accountType 账户类型，用于标识不同轻重类型
     *                    <p>
     *                    该方法不返回任何值。
     */
    private void dealTrackData(String accountType) {
        // 初始化业务数据Map
        Map<String, String> bizData = Maps.newHashMap();
        // 添加账户类型到Map中
        bizData.put("accountType", accountType);
        // 如果ParameterThreadLocal中存在Iv，则将其转换为字符串并添加到Map中
        if (null != ParameterThreadLocal.getIv()) {
            bizData.put("clientVersion", ParameterThreadLocal.getIv().toString());
        }
        // 添加请求渠道到Map中
        bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        // 添加用户流量ID到Map中
        bizData.put("userFlowId", loanMapService.getUserFlowId());
        // 将构建好的业务数据Map添加到FlowTraceContextThreadLocal中，以供后续轨迹跟踪使用
        FlowTraceContextThreadLocal.addBizData(bizData);
    }


    /**
     * 获取轻重标识
     */
    @CostTimeAopSlice
    public void dealAccountType(TryLendV2Req req, LendPrepositionRecord record) {
        String accountType = req.getAccountType();
        cacheService.cacheAccountTypeLinkByRequestId(ParameterThreadLocal.getRequestId(), accountType);
        String uid = req.getUid();
        if (StringUtils.isBlank(accountType)) {
            String accountStatus = accountTypeSupportService.judgeBusinessType(uid);
            // 本期只做明确的轻重
            accountType = AccountStatusEnum.LIGHT_ASSET.name().equals(accountStatus) ? AccountType.ACCOUNT_TYPE_LIGHT :
                    (AccountStatusEnum.HEAVY_ASSET.name().equals(accountStatus) ? AccountType.ACCOUNT_TYPE_HEAVY : "");
            //此处一定会得知轻重标识
            record.setAccountTypeApi(StringUtil.isNullOrEmpty(accountType) ? "未知" : accountType);
            cacheService.cacheAccountTypeApiByRequestId(ParameterThreadLocal.getRequestId(), accountType);
            req.setAccountType(accountType);
        }
        log.info("[dealAccountType]:accountType为{}", accountType);
    }

    /**
     * 是否走1.0借款流程
     */
    private boolean lendV1Portal(TryLendV2Req req, LendPrepositionRecord record) {
        // 如果资金方为轻资产，不走1.0
        if (StringUtils.isNotEmpty(req.getAssetBank())) {
            return false;
        }
        //预借款，走1.0
        if (LendTypeEnum.PRELOAN.equals(req.getLendType())) {
            if (LendTypeEnum.PRELOAN.equals(req.getLendType())) {
                record.setReasonOldLend("预借款");
            }
            return true;
        }
        //丘比特，不走1.0
        if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())) {
            Map<String, Integer> lendV3HeavySwitchByBizType = configs.getLendV3HeavySwitchByBizType();
            if (MapUtils.isNotEmpty(lendV3HeavySwitchByBizType)) {
                Integer lendV3switch = lendV3HeavySwitchByBizType.get(req.getBizType());
                if (lendV3switch != null && lendV3switch == 1) {
                    req.setLendV3Switch(true);
                    return false;
                } else {
                    return true;
                }
            }
        }
        //还呗代偿 废弃
        if (LendTagEnum.PREFERRED_LEND.equals(req.getLendTagEnum())) {
            record.setReasonOldLend("还呗代偿");
            return true;
        }
        //走新借款流程
        return false;
    }

    /**
     * 处理极速借款业务场景下的轻重类型设置
     *
     * @param req    借款第一步入参
     * @param record 借款第一步的实体，用于存储轻重类型等相关信息
     */
    private void dealConvenientAccountType(TryLendV2Req req, LendPrepositionRecord record) {
        try {
            // 检查是否指定了极速借款场景
            if (null != req.getScene()) {
                // 如果请求中提供了轻重类型，则设置轻重类型链接
                if (StringUtils.isNotEmpty(req.getAccountType())) {
                    record.setAccountTypeLink(req.getAccountType());
                } else {
                    // 如果请求中未提供轻重类型，则默认为重账户类型
                    record.setAccountTypeApi(AccountType.ACCOUNT_TYPE_HEAVY);
                }
            }
        } catch (Exception e) {
            log.warn("dealConvenientAccountType error", e);
        }
    }
}
