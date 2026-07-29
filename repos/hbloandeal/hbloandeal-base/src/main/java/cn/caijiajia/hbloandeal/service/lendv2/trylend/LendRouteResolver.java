package cn.caijiajia.hbloandeal.service.lendv2.trylend;

import cn.caijiajia.accountbalance.common.constant.LimitTypeEnum;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.hbloandeal.aspect.AopSliceAspect;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.configs.RecommendAmountBo;
import cn.caijiajia.hbloandeal.bo.imprest.ImpRestConfig;
import cn.caijiajia.hbloandeal.bo.lendv2.NoticeInfo;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.RepaymentMethodEnum;
import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.LendReqClassName;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.producer.DataAnalysisProducer;
import cn.caijiajia.hbloandeal.service.HbloandealLoanMapService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountShiftService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.RepayTypeBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV2;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizTypeEnum;
import cn.caijiajia.lendengine.common.req.LendRouteV2Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.googlecode.aviator.Expression;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_ALERT;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_CONFIRM;

/**
 * @author shehong
 * @date 2019/11/18
 */
@Slf4j
@Service
public class LendRouteResolver implements LendResolver<TryLendV2Req, TryLendV2Resp> {

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired
    private Configs configs;

    @Resource(name = "lendV2Executor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private AccountShiftService accountShiftService;

    @Autowired
    private DataAnalysisProducer dataAnalysisProducer;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private AopSliceAspect aopSliceAspect;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LoanAmountService loanAmountService;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private HbloandealLoanMapService loanMapService;

    private static final String DEFAULT_KEY = "default";
    private static final String MAX_AMOUNT_KEY = "maxAmount";
    private static final String MIN_AMOUNT_KEY = "minAmount";
    private static final String MIN_AMOUNT_UNIT_KEY = "minAmountUnit";
    private static final String HUGE_LOAN_SINGLE_LEND = "hugeLoanSingleLend";
    private static final String HB_IMPREST_LEND = "impRestLend";
    private static final String STAGE_TEXT = "%s个月";
    private static final String ACCOUNTTYPE_LIGHT = "light";
    private static final String ACCOUNTTYPE_HEAVY = "heavy";
    private static final String NO_ACCOUNT = "noAccount";
    private static final Integer MAX_STAGE = 12;


    @Override
    public TryLendV2Resp resolveLendProcess(TryLendV2Req tryLendV2Req) {
        String className = tryLendV2Req.getClass().getName();
        String loanLifeToken = tryLendV2Req.getLoanLifeToken();
        String uid = tryLendV2Req.getUid();
        String bizType = tryLendV2Req.getBizType();
        String assetBank = tryLendV2Req.getAssetBank();
        String assetProductId = tryLendV2Req.getAssetProductId();
        String lendType = tryLendV2Req.getLendType() != null ? tryLendV2Req.getLendType().name() : LendTypeEnum.LOAN.name();
        String accountType = tryLendV2Req.getAccountType();
        String assetType = getCurrentAssetType(accountType, uid, bizType);
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("accountType", assetType.toLowerCase());
        if (null != ParameterThreadLocal.getIv()) {
            bizData.put("clientVersion", ParameterThreadLocal.getIv().toString());
        }
        bizData.put("requestChannel", ParameterThreadLocal.getRequestChannel());
        bizData.put("userFlowId", loanMapService.getUserFlowId());
        FlowTraceContextThreadLocal.addBizData(bizData);
        //当前用户没有可用的账户
        if (NO_ACCOUNT.equals(assetType)) {
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                    .alertInfo(configs.getNoAccountAlertInfo())
                    .build();
        }
        // 创建生命周期；
        boolean firstEntry = false;
        if (configs.getLoanLifeTokenForward() == 1 && cacheService.getLoanLifeTokenFirstEntry(tryLendV2Req.getLoanLifeToken())) {
            firstEntry = true;
            cacheService.cacheTryLendV2Req(loanLifeToken, tryLendV2Req);
        }
        if (configs.getLoanLifeTokenForward() == 0 && StringUtils.isBlank(loanLifeToken)) {
            firstEntry = true;
            loanLifeToken = UUID.randomUUID().toString();

            // 缓存请求；
            tryLendV2Req.setLoanLifeToken(loanLifeToken);
            cacheService.cacheTryLendV2Req(loanLifeToken, tryLendV2Req);
        }
        //把accountType放入缓存中
        cacheService.cacheAccountType(tryLendV2Req.getLoanLifeToken(), accountType);
        //将loanLifeToken记录到流水表中
        lendPrepositionRecordService.loanLifeTokenRecord(tryLendV2Req.getLoanLifeToken());
        // 调用路由接口；
        LendRouteV2Req lendRouteV2Req = obtainLendRouteV2ReqParam(bizType, assetBank, assetProductId, loanLifeToken, accountType);
        LendRouteV2Resp lendRouteV2Resp = requestLendRouteV2Resp(firstEntry, lendRouteV2Req, tryLendV2Req.getLendV3Switch());

        // 路由接口返回异常状态码；
        responseErrorCode(lendRouteV2Resp, lendType, bizType, className, accountType, null);

        // 没有路由出资金方(非首次路由)
        if (lendRouteV2Resp != null && Objects.isNull(lendRouteV2Resp.getMaxLend())) {
            return TryLendV2Resp.builder().nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP).alertInfo(configs.getLendRouteFailConf().get("noAssetBank")).build();
        }

        // 调查问卷；
        List<LoanQuestion> questions = obtainQuestions(lendRouteV2Resp);

        //首次路由且超时，返回空结果；
        if (firstEntry && Objects.isNull(lendRouteV2Resp)) {
            return obtainOvertimeTryLendV2Resp(loanLifeToken, bizType, lendType, questions);
        }

        // 没有借款区间（借款区间经过单位转换后，最大金额小于最小金额）；
        if (noAmountArea(bizType, lendRouteV2Resp.getMinLend(), lendRouteV2Resp.getMaxLend(), loanLifeToken)) {
            return obtainNoAmountAreaResp(bizType, lendRouteV2Resp.getMinLend(), lendRouteV2Resp.getMaxLend(), loanLifeToken);
        }
        //缓存productCd
        if (StringUtil.isNotEmpty(tryLendV2Req.getProductCd())) {
            cacheService.cacheProductCd(loanLifeToken, tryLendV2Req.getProductCd());
        }
        // 构建客户端参数；
        TryLendV2Info tryLendV2Info = obtainTryLendV2Info(tryLendV2Req.getLendV5Flag(), loanLifeToken, uid, bizType, assetBank, lendType, accountType, lendRouteV2Resp);
        if (StringUtils.isEmpty(tryLendV2Req.getProduct())) {
            tryLendV2Req.setProduct(lendRouteV2Resp.getProduct());
            cacheService.cacheTryLendV2Req(loanLifeToken, tryLendV2Req);
        }

        //借款2.0流程，走到这里，下一步会试算，故此时根据loanLifeToken缓存相关前置落表数据
        LendPrepositionRecord record = lendPrepositionRecordService.queryRecord();
        lendPrepositionRecordService.cacheAllLendRecord(LendPrepositionRecordService.TRY_LEND_RECORD_ALL, loanLifeToken, record);
        lendPrepositionRecordService.lendVersionAllRecord(loanLifeToken);
        lendPrepositionRecordService.accountTypeApiAllRecord(loanLifeToken);
        lendPrepositionRecordService.accountTypeLinkAllRecord(loanLifeToken);

        // 返回结果；
        return TryLendV2Resp.builder()
                .lendInfo(tryLendV2Info)
                .nextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC)
                .loanQuestions(questions)
                .build();
    }

    /**
     * 判断路由接口是否返回异常状态码；
     *
     * @param lendRouteV2Resp 路由接口响应；
     * @return 命中异常状态，弹出提示，否则返回null；
     */
    public void responseErrorCode(LendRouteV2Resp lendRouteV2Resp, String lendType, String bizType, String className, String accountType, String loanLifeToken) {
        log.info("命中异常状态:accountType-{},lendRouteV2Resp-{}", accountType, JSON.toJSONString(lendRouteV2Resp));
        Map<String, MatchErrorCodeMsgInfo> lendV3ErrorCodeMessage = configs.getLendV3ErrorCodeMessage();
        // 路由接口返回空（第一次调用路由接口，并且超时）
        if (Objects.isNull(lendRouteV2Resp)) {
            MatchErrorCodeMsgInfo errorCodeMsgInfo = lendV3ErrorCodeMessage.get("lendRouteDefault");
            String message = errorCodeMsgInfo.getAlertInfo().getMessage();
            sendLendRouteExceptionCodeRecord(className, 500, message, loanLifeToken, lendType, bizType, accountType, message);
            log.info("路由接口返回为空");
            return;
        }
        Integer respCode = lendRouteV2Resp.getRespCode();
        String respMsg = lendRouteV2Resp.getRespMsg();
        String respCodeString = String.valueOf(respCode);
        if (200 == respCode) {
            return;
        }
        MatchErrorCodeMsgInfo errorCodeMsgInfo = lendV3ErrorCodeMessage.get(respCodeString);
        if (null == errorCodeMsgInfo) {
            errorCodeMsgInfo = lendV3ErrorCodeMessage.get("lendRouteDefault");
        }
        if (errorCodeMsgInfo.getType().equals(CODE_MSG_TYPE_CONFIRM)) {
            String message = errorCodeMsgInfo.getConfirmInfo().getMessage();
            sendLendRouteExceptionCodeRecord(className, respCode, message, loanLifeToken, lendType, bizType, accountType, respMsg);
        } else if (errorCodeMsgInfo.getType().equals(CODE_MSG_TYPE_ALERT)) {
            String message = errorCodeMsgInfo.getAlertInfo().getMessage();
            sendLendRouteExceptionCodeRecord(className, respCode, message, loanLifeToken, lendType, bizType, accountType, respMsg);
        }
    }

    public void sendLendRouteExceptionCodeRecord(String className, Integer respCode, String message, String loanLifeToken, String lendType, String bizType, String accountType, String respMsg) {
        if (LendReqClassName.TryLendV2Req.equals(className)) {
            lendPrepositionRecordService.lendRouteExceptionCodeRecord(respCode, message);
        } else if (LendReqClassName.TrialSchemeV2Req.equals(className)) {
            lendPrepositionRecordService.lendRouteExceptionCodeRecordForTrialScheme(respCode, message, loanLifeToken);
        }
        // 异常码转拦截消息
        sendLendExceptionMsg(respCode, message, respMsg, lendType, bizType, className, accountType);
        throw new CjjClientException(respCode, message, CjjException.ErrorLevel.FATAL);
    }

    /**
     * 借款 2.0 路由返回的异常码拦截
     *
     * @param respCode
     * @param errMsg
     * @param respMsg
     * @param lendType
     * @param bizType
     * @param className
     */
    public void sendLendExceptionMsg(Integer respCode, String errMsg, String respMsg, String lendType, String bizType, String className, String accountType) {
        try {
            if (StringUtil.isNullOrEmpty(respMsg)) {
                respMsg = "lendengine返回message为空";
            }
            String uid = ParameterThreadLocal.getUid();
            LendExceptionMsg lendExceptionMsg = LendExceptionMsg.builder()
                    .uid(uid)
                    .requestId(ParameterThreadLocal.getRequestId())
                    .requestApi(StatisticsThreadLocal.getApiName())
                    .exceptionType(CjjException.class.getName())
                    .errorCode(respCode)
                    .replaceMsg(errMsg)
                    .sourceMsg(respMsg)
                    .build();
            aopSliceAspect.setLendExceptionMsg(lendType, bizType, lendExceptionMsg, uid, accountType);
            aopSliceAspect.setInterceptPhase(className, lendExceptionMsg);
            dataAnalysisProducer.sendLendExceptionMsg(lendExceptionMsg);
        } catch (Exception e) {
            log.error("路由返回的异常码拦截报错,r_i:{}", ParameterThreadLocal.getRequestId(), e);
        }
    }


    public String getTrackName(String respCodeString) {
        return "23000".equals(respCodeString) ? "用户无可用额度" : null;
    }

    /**
     * 构建客户端参数;
     */
    public TryLendV2Info obtainTryLendV2Info(Boolean lendV5Flag, String loanLifeToken, String uid, String bizType, String assetBank, String lendType, String accountType, LendRouteV2Resp lendRouteV2Resp) {

        // 构建客户端参数；
        TryLendV2Info tryLendV2Info = buildLendInfo(lendV5Flag, lendRouteV2Resp, uid, bizType, loanLifeToken, assetBank, lendType, accountType, false);

        //组装分期
        StageInfo stageInfo = buildStageInfo(lendRouteV2Resp.getStageList(), bizType, uid);
        tryLendV2Info.setStageInfo(stageInfo);

        //组装还款方式
        RepaymentMethodInfo repaymentMethodInfo = buildRepaymentMethodInfo(lendRouteV2Resp.getRepayTypList(), bizType);
        tryLendV2Info.setRepaymentMethodInfo(repaymentMethodInfo);

        tryLendV2Info.setBizType(bizType);

        //前置流程记录
        lendPrepositionRecordService.amountAndStageAndRepaymentMethodRecord(lendRouteV2Resp.getMinLend(), lendRouteV2Resp.getMaxLend(), bizType, stageInfo, repaymentMethodInfo, null, loanLifeToken);

        //缓存结果
        cacheService.cacheTryLendV2Info(loanLifeToken, tryLendV2Info);

        return tryLendV2Info;
    }

    /**
     * 无可用金额区间-alter提示；
     */
    public TryLendV2Resp obtainNoAmountAreaResp(String bizType, Integer minLend, Integer maxLend, String loanLifeToken) {
        //新借款单位
        Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken, bizType);
        MaxMinAmount maxMinAmount = obtainMaxMinAmount(minLend, maxLend, minAmountUnit);
        AlertInfo alertInfo = configs.getLendRouteFailConf().get("noAmountArea");
        String msg = String.format(alertInfo.getMessage(), maxMinAmount.getMinAmountStr());
        alertInfo.setMessage(msg);

        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                .alertInfo(alertInfo)
                .build();
    }

    /**
     * 是否有可用的金额区间；
     */
    public boolean noAmountArea(String bizType, Integer minLend, Integer maxLend, String loanLifeToken) {
        //金额上下限
        MaxMinAmount maxMinAmount = obtainMaxMinAmount(minLend, maxLend, loanAmountService.buildAmountUnit(loanLifeToken, bizType));
        Integer minAmountUnit = maxMinAmount.getMinAmountUnit();
        int minAmount = maxMinAmount.getMinAmount();
        int maxAmount = maxMinAmount.getMaxAmount();

        // 金额经过转换后最大金额小于最小金额；
        boolean result = maxAmount < minAmount || maxAmount < minAmountUnit;
        log.info("是否不存在金额区间：{},uid:{}", result, ParameterThreadLocal.getUid());
        return result;
    }

    /**
     * 路由接口
     *
     * @param firstEntry     是否从首页进入借款页面
     * @param lendRouteV2Req 路由请求参数；
     * @return LendRouteV2Resp 路由结果
     */
    public LendRouteV2Resp requestLendRouteV2Resp(boolean firstEntry, LendRouteV2Req lendRouteV2Req, Boolean lendV3Switch) {

        // 支持mock测试；
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();

        Callable<LendRouteV2Resp> lendRouteTask = () -> {
            commonReqParams.applyToCurrentThread();
            if (BooleanUtils.isTrue(lendV3Switch)) {
                Map<String, String> reqParam = Maps.newHashMap();
                reqParam.put("uid", lendRouteV2Req.getUid());
                reqParam.put("bizType", lendRouteV2Req.getBizType());
                reqParam.put("lendSource", lendRouteV2Req.getLendSource());
                reqParam.put("lendAmount", StringUtil.isNotEmptyToString(lendRouteV2Req.getLendAmount()));
                reqParam.put("stage", StringUtil.isNotEmptyToString(lendRouteV2Req.getStage()));
                reqParam.put("repayType", lendRouteV2Req.getRepayType());
                reqParam.put("bizSerial", lendRouteV2Req.getBizSerial());
                reqParam.put("assetType", lendRouteV2Req.getAssetType());
                reqParam.put("bank", lendRouteV2Req.getBank());
                reqParam.put("assetId", lendRouteV2Req.getAssetId());
                reqParam.put("excludeBanks", JSONObject.toJSONString(lendRouteV2Req.getExcludeBanks()));
                LendRouteV3Resp lendRouteV3Resp = lendEngineRouteFeignClient.lendRoute(reqParam);
                LendRouteV2Resp lendRouteV2Resp = modelMapper.map(lendRouteV3Resp, LendRouteV2Resp.class);
                List<RepayTypeBo> repayTypeBoList = copyRepayTypeBo(lendRouteV3Resp.getRepayTypList());
                lendRouteV2Resp.setRepayTypList(repayTypeBoList);
                return lendRouteV2Resp;
            }
            return JSON.parseObject(lendEngineFeignClient.getLendRouteV2(
                    lendRouteV2Req.getUid(),
                    lendRouteV2Req.getBizType(),
                    lendRouteV2Req.getLendSource(),
                    lendRouteV2Req.getLendAmount(),
                    lendRouteV2Req.getStage(),
                    lendRouteV2Req.getRepayType(),
                    lendRouteV2Req.getBizSerial(),
                    lendRouteV2Req.getAssetType(),
                    lendRouteV2Req.getBank(),
                    lendRouteV2Req.getAssetId(),
                    lendRouteV2Req.getExcludeBanks()), LendRouteV2Resp.class);
        };

        // 解决借款第一步慢问题：当第一次调用路由接口时，超过给定时间，返回空数据，其他情况正常调用；
        LendRouteV2Resp lendRouteV2Resp = null;
        try {
            if (!firstEntry) {
                lendRouteV2Resp = lendRouteTask.call();
            } else {
                Future<LendRouteV2Resp> lendRouteFuture = taskExecutor.submit(lendRouteTask);
                lendRouteV2Resp = lendRouteFuture.get(configs.getLendRouteTimeout(), TimeUnit.MILLISECONDS);
            }
        } catch (TimeoutException e) {
            log.warn("uid为" + ParameterThreadLocal.getUid() + ",lendengine路由接口调用超时", e);
        } catch (Exception e) {
            log.warn("uid为" + ParameterThreadLocal.getUid() + ",lendengine路由接口异常", e);
            throw new CjjClientException();
        }
        return lendRouteV2Resp;
    }

    /**
     * 获取调查问卷；
     */
    public List<LoanQuestion> obtainQuestions(LendRouteV2Resp lendRouteV2Resp) {
        List<LoanQuestion> questions = null;
        if (lendRouteV2Resp != null && CollectionUtils.isNotEmpty(lendRouteV2Resp.getLoanQuestions())) {
            questions = lendRouteV2Resp.getLoanQuestions().stream().map(loanQuestion ->
                    LoanQuestion.builder().answers(loanQuestion.getAnswers())
                            .column(loanQuestion.getColumn())
                            .key(loanQuestion.getKey())
                            .length(loanQuestion.getLength())
                            .prompt(loanQuestion.getPrompt())
                            .title(loanQuestion.getTitle())
                            .type(loanQuestion.getType())
                            .name(loanQuestion.getName()).build()
            ).collect(Collectors.toList());
        }
        return questions;
    }

    /**
     * 调用路由接口超时
     * 返回空数据给客户端；
     */
    public TryLendV2Resp obtainOvertimeTryLendV2Resp(String loanLifeToken, String bizType, String lendType, List<LoanQuestion> questions) {

        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        LendV2PageBo tryLendBo = Optional.ofNullable(lendConfig.get(bizType)).orElse(lendConfig.get(DEFAULT_KEY));

        TryLendV2Info lendInfo = new TryLendV2Info();
        lendInfo.setLendAmountPlaceholder(tryLendBo.getLendAmountPlaceholder());
        lendInfo.setTitle(tryLendBo.getTitle());
        lendInfo.setLendType(lendType);
        lendInfo.setLoanLifeToken(loanLifeToken);
        lendInfo.setNeedReroute(true);

        TryLendV2Resp resp = TryLendV2Resp.builder()
                .lendInfo(lendInfo)
                .nextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC)
                .loanQuestions(questions)
                .build();
        resp.setReasonCode("66000");
        resp.setReasonDesc("借款撮合超时");
        return resp;
    }

    /**
     * 路由接口
     *
     * @param bizType        业务类型
     * @param lendAmount     借款金额
     * @param repaymentWay   还款方式
     * @param stage          分期
     * @param assetBank      资金方
     * @param assetProductId 资金方产品ID
     * @param loanLifeToken  生命周期
     * @param accountType    账户类型
     * @return LendRouteV2Resp 路由结果
     */
    public LendRouteV2Req obtainLendRouteV2ReqParam(String bizType, Integer lendAmount, String repaymentWay, Integer stage, String assetBank, String assetProductId, String loanLifeToken, String accountType) {
        String uid = ParameterThreadLocal.getUid();
        LendRouteV2Req lendRouteV2Req = new LendRouteV2Req();
        lendRouteV2Req.setUid(uid);
        lendRouteV2Req.setBizType(bizType);
        lendRouteV2Req.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        lendRouteV2Req.setLendAmount(lendAmount);
        lendRouteV2Req.setRepayType(repaymentWay);
        lendRouteV2Req.setStage(stage);
        lendRouteV2Req.setBizSerial(loanLifeToken);
        String currentAssetType = getCurrentAssetType(accountType, uid, bizType);
        lendRouteV2Req.setAssetType(currentAssetType);

        // 轻资产才有必要传这两个参数，重资产一定不能传；
        if (AssetTypeEnum.LIGHT.name().equals(currentAssetType)) {
            lendRouteV2Req.setBank(assetBank);
            lendRouteV2Req.setAssetId(assetProductId);
        }
        return lendRouteV2Req;
    }

    private LendRouteV2Req obtainLendRouteV2ReqParam(String bizType, String assetBank, String assetProductId, String loanLifeToken, String accountType) {
        return obtainLendRouteV2ReqParam(bizType, null, null, null, assetBank, assetProductId, loanLifeToken, accountType);
    }


    private Integer buildAvailableMaxLend(Integer minAmountUnit, LendRouteV2Resp lendRouteV2Resp, Integer maxLend) {
        Integer availableMaxLend = lendRouteV2Resp.getAvailableMaxLend();
        if (null != availableMaxLend) {
            availableMaxLend = availableMaxLend <= maxLend ? availableMaxLend : maxLend;
        } else {
            availableMaxLend = maxLend;
        }
        //处理真实可用额度
        return dealAvailableMaxLend(availableMaxLend, minAmountUnit);
    }

    /**
     * @param lendRouteV2Resp 路由结果
     * @param uid             用户ID
     * @param bizType         业务类型
     * @param loanLifeToken   借款生命周期
     * @param assetBank       从首页进入带进的资方
     * @param lendType        借款类型
     * @param accountType     资产类型
     * @return lendInfo       借款信息
     */
    public TryLendV2Info buildLendInfo(Boolean lendV5Flag, LendRouteV2Resp lendRouteV2Resp, String uid, String bizType, String loanLifeToken, String assetBank, String lendType, String accountType, boolean reduceLimit) {
        Integer minLend = lendRouteV2Resp.getMinLend();
        Integer maxLend = lendRouteV2Resp.getMaxLend();
        //新借款单位
        Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken, bizType);

        //REQ-22208 对客额度需求:处理真实可用额度
        Integer availableMaxLend = buildAvailableMaxLend(minAmountUnit, lendRouteV2Resp, maxLend);

        //是否使用储蓄卡借款
        boolean useDebitOnly = lendV2CardService.useDebitOnly(bizType, assetBank);

        //金额上下限
        MaxMinAmount maxMinAmount = obtainMaxMinAmount(minLend, maxLend, minAmountUnit);

        //缓存借款额度，借款提交的时候check使用
        cacheService.cacheLendLimitCache(loanLifeToken, availableMaxLend, maxMinAmount.getMaxAmount(), minLend);

        //借款金额下方的提示话术
        Map<String, LendTipInfo> lendTipInfoMap = buildLendTipInfo(lendV5Flag, uid, bizType, maxMinAmount.getMinAmountUnitStr(), maxMinAmount.getMaxAmountStr(), maxMinAmount.getMinAmountStr());

        //借款金额下下方的提示话术
        Map<String, String> reduceLimitTipMap = buildLendSubTipInfo(reduceLimit);

        //判断是否是轻资产
        String assetType = getCurrentAssetType(accountType, uid, bizType);
        boolean isLightAsset = AssetTypeEnum.LIGHT.name().equals(assetType);

        //轻资产资金方添加固定话术提示
        String fixedTipMarkdown = getLightAssetFixedTip(assetBank, isLightAsset, null, loanLifeToken);

        //借款公告信息
        NoticeInfo noticeInfo = Optional.ofNullable(configs.getNoticeInfoConfig().get(bizType)).orElse(configs.getNoticeInfoConfig().get(DEFAULT_KEY));

        //推荐借款金额
        RecommendAmountInfo recommendAmountInfo = buildRecommendAmountInfo(bizType, minLend, availableMaxLend, loanLifeToken);

        //客户端埋点
        String trackName = buildTrackName(bizType, isLightAsset);

        //缓存结果
        lendInfoAfterCache(isLightAsset, loanLifeToken, accountType, bizType, lendRouteV2Resp);

        // 构建返回
        return assembleLendInfo(bizType, availableMaxLend, minAmountUnit, lendType, loanLifeToken, assetBank, useDebitOnly, maxMinAmount,
                lendTipInfoMap, fixedTipMarkdown, noticeInfo, recommendAmountInfo, trackName, reduceLimitTipMap);
    }


    /**
     * 构建借款初始页面后缓存
     *
     * @param isLightAsset    是否是轻资产
     * @param loanLifeToken   借款生命周期
     * @param accountType     轻重类型
     * @param bizType         业务类型
     * @param lendRouteV2Resp 借款撮合/路由返回
     */
    private void lendInfoAfterCache(boolean isLightAsset, String loanLifeToken, String accountType, String bizType, LendRouteV2Resp lendRouteV2Resp) {
        if (isLightAsset) {
            if (1 == configs.getCacheAssetIdBankSwitch()) {
                cacheService.cacheAssetIdAndBank(loanLifeToken, lendRouteV2Resp.getAssetProductId(), lendRouteV2Resp.getAssetBank());
            } else {
                cacheService.cacheAssetBank(loanLifeToken, lendRouteV2Resp.getAssetBank());
                cacheService.cacheAssetProductId(loanLifeToken, lendRouteV2Resp.getAssetProductId());
            }
            cacheService.cacheLightAssetBankLend(loanLifeToken, true);
        } else {
            cacheService.cacheLightAssetBankLend(loanLifeToken, false);
        }
        cacheService.cacheAccountType(loanLifeToken, accountType);
        cacheService.cacheBizType(loanLifeToken, bizType);
    }


    public MaxMinAmount obtainMaxMinAmount(Integer minLend, Integer maxLend, Integer minAmountUnit) {
        //金额上下限
        Integer minAmount = minLend % minAmountUnit == 0 ? minLend : (minLend / minAmountUnit + 1) * minAmountUnit;
        Integer maxAmount = (maxLend / minAmountUnit) * minAmountUnit;

        String minAmountStr = MoneyUtil.fenInteger2YuanBigDecimal(minAmount).toString();
        String maxAmountStr = MoneyUtil.fenInteger2YuanBigDecimal(maxAmount).toString();
        String minAmountUnitStr = MoneyUtil.fenInteger2YuanBigDecimal(minAmountUnit).toString();
        /**借款3.0*/
        if (configs.getLendV3Gray() == 1) {
            minAmountStr = MoneyUtil.fenInteger2YuanBigDecimal(minAmount).stripTrailingZeros().toPlainString();
            maxAmountStr = MoneyUtil.fenInteger2YuanBigDecimal(maxAmount).stripTrailingZeros().toPlainString();
            minAmountUnitStr = MoneyUtil.fenInteger2YuanBigDecimal(minAmountUnit).stripTrailingZeros().toPlainString();
        }
        return new MaxMinAmount(minAmountUnit, minAmount, maxAmount, minAmountStr, maxAmountStr, minAmountUnitStr);
    }

    private Integer dealAvailableMaxLend(Integer maxLend, Integer minAmountUnit) {
        return (maxLend / minAmountUnit) * minAmountUnit;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaxMinAmount {
        Integer minAmountUnit;

        Integer minAmount;
        Integer maxAmount;

        String minAmountStr;
        String maxAmountStr;
        String minAmountUnitStr;
    }

    /**
     * 获取分期展示信息
     *
     * @param stageBoList 分期集合
     * @param bizType     业务类型；
     * @return stageDetails  分期列表
     */
    public StageInfo buildStageInfo(List<StageBoV2> stageBoList, String bizType, String uid) {
        return buildStageInfoV2(stageBoList, bizType, uid);
    }


    /**
     * 获取分期展示信息
     *
     * @param stageBoList 分期集合
     * @param bizType     业务类型；
     * @return stageDetails  分期列表
     */
    public StageInfo buildStageInfoV2(List<StageBoV2> stageBoList, String bizType, String uid) {
        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        String stageKey = Optional.ofNullable(lendConfig.get(bizType)).orElse(lendConfig.get(DEFAULT_KEY)).getStageKey();
        NoticeInfo noticeInfo = Optional.ofNullable(configs.getNoticeInfoConfig().get(bizType)).orElse(configs.getNoticeInfoConfig().get(DEFAULT_KEY));
        String stageNotice = noticeInfo.getStageNotice();

        // 借款2.0展示特殊期数的开关,用于客户端版本控制 大于版本 1049999
        boolean clientSupportSwitch = configs.getLendV2ShowLargerStageSwitch() == 1;

        // 特殊期数列表
        List<Integer> specialStages = configs.getSpecialStages();

        // 过滤不支持的期数
        List<StageBoV2> stageBoV2s = stageBoList.stream().filter(stageBoV2 -> {
            // 期数不可用
            if (!stageBoV2.isEnable()) {
                return false;
            }
            Integer stage = stageBoV2.getStage();
            // 特殊期数判断
            if (specialStages.contains(stage)) {
                // 借款2.0 客户端对特殊期数支持
                return clientSupportSwitch;
            }
            return true;
        }).collect(Collectors.toList());

        //备用金分期校验
        if (BizTypeCode.isHbImpRest(bizType)) {
            ImpRestConfig impRestConfig = configs.getImpRestConfig();
            stageBoV2s = stageBoList.stream().filter(stageBoV2 -> {
                // 期数不可用
                if (!stageBoV2.isEnable()) {
                    return false;
                }
                Integer stage = stageBoV2.getStage();
                // 特殊期数判断
                return impRestConfig.getImpRestSupportStageList().contains(stage);
            }).collect(Collectors.toList());
        }

        // 可用最大分期
        Integer maxEnableStage = stageBoV2s.stream().mapToInt(StageBoV2::getStage).max().orElse(0);

        // 如果默认分期为 0 (无可用默认分期),重置默认分期
        Integer defaultStage = stageBoV2s.stream().filter(StageBoV2::isDefaultStage).mapToInt(StageBoV2::getStage).findFirst().orElse(0);
        if (defaultStage == 0) {
            defaultStage = maxEnableStage;
        }
        List<StageInfo.StageDetail> stageDetails = Lists.newArrayList();
        StageInfo stageInfo = new StageInfo();
        for (StageBoV2 stageBo : stageBoV2s) {
            Integer currentStage = stageBo.getStage();
            StageInfo.StageDetail stageDetail = StageInfo.StageDetail.builder()
                    .text(String.format(STAGE_TEXT, currentStage))
                    .tagText(stageBo.getCornerMark())
                    .defaultFlag(defaultStage.equals(currentStage))
                    .enable(true)
                    .key(currentStage)
                    .stageDesc(stageBo.getRecommendRemark())
                    .build();
            stageDetails.add(stageDetail);
        }
        stageInfo.setStageList(stageDetails);
        stageInfo.setStageKey(stageKey);
        stageInfo.setStageNotice(stageNotice);
        return stageInfo;
    }

    /**
     * 借款3.0:获取分期展示信息(不支持的期数置灰)
     *
     * @param stageBoList 分期集合
     * @param bizType     业务类型；
     * @return stageDetails  分期列表
     */
    public StageInfo buildStageInfoV3(List<StageBoV2> stageBoList, String bizType, String uid) {
        log.info("buildStageInfoV3-stageBoList:{},uid:{}", JSONObject.toJSONString(stageBoList), uid);
        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        String stageKey = Optional.ofNullable(lendConfig.get(bizType)).orElse(lendConfig.get(DEFAULT_KEY)).getStageKey();
        NoticeInfo noticeInfo = Optional.ofNullable(configs.getNoticeInfoConfig().get(bizType)).orElse(configs.getNoticeInfoConfig().get(DEFAULT_KEY));
        String stageNotice = noticeInfo.getStageNotice();

        // 借款2.0展示特殊期数的开关,用于客户端版本控制
        boolean clientSupportSwitch = configs.getLendV2ShowLargerStageSwitch() == 1;

        // 特殊期数列表
        List<Integer> specialStages = configs.getSpecialStages();

        // 过滤不支持的期数
        List<StageBoV2> stageBoV2s = stageBoList.stream().filter(stageBoV2 -> {
            Integer stage = stageBoV2.getStage();
            // 特殊期数判断
            if (specialStages.contains(stage)) {
                // 借款2.0 客户端对特殊期数支持
                return clientSupportSwitch;
            }
            return true;
        }).collect(Collectors.toList());

        //备用金分期校验
        if (BizTypeCode.isHbImpRest(bizType)) {
            ImpRestConfig impRestConfig = configs.getImpRestConfig();
            stageBoV2s = stageBoList.stream().filter(stageBoV2 -> {
                // 期数不可用
                if (!stageBoV2.isEnable()) {
                    return false;
                }
                Integer stage = stageBoV2.getStage();
                // 特殊期数判断
                return impRestConfig.getImpRestSupportStageList().contains(stage);
            }).collect(Collectors.toList());
        }

        // 可用最大分期
        Integer maxEnableStage = stageBoV2s.stream().mapToInt(StageBoV2::getStage).max().orElse(0);

        // 如果默认分期为 0 (无可用默认分期),重置默认分期
        Integer defaultStage = stageBoV2s.stream().filter(StageBoV2::isDefaultStage).mapToInt(StageBoV2::getStage).findFirst().orElse(0);
        if (defaultStage == 0) {
            defaultStage = maxEnableStage;
        }
        List<StageInfo.StageDetail> stageDetails = Lists.newArrayList();
        StageInfo stageInfo = new StageInfo();
        for (StageBoV2 stageBo : stageBoV2s) {
            Integer currentStage = stageBo.getStage();
            StageInfo.StageDetail stageDetail = StageInfo.StageDetail.builder()
                    .text(String.format(STAGE_TEXT, currentStage))
                    .tagText(stageBo.getCornerMark())
                    .defaultFlag(defaultStage.equals(currentStage))
                    .enable(stageBo.isEnable())
                    .key(currentStage)
                    .stageDesc(stageBo.getRecommendRemark())
                    .build();
            stageDetails.add(stageDetail);
        }
        stageInfo.setStageList(stageDetails);
        stageInfo.setStageKey(stageKey);
        stageInfo.setStageNotice(stageNotice);
        return stageInfo;
    }


    /**
     * 获取还款方式列表
     *
     * @param repayTypeList 还款方式列表
     * @param bizType       业务类型
     * @return repaymentMethodDetails 还款方式列表
     */
    public RepaymentMethodInfo buildRepaymentMethodInfo(List<RepayTypeBo> repayTypeList, String bizType) {

        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        String repaymentKey = Optional.ofNullable(lendConfig.get(bizType)).orElse(lendConfig.get(DEFAULT_KEY)).getRepaymentKey();
        String repaymentNotice = Optional.ofNullable(configs.getNoticeInfoConfig().get(bizType))
                .orElse(configs.getNoticeInfoConfig().get(DEFAULT_KEY))
                .getRepaymentMethodNotice();
        Map<String, String> repaymethodConfig = configs.getRepaymethodConfig();

        RepaymentMethodInfo repaymentMethodInfo = new RepaymentMethodInfo();
        List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodDetails = Lists.newArrayList();
        for (RepayTypeBo repayTypeBo : repayTypeList) {
            String repayTypCode = repayTypeBo.getRepayTypCode();
            if (RepaymentMethodEnum.PLAN_REPAY.name().equals(repayTypCode) && !repayTypeBo.isEnable()) {
                continue;
            }
            RepaymentMethodInfo.RepaymentMethodDetail repaymentMethodDetail = RepaymentMethodInfo.RepaymentMethodDetail.builder().build();
            if (RepaymentMethodEnum.PLAN_REPAY.name().equals(repayTypCode) && BizTypeCode.isHbImpRest(bizType)) {
                repaymentMethodDetail.setTitle(repaymethodConfig.get("IMP_PLAN_REPAY"));
                repaymentMethodDetail.setRepaymentWayType(repayTypCode);
                repaymentMethodDetail.setDefaultSelected(repayTypeBo.isDefaultRepay());
            } else {
                repaymentMethodDetail.setTitle(repayTypeBo.getRepayTypName());
                repaymentMethodDetail.setRepaymentWayType(repayTypCode);
                repaymentMethodDetail.setDefaultSelected(repayTypeBo.isDefaultRepay());
                repaymentMethodDetail.setDisabled(!repayTypeBo.isEnable());
                repaymentMethodDetail.setIconText(repayTypeBo.getCornerMark());
                repaymentMethodDetail.setOriginTips(repayTypeBo.getRemark());
                repaymentMethodDetail.setTips(repaymethodConfig.get(repayTypCode));
            }
            repaymentMethodDetails.add(repaymentMethodDetail);
        }
        repaymentMethodInfo.setRepaymentMethodList(repaymentMethodDetails);
        repaymentMethodInfo.setRepaymentMethodKey(repaymentKey);
        repaymentMethodInfo.setRepaymentMethodNotice(repaymentNotice);
        return repaymentMethodInfo;
    }

    /**
     * 推荐金额展示栏
     *
     * @param bizType 业务类型
     * @param minLend 金额下限
     * @param maxLend 金额上限
     * @return RecommendAmountInfo 推荐金额展示信息
     */
    public RecommendAmountInfo buildRecommendAmountInfo(String bizType, Integer minLend, Integer maxLend, String loanLifeToken) {
        try {
            Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
            List<RecommendAmountBo> recommendAmountRuleList = configs.getRecommendAmountConfig();
            LendV2PageBo tryLendBo = lendConfig.get(bizType) != null ? lendConfig.get(bizType) : lendConfig.get(DEFAULT_KEY);
            Integer minAmountUnit = loanAmountService.buildAmountUnit(loanLifeToken, bizType);
            Integer minAmount = minLend % minAmountUnit == 0 ? minLend : (minLend / minAmountUnit + 1) * minAmountUnit;
            Integer maxAmount = (maxLend / minAmountUnit) * minAmountUnit;
            String recommendAmountKey = tryLendBo.getRecommendAmountKey();

            if (CollectionUtils.isEmpty(recommendAmountRuleList)) {
                return null;
            }
            Map<String, Object> params = Maps.newHashMap();
            params.put("maxAmount", maxAmount);
            params.put("minAmountUnit", minAmountUnit);
            List<RecommendAmountInfo.RecommendAmount> recommendAmounts = Lists.newArrayList();
            for (RecommendAmountBo recommendAmountBo : recommendAmountRuleList) {
                Expression expression = AviatorEvaluator.compile(recommendAmountBo.getAmountRule());
                Object amount = expression.execute(params);
                Long recommendAmount;
                if (amount instanceof Integer) {
                    recommendAmount = ((Integer) amount).longValue();
                } else {
                    recommendAmount = (Long) amount;
                }
                if (recommendAmount.intValue() >= minAmount) {
                    RecommendAmountInfo.RecommendAmount recommendAmountDetail = RecommendAmountInfo.RecommendAmount.builder().amount(recommendAmount.intValue()).iconText(recommendAmountBo.getIconText()).build();
                    recommendAmounts.add(recommendAmountDetail);
                }
            }
            List<RecommendAmountInfo.RecommendAmount> sortRecommendAmountList = recommendAmounts.stream().sorted(Comparator.comparing(RecommendAmountInfo.RecommendAmount::getAmount)).collect(Collectors.toList());
            return RecommendAmountInfo.builder().recommendAmountList(sortRecommendAmountList).recommendAmountKey(recommendAmountKey).build();
        } catch (Exception e) {
            log.error("话术构建异常-推荐借款金额", e);
        }
        return null;
    }


    /**
     * 判断业务类型为大额贷时，是否只能单次动支
     *
     * @param uid     用户ID
     * @param bizType 业务类型
     * @return boolean 是否可以多次动支
     */
    private boolean isHugeLoanSingleLend(String uid, String bizType) {
        if (!BusinessTypeEnum.HUGE_LOAN.name().equals(bizType)) {
            return false;
        }
        List<GetLimitResp> listLimits = creditAccountFeignClient.listLimits(uid, Lists.newArrayList(bizType), false);
        if (CollectionUtils.isEmpty(listLimits)) {
            return true;
        }
        return listLimits.stream().anyMatch(getLimitResp -> !LimitTypeEnum.CYCLE.name().equals(getLimitResp.getLimitType()));
    }


    /**
     * 借款金额下方的提示话术
     *
     * @param lendV5Flag       借款5.0标识
     * @param uid              用户ID
     * @param bizType          业务类型
     * @param minAmountUnitStr 最小金额单位
     * @param maxAmountStr     最大金额
     * @param minAmountStr     最小金额
     * @return Map<String, LendTipInfo> 动态话术集合
     */
    public Map<String, LendTipInfo> buildLendTipInfo(Boolean lendV5Flag, String uid, String bizType, String minAmountUnitStr, String maxAmountStr, String minAmountStr) {
        try {
            Map<String, Map<String, LendTipInfo>> lendTipConfig = configs.getLendTipConfig();
            boolean isHugeLoanSingleLend = isHugeLoanSingleLend(uid, bizType);
            Map<String, LendTipInfo> lendTipInfoMap;
            if (isHugeLoanSingleLend) {
                lendTipInfoMap = lendTipConfig.get(HUGE_LOAN_SINGLE_LEND);
            } else if (BizTypeCode.isHbImpRest(bizType)) {
                lendTipInfoMap = lendTipConfig.get(HB_IMPREST_LEND);
            } else {
                lendTipInfoMap = lendTipConfig.get(DEFAULT_KEY);
            }
            if (MapUtils.isNotEmpty(lendTipInfoMap)) {
                for (Map.Entry<String, LendTipInfo> entry : lendTipInfoMap.entrySet()) {
                    LendTipInfo lendTipInfo = entry.getValue();
                    lendTipInfo.setRealTimeTip(lendTipInfo.getRealTimeTip().replace(MIN_AMOUNT_UNIT_KEY, minAmountUnitStr).replace(MAX_AMOUNT_KEY, maxAmountStr).replace(MIN_AMOUNT_KEY, minAmountStr));
                    // 借款5.0不需要弹框提示
                    if (BooleanUtils.isNotTrue(lendV5Flag)) {
                        lendTipInfo.setToastTip(lendTipInfo.getToastTip().replace(MIN_AMOUNT_UNIT_KEY, minAmountUnitStr).replace(MAX_AMOUNT_KEY, maxAmountStr).replace(MIN_AMOUNT_KEY, minAmountStr));
                    }
                    lendTipInfo.setSumbitTip(lendTipInfo.getSumbitTip().replace(MIN_AMOUNT_UNIT_KEY, minAmountUnitStr).replace(MAX_AMOUNT_KEY, maxAmountStr).replace(MIN_AMOUNT_KEY, minAmountStr));
                    lendTipInfo.setBlurTip(lendTipInfo.getBlurTip().replace(MIN_AMOUNT_UNIT_KEY, minAmountUnitStr).replace(MAX_AMOUNT_KEY, maxAmountStr).replace(MIN_AMOUNT_KEY, minAmountStr));
                }
            }
            return lendTipInfoMap;
        } catch (Exception e) {
            log.error("话术构建异常-借款金额下方的提示话术", e);
        }
        return null;
    }

    private Map<String, String> buildLendSubTipInfo(boolean reduceLimit) {
        if (BooleanUtils.isTrue(reduceLimit)) {
            Map<String, String> lendReduceLimitInfo = lendUpgradeConfigs.getLendReduceLimitInfo();
            Map<String, String> result = Maps.newHashMap();
            result.put("reduceLimitMessage", lendReduceLimitInfo.get("reduceLimitMessage"));
            return result;
        }
        return null;
    }

    /**
     * @param assetBank    资金方
     * @param isLightAsset 是否是轻资产
     * @return String 固定话术
     */
    public String getLightAssetFixedTip(String assetBank, boolean isLightAsset, String assetId, String loanLifeToken) {
        try {
            // 非轻资产，或者资方为空（轻资产会有资方，但是CMS没上线前，轻资产资方可能为空），返回null；
            if (!isLightAsset || StringUtils.isBlank(assetBank)) {
                return null;
            }
            if (StringUtil.isNullOrEmpty(assetId) && StringUtil.isNotEmpty(loanLifeToken)) {
                assetId = cacheService.getAssetProductId(loanLifeToken);
            }
            Map<String, String> lightAssetFixedTipMap = configs.getLightAssetFixedTipMap();
            String fixedTipMarkdown = lightAssetFixedTipMap.get(assetBank) != null ? lightAssetFixedTipMap.get(assetBank) : lightAssetFixedTipMap.get(DEFAULT_KEY);
            if (StringUtils.isBlank(fixedTipMarkdown)) {
                return null;
            }
            String bankName;
            if (configs.getBankNameSwitch() == 1) {
                bankName = assetBankConfigService.getDisplayNameToGuest(assetBank, assetId);
            } else {
                bankName = assetBankConfigService.getBankName(assetBank);
            }
            return String.format(fixedTipMarkdown, bankName);
        } catch (Exception e) {
            log.error("话术构建异常-轻资产资金方添加固定话术提示");
        }
        return null;
    }


    /**
     * 获取客户端埋点
     *
     * @param bizType      业务类型
     * @param isLightAsset 是否是轻资产
     * @return trackName 埋点
     */
    public String buildTrackName(String bizType, boolean isLightAsset) {
        Map<String, String> trackNameBizTypeMap = configs.getTrackNameBizType();
        bizType = trackNameBizTypeMap.get(bizType) == null ? "" : trackNameBizTypeMap.get(bizType);
        String assets = isLightAsset ? "轻资产" : "重资产";
        return bizType + "V2" + "_" + assets;
    }

    /**
     * @param accountType 账户类型
     * @param uid         用户ID
     * @param bizType     业务类型
     * @return AssetTypeEnum 资产类型
     */
    public String getCurrentAssetType(String accountType, String uid, String bizType) {
        // REQ-8551 : 灰度打开走调用风控判断轻重资产逻辑，否则走旧逻辑
        if (1 == configs.getJudgeHeavyLightGray()) {
            return getAssetTypeByRisk(accountType);
        }
        return currentAssetType(accountType, uid, bizType);
    }

    public String currentAssetType(String accountType, String uid, String bizType) {
        if (ACCOUNTTYPE_HEAVY.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.HEAVY.name();
        }
        if (ACCOUNTTYPE_LIGHT.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.LIGHT.name();
        }
        List<String> businessTypeList = Lists.newArrayList(bizType);
        if (BizTypeEnum.isCash(bizType)) {
            businessTypeList.add(BusinessTypeEnum.TT_CASH.name());
        }
        if (BizTypeEnum.isBalanceTransfer(bizType)) {
            businessTypeList.add(BusinessTypeEnum.TRAFFIC_TRANSFER.name());
        }
        List<GetLimitResp> limitResps = accountShiftService.limitInfo(uid, businessTypeList);
        if (CollectionUtils.isNotEmpty(limitResps)) {
            Set<String> assetTypeSet = limitResps.stream().map(GetLimitResp::getAssetsType).collect(Collectors.toSet());
            int heavyLimit = limitResps.stream().filter(getLimitResp -> AssetTypeEnum.HEAVY.name().equals(getLimitResp.getAssetsType()))
                    .mapToInt(getLimitResp -> Optional.ofNullable(getLimitResp.getRiskCreditAcl()).orElse(0)).sum();
            if (assetTypeSet.contains(AssetTypeEnum.HEAVY.name())) {
                if (heavyLimit == 0 && assetTypeSet.contains(AssetTypeEnum.LIGHT.name())) {
                    return AssetTypeEnum.LIGHT.name();
                } else {
                    return AssetTypeEnum.HEAVY.name();
                }
            }
            if (assetTypeSet.contains(AssetTypeEnum.LIGHT.name())) {
                return AssetTypeEnum.LIGHT.name();
            }
        }
        return NO_ACCOUNT;
    }

    // REQ-8551 : 当借款链接中未带轻重标识时，调用风控接口去判断轻重
    public String getAssetTypeByRisk(String accountType) {
        if (ACCOUNTTYPE_HEAVY.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.HEAVY.name();
        }
        if (ACCOUNTTYPE_LIGHT.equalsIgnoreCase(accountType)) {
            return AssetTypeEnum.LIGHT.name();
        }
        return NO_ACCOUNT;
    }

    public List<RepayTypeBo> copyRepayTypeBo(List<RepayTypeBoV3> repayTypList) {
        return Optional.ofNullable(repayTypList).map(repayTypeBos ->
                repayTypeBos.stream().map(repayTypeBo -> {
                    RepayTypeBo bo = modelMapper.map(repayTypeBo, RepayTypeBo.class);
                    if (CollectionUtils.isNotEmpty(repayTypeBo.getStageBoV3List())) {
                        List<StageBoV2> boV2s = repayTypeBo.getStageBoV3List().stream().map(stageBo -> modelMapper.map(stageBo, StageBoV2.class)).collect(Collectors.toList());
                        bo.setStageBoV2List(boV2s);
                    }
                    return bo;
                }).collect(Collectors.toList())
        ).orElse(Lists.newArrayList());
    }

    /**
     * 组装返回
     *
     * @param bizType             业务类型
     * @param availableMaxLend    真实可用额度
     * @param minAmountUnit       最小借款单位
     * @param lendType            借款类型
     * @param loanLifeToken       借款生命周期
     * @param useDebitOnly        是否只支持储蓄卡
     * @param maxMinAmount        最大最小金额信息
     * @param lendTipInfoMap      借款金额下方的提示话术
     * @param fixedTipMarkdown    轻资产资金方添加固定话术提示
     * @param noticeInfo          借款公告信息
     * @param recommendAmountInfo 推荐借款金额
     * @param trackName           客户端埋点
     * @param reduceLimitTipMap   借款金额下下方的提示话术
     * @return lendInfo       借款信息
     */
    private TryLendV2Info assembleLendInfo(String bizType, Integer availableMaxLend, Integer minAmountUnit, String lendType,
                                           String loanLifeToken, String assetBank, boolean useDebitOnly, MaxMinAmount maxMinAmount,
                                           Map<String, LendTipInfo> lendTipInfoMap, String fixedTipMarkdown, NoticeInfo noticeInfo,
                                           RecommendAmountInfo recommendAmountInfo, String trackName, Map<String, String> reduceLimitTipMap) {
        Map<String, LendV2PageBo> lendConfig = configs.getLendV2PageConfig();
        LendV2PageBo tryLendBo = lendConfig.get(bizType) != null ? lendConfig.get(bizType) : lendConfig.get(DEFAULT_KEY);
        TryLendV2Info lendInfo = new TryLendV2Info();
        lendInfo.setAvailableMaxLend(availableMaxLend);
        lendInfo.setLendAmountPlaceholder(tryLendBo.getLendAmountPlaceholder());
        lendInfo.setTitle(tryLendBo.getTitle());
        lendInfo.setMinUnit(minAmountUnit);
        lendInfo.setLendType(lendType);
        lendInfo.setLoanLifeToken(loanLifeToken);
        lendInfo.setNeedReroute(false);
        //是否使用储蓄卡借款
        lendInfo.setUseDebitCardLend(lendV2CardService.useDebitOnly(bizType, assetBank));
        lendInfo.setUseDebitCardLend(useDebitOnly);
        lendInfo.setMaxAmount(maxMinAmount.getMaxAmount());
        lendInfo.setMinAmount(maxMinAmount.getMinAmount());
        lendInfo.setLendTipMarkdownMap(lendTipInfoMap);
        lendInfo.setFixedTipMarkdown(fixedTipMarkdown);
        lendInfo.setLendNotice(noticeInfo.getLendNotice());
        lendInfo.setLendNoticeUrl(noticeInfo.getLendNoticeUrl());
        lendInfo.setRecommendAmountInfo(recommendAmountInfo);
        lendInfo.setTrackName(trackName);
        lendInfo.setLendSubTipMarkdown(reduceLimitTipMap);
        return lendInfo;
    }
}
