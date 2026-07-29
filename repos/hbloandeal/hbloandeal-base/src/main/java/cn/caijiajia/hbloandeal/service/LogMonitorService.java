package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.CountDownRecordBo;
import cn.caijiajia.hbloandeal.bo.LogMonitorExceptionBaseBo;
import cn.caijiajia.hbloandeal.bo.LogMonitorTrailSchemeCardMsg;
import cn.caijiajia.hbloandeal.bo.ProtocolSignSprklingResultBo;
import cn.caijiajia.hbloandeal.bo.agreement.AgreementContextParamsBo;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindBo;
import cn.caijiajia.hbloandeal.bo.layout.LendComponentEnum;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSchemeReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSubmitReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSureReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreTryLendReq;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.borrow.v1.LendDecisionRouteService;
import cn.caijiajia.hbloandeal.common.bo.LendRateResp;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponentData;
import cn.caijiajia.hbloandeal.lend.req.ConfirmPreLendReq;
import cn.caijiajia.hbloandeal.lend.req.LendExitReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Resp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.VipLendTrialSchemeReq;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConfirmLendV3Req;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.SecurityLendReq;
import cn.caijiajia.hbloandeal.lend.v3.SecurityPreLendReq;
import cn.caijiajia.hbloandeal.lend.v4.LendT0Req;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv4.LendOperationExceptionRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.LendOperationRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.PreLendOperationExceptionRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.PreLendOperationRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.loanproduct.common.constant.AccountStatusEnum;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.*;
import static cn.caijiajia.hbloandeal.constants.AccountType.ACCOUNT_TYPE_HEAVY;
import static cn.caijiajia.hbloandeal.constants.AccountType.ACCOUNT_TYPE_LIGHT;
import static cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants.FLAG_TIMEOUT;

/**
 * 日志监控服务
 *
 * @author sjh
 * @date 2021/5/14 3:38 PM
 */
@Service
@Slf4j
public class LogMonitorService {

    @Autowired
    private LendDecisionRouteService lendDecisionRouteService;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private CacheService originalCacheService;

    @Autowired
    private Configs configs;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LendOperationExceptionRecordService lendOperationExceptionRecordService;

    @Autowired
    private LendOperationRecordService lendOperationRecordService;

    @Autowired
    private PreLendOperationRecordService preLendOperationRecordService;

    @Autowired
    private PreLendOperationExceptionRecordService preLendOperationExceptionRecordService;

    @Resource(name = "lendV2Executor")
    private ThreadPoolTaskExecutor taskExecutor;

    private static final String TRIAL_SCHEME_CARD_AVAILABLE_MSG = "trial_scheme_card_list_available_msg";

    private static final String UNBIND_CARD_QUERY_DEFAULT_CARD_NULL = "unbind_card_query_default_card_null_msg";

    /**
     * 存在权益hold单订单拦截
     */
    public static final String EQUITY_HOLD_ORDER_INTERCEPT = "equity_hold_order_intercept";

    /**
     * 渠道拦截
     */
    public static final String CHANNEL_INTERCEPT = "channel_intercept";

    /**
     * 组件缺失
     */
    public static  final String COMPONENT_KEY_LACK = "component_key_lack";

    /**
     * 组件重复
     */
    public static  final String COMPONENT_KEY_REPEAT= "component_key_repeat";

    /**
     * 借款响应
     *
     * @param joinPoint
     * @param startTime
     * @param result
     */
    public void lendCost(ProceedingJoinPoint joinPoint, long startTime, Object result) {
        String uid = ParameterThreadLocal.getUid();

        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            String jsonString = JSONObject.toJSONString(arg);
            if (arg.getClass() == TryLendV2Req.class) {
                //借款第一步响应花费
                sendTryLendMsg(jsonString, startTime, uid, result);
                lendOperationRecordService.initRecord(jsonString, startTime, uid, result);
            } else if (arg.getClass() == TrialSchemeV2Req.class) {
                //试算响应花费
                sendTrialSchemeMsg(jsonString, startTime, uid);
                lendOperationRecordService.trialRecord(jsonString, startTime, result);
            } else if (arg.getClass() == PreLendV2Req.class) {
                //借款提交花费
                sendPreLendMsg(jsonString, startTime, uid);
                lendOperationRecordService.submitRecord(jsonString, result);
            } else if (arg.getClass() == VcodeSendV2Req.class) {
                //动码发送花费
                sendVcodeMsg(jsonString, startTime, uid);
                lendOperationRecordService.sendVCodeRecord(jsonString);
            } else if (arg.getClass() == ConfirmLendV2Req.class) {
                //借款确认花费
                sendConfirmLendMsg(jsonString, startTime, uid);
                lendOperationRecordService.confirmRecord(jsonString, result);
            } else if (arg.getClass() == VipLendTrialSchemeReq.class) {
                //会员借款试算花费
                sendVipTrialSchemeMsg(jsonString, startTime, uid);
                lendOperationRecordService.trialRecord(jsonString, startTime, result);
            } else if (arg.getClass() == LendT0Req.class) {
                //借款T0花费
                sendLendT0Msg(jsonString, startTime, uid);
            } else if (arg.getClass() == ConfirmLendV3Req.class) {
                //借款确认（借款4.0）
                lendOperationRecordService.sureRecord(jsonString, result);
            } else if (arg.getClass() == SecurityLendReq.class) {
                //借款反欺诈
                lendOperationRecordService.securityLendRecord(jsonString, result);
            } else if (arg.getClass() == VcodeSendReq.class) {
                //借款发动码1.0
                preLendOperationRecordService.sendVCodeRecord(jsonString);
            } else if (arg.getClass() == PreTryLendReq.class) {
                //预借款第一步
                sendPreLoanConsumingMsg(PRE_LOAN_TRY_LEND_COST, startTime);
                preLendOperationRecordService.initRecord(jsonString, startTime, uid);
            } else if (arg.getClass() == PreSchemeReq.class) {
                //预借款试算
                sendPreLoanConsumingMsg(PRE_LOAN_SCHEME_LEND_COST, startTime);
                preLendOperationRecordService.trialRecord(jsonString, startTime);
            } else if (arg.getClass() == PreSubmitReq.class) {
                //预借款提交
                sendPreLoanConsumingMsg(PRE_LOAN_SUBMIT_LEND_COST, startTime);
                preLendOperationRecordService.submitRecord(jsonString);
            } else if (arg.getClass() == SecurityPreLendReq.class) {
                //预借款反欺诈
                sendPreLoanConsumingMsg(PRE_LOAN_SECURITY_LEND_COST, startTime);
                preLendOperationRecordService.securityLendRecord(jsonString);
            } else if (arg.getClass() == PreSureReq.class) {
                //预借款确认
                sendPreLoanConsumingMsg(PRE_LOAN_SURE_LEND_COST, startTime);
                preLendOperationRecordService.sureRecord(jsonString);
            }
        }
    }

    /**
     * 借款异常
     *
     * @param joinPoint
     */
    public void lendException(ProceedingJoinPoint joinPoint, boolean isVerifySession, String msg, String code, long start) {
        String uid = ParameterThreadLocal.getUid();
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            String jsonString = JSONObject.toJSONString(arg);
            if (arg.getClass() == TryLendV2Req.class) {
                lendOperationExceptionRecordService.initExceptionRecord(jsonString, start, uid, code, msg);
                if (isVerifySession) {
                    verifySessionException(TRY_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款第一步异常
                    sendTryLendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == TrialSchemeV2Req.class) {
                lendOperationExceptionRecordService.trialExceptionRecord(jsonString, start, code, msg);
                if (isVerifySession) {
                    verifySessionException(TRIAL_SCHEME_VERIFY_SESSION_EXCEPTION);
                } else {
                    //试算异常
                    sendTrialSchemeExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == PreLendV2Req.class) {
                lendOperationExceptionRecordService.submitExceptionRecord(jsonString, code, msg);
                if (isVerifySession) {
                    verifySessionException(PRE_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款提交异常
                    sendPreLendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == VcodeSendV2Req.class) {
                lendOperationExceptionRecordService.sendVCodeExceptionRecord(jsonString, code, msg);
                if (isVerifySession) {
                    verifySessionException(VCODE_SEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //动码发送异常
                    sendVcodeExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == ConfirmLendV2Req.class) {
                lendOperationExceptionRecordService.confirmExceptionRecord(jsonString, code, msg);
                if (isVerifySession) {
                    verifySessionException(CONFIRM_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款确认异常
                    sendConfirmLendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == SecurityLendReq.class) {
                lendOperationExceptionRecordService.securityLendExceptionRecord(jsonString, code, msg);
                if (isVerifySession) {
                    verifySessionException(SECURITY_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款安全检查异常
                    sendSecurityLendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == ConfirmLendV3Req.class) {
                lendOperationExceptionRecordService.sureExceptionRecord(jsonString, code, msg);
                if (isVerifySession) {
                    verifySessionException(SURE_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款确认异常
                    sendConfirmV3LendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == SecurityPreLendReq.class) {
                if (isVerifySession) {
                    verifySessionException(PRE_SECURITY_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //预借款安全检查异常
                    sendSecurityPreLendExceptionMsg(jsonString, uid);
                    preLendOperationExceptionRecordService.securityLendExceptionRecord(jsonString, code, msg);
                }
            } else if (arg.getClass() == ConfirmPreLendReq.class) {
                if (isVerifySession) {
                    verifySessionException(PRE_SURE_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //预借款确认异常
                    sendConfirmV3PreLendExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == LendExitReq.class) {
                if (isVerifySession) {
                    verifySessionException(HBLOANDEAL_LEND_EXIT_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款退出异常
                    sendLendExitExceptionMsg();
                }
            } else if (arg.getClass() == VipLendTrialSchemeReq.class) {
                if (isVerifySession) {
                    verifySessionException(VIP_TRIAL_SCHEME_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款会员试算异常
                    sendVipTrialSchemeExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == LendT0Req.class) {
                if (isVerifySession) {
                    verifySessionException(T0_LEND_VERIFY_SESSION_EXCEPTION);
                } else {
                    //借款T0异常
                    sendT0ExceptionMsg(jsonString, uid);
                }
            } else if (arg.getClass() == VcodeSendReq.class) {
                //借款发动码1.0
                preLendOperationExceptionRecordService.sendVCodeExceptionRecord(jsonString, code, msg);
            } else if (arg.getClass() == PreTryLendReq.class) {
                //预借款第一步
                metricsLogJson(PRE_LOAN_TRY_LEND_TIMES_EXCEPTION);
                preLendOperationExceptionRecordService.initExceptionRecord(jsonString, start, uid, code, msg);
            } else if (arg.getClass() == PreSchemeReq.class) {
                //预借款试算
                metricsLogJson(PRE_LOAN_SCHEME_LEND_TIMES_EXCEPTION);
                preLendOperationExceptionRecordService.trialExceptionRecord(jsonString, start, code, msg);
            } else if (arg.getClass() == PreSubmitReq.class) {
                //预借款提交
                metricsLogJson(PRE_LOAN_SUBMIT_LEND_TIMES_EXCEPTION);
                preLendOperationExceptionRecordService.submitExceptionRecord(jsonString, code, msg);
            } else if (arg.getClass() == PreSureReq.class) {
                //预借款确认
                metricsLogJson(PRE_LOAN_SURE_LEND_TIMES_EXCEPTION);
                preLendOperationExceptionRecordService.sureExceptionRecord(jsonString, code, msg);
            }
        }
    }

    /**
     * 借款流程-校验 session 异常
     *
     * @param exceptionType
     */
    public void verifySessionException(String exceptionType) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(exceptionType, jsonMap);
    }


    /**
     * 是否属于 session 异常
     */
    public boolean isVerifySessionException(Exception e) {
        if (e instanceof HttpClientException) {
            if (((HttpClientException) e).getErrorResponse() != null) {
                //有错误响应的异常
                ErrorResponse errorResponse = ((HttpClientException) e).getErrorResponse();
                if (1006 == errorResponse.getCode()) {
                    return true;
                }
            }
        }
        return false;
    }


    private void sendSecurityLendExceptionMsg(String jsonString, String uid) {
        SecurityLendReq securityLendReq = JSONObject.parseObject(jsonString, SecurityLendReq.class);
        String loanLifeToken = securityLendReq.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            securityLendHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            securityLendLightException();
        }
    }

    private void sendConfirmV3LendExceptionMsg(String jsonString, String uid) {
        ConfirmLendV3Req confirmLendV3Req = JSONObject.parseObject(jsonString, ConfirmLendV3Req.class);
        String loanLifeToken = confirmLendV3Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            confirmV3LendHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            confirmV3LendLightException();
        }
    }

    //预借款-安全检查
    private void sendSecurityPreLendExceptionMsg(String jsonString, String uid) {
        SecurityPreLendReq securityPreLendReq = JSONObject.parseObject(jsonString, SecurityPreLendReq.class);
        if (LendTypeEnum.PRELOAN.name().equals(securityPreLendReq.getLendType())) {
            log.info("预借款-安全检查接口异常:uid-{}", uid);
            securityPreLendHeavyException();
        }
    }

    //预借款-借款确认
    private void sendConfirmV3PreLendExceptionMsg(String jsonString, String uid) {
        ConfirmPreLendReq confirmPreLendReq = JSONObject.parseObject(jsonString, ConfirmPreLendReq.class);
        if (LendTypeEnum.PRELOAN.name().equals(confirmPreLendReq.getLendType())) {
            log.info("预借款-借款确认接口异常:uid-{}", uid);
            confirmV3PreLendHeavyException();
        }
    }

    //借款退出
    private void sendLendExitExceptionMsg() {
        lendExitException();
    }

    private void sendVipTrialSchemeExceptionMsg(String jsonString, String uid) {
        VipLendTrialSchemeReq trialSchemeV2Req = JSONObject.parseObject(jsonString, VipLendTrialSchemeReq.class);
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            vipTrialSchemeHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            vipTrialSchemeLightException();
        }
    }

    private void sendT0ExceptionMsg(String jsonString, String uid) {
        LendT0Req lendT0Req = JSON.parseObject(jsonString, LendT0Req.class);
        String accountType;
        if (StringUtils.isNotEmpty(lendT0Req.getAccountType())) {
            accountType = lendT0Req.getAccountType();
        } else {
            accountType = cacheService.queryLendToAccountType(uid);
        }
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            lendT0HeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            lendT0LightException();
        }
    }

    private void sendVcodeMsg(String jsonString, long startTime, String uid) {
        VcodeSendV2Req vcodeSendV2Req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
        String loanLifeToken = vcodeSendV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            vcodeSendHeavyCost(startTime, lendApiCostConfig);
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            vcodeSendLightCost(startTime, lendApiCostConfig);
        }
    }

    private void sendConfirmLendMsg(String jsonString, long startTime, String uid) {
        //第四步借款提交会多次调用，在清楚缓存前做了业务类型缓存
        String accountType = cacheService.getConfirmLendCacheAccountType(uid);
        if (StringUtils.isEmpty(accountType)) {
            ConfirmLendV2Req confirmLendV2Req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
            String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
            if (originalCacheService.get(loanLifeToken) == null) {
                return;
            }
            accountType = getAccountType(loanLifeToken, uid);
        }
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            confirmLendHeavyCost(startTime, lendApiCostConfig);
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            confirmLendLightCost(startTime, lendApiCostConfig);
        }
    }

    private void sendConfirmLendExceptionMsg(String jsonString, String uid) {
        ConfirmLendV2Req confirmLendV2Req = JSONObject.parseObject(jsonString, ConfirmLendV2Req.class);
        String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            confirmLendHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            confirmLendLightException();
        }
    }

    private void sendVcodeExceptionMsg(String jsonString, String uid) {
        VcodeSendV2Req vcodeSendV2Req = JSONObject.parseObject(jsonString, VcodeSendV2Req.class);
        String loanLifeToken = vcodeSendV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            vcodeSendHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            vcodeSendLightException();
        }
    }

    private void sendPreLendExceptionMsg(String jsonString, String uid) {
        PreLendV2Req preLendV2Req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            preLendHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            preLendLightException();
        }
    }

    private void sendPreLendMsg(String jsonString, long startTime, String uid) {
        PreLendV2Req preLendV2Req = JSONObject.parseObject(jsonString, PreLendV2Req.class);
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            preLendHeavyCost(startTime, lendApiCostConfig);
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            preLendLightCost(startTime, lendApiCostConfig);
        }
        lendV4Time(preLendV2Req.getScene(), preLendV2Req.getLoanLifeToken(), accountType, PRE_LEND, startTime);
    }

    private void sendTrialSchemeExceptionMsg(String jsonString, String uid) {
        TrialSchemeV2Req trialSchemeV2Req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            trialSchemeHeavyException();
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            trialSchemeLightException();
        }
    }

    private void sendTrialSchemeMsg(String jsonString, long startTime, String uid) {
        TrialSchemeV2Req trialSchemeV2Req = JSONObject.parseObject(jsonString, TrialSchemeV2Req.class);
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            trialSchemeHeavyCost(startTime, lendApiCostConfig, loanLifeToken);
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            trialSchemeLightCost(startTime, lendApiCostConfig);
        }
        //借款4.0耗时
        lendV4Time(trialSchemeV2Req.getScene(), trialSchemeV2Req.getLoanLifeToken(), accountType, TRIAL_SCHEME, startTime);
        //组件化灰度内外耗时
        layoutComponentTime(startTime);
    }

    private void sendVipTrialSchemeMsg(String jsonString, long startTime, String uid) {
        VipLendTrialSchemeReq vipLendTrialSchemeReq = JSONObject.parseObject(jsonString, VipLendTrialSchemeReq.class);
        String loanLifeToken = vipLendTrialSchemeReq.getLoanLifeToken();
        String accountType = getAccountType(loanLifeToken, uid);
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            vipTrialSchemeHeavyCost(startTime, lendApiCostConfig);
        } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            vipTrialSchemeLightCost(startTime, lendApiCostConfig);
        }
    }

    private void sendLendT0Msg(String jsonString, long startTime, String uid) {
        LendT0Req lendT0Req = JSONObject.parseObject(jsonString, LendT0Req.class);
        String accountType;
        if (StringUtils.isNotEmpty(lendT0Req.getAccountType())) {
            accountType = lendT0Req.getAccountType();
        } else {
            accountType = cacheService.queryLendToAccountType(uid);
        }
        lendT0Time(startTime, accountType);
    }


    private void sendTryLendExceptionMsg(String jsonString, String uid) {
        TryLendV2Req tryLendV2Req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
        String accountType = tryLendV2Req.getAccountType();

        if (accountType != null) {
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                tryLendHeavyException();
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                tryLendLightException();
            }
        } else {
            accountType = getAccountTypeException(uid);
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                tryLendHeavyException();
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                tryLendLightException();
            }
        }
    }


    private void sendTryLendMsg(String jsonString, long startTime, String uid, Object result) {
        TryLendV2Req tryLendV2Req = JSONObject.parseObject(jsonString, TryLendV2Req.class);
        String accountType = tryLendV2Req.getAccountType();
        String lendConvertToken = tryLendV2Req.getLendConvertToken();
        //LEND_FIRST_STEP日志耗时记录
        dealTryLendTime(tryLendV2Req, startTime, uid);
        Map<String, String> lendApiCostConfig = configs.getLendApiCostConfig();
        if (accountType != null) {
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                tryLendHeavy(startTime, lendApiCostConfig);
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                tryLendLight(startTime, lendApiCostConfig, lendConvertToken);
            }
        } else {
            //借款第一步被风险阻断时返回值tryLendV2Resp中是没有lendInfo数据的
            accountType = cacheService.getTryLendCacheAccountType(uid);
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                tryLendHeavy(startTime, lendApiCostConfig);
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                tryLendLight(startTime, lendApiCostConfig, lendConvertToken);
            }
        }
        lendV4Time(tryLendV2Req.getScene(), tryLendV2Req.getLoanLifeToken(), accountType, TRY_LEND, startTime);
    }


    private void dealTryLendTime(TryLendV2Req req, long startTime, String uid) {
        Map<String, Object> result = Maps.newHashMap();
        result.put("uid", req.getUid());
        result.put("traceId", MDC.get("traceId"));
        result.put("loanLifeToken", StringUtil.isNullOrEmpty(req.getLoanLifeToken()) ? "0000" : req.getLoanLifeToken());
        String accountType = req.getAccountType();
        if (StringUtil.isNotEmpty(accountType)) {
            if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                accountType = "L";
            } else if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                accountType = "H";
            } else {
                //do nothing
            }
        }
        result.put("assetType", accountType);
        String lendMatchTime = cacheService.queryLendMatchTimeConsuming(ParameterThreadLocal.getRequestId());
        if (StringUtil.isNotEmpty(lendMatchTime)) {
            result.put("lendMatchInterval", Integer.valueOf(lendMatchTime));
        }
        String lendFeatureHubTime = cacheService.queryLendFeatureHubTimeConsuming(ParameterThreadLocal.getRequestId());
        if (StringUtil.isNotEmpty(lendFeatureHubTime)) {
            result.put("lendFeatureHubInterval", Integer.valueOf(lendFeatureHubTime));
        }
        result.put("tryLendInterval", System.currentTimeMillis() - startTime);
        log.info("LEND_FIRST_STEP日志耗时记录:{}", JSON.toJSONString(result));
        MetricsLogger.logJson(LEND_FIRST_STEP_HBLOANDEAL, result);
    }


    /**
     * 获取账户类型
     *
     * @param loanLifeToken
     * @param uid
     * @return
     */
    public String getAccountType(String loanLifeToken, String uid) {
        String accountType = cacheService.getAccountType(loanLifeToken);
        if (StringUtil.isNotEmpty(accountType)) {
            return accountType;
        }

        AccountStatusEnum accountStatusEnum = lendDecisionRouteService.judgeHeavyOrLight(uid);

        if (accountStatusEnum.equals(AccountStatusEnum.HEAVY_ASSET)) {
            accountType = ACCOUNT_TYPE_HEAVY;
        } else if (accountStatusEnum.equals(AccountStatusEnum.LIGHT_ASSET)) {
            accountType = ACCOUNT_TYPE_LIGHT;
        }

        return accountType;
    }

    /**
     * 接口异常时
     * 获取账户类型
     *
     * @param uid
     * @return
     */
    public String getAccountTypeException(String uid) {
        String accountType = null;
        AccountStatusEnum accountStatusEnum = lendDecisionRouteService.judgeHeavyOrLight(uid);

        if (accountStatusEnum.equals(AccountStatusEnum.HEAVY_ASSET)) {
            accountType = ACCOUNT_TYPE_HEAVY;
        } else if (accountStatusEnum.equals(AccountStatusEnum.LIGHT_ASSET)) {
            accountType = ACCOUNT_TYPE_LIGHT;
        }

        return accountType;
    }


    private void tryLendHeavy(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("tryLendHeavy"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRY_LEND_HEAVY_COST, jsonMap);
        }
    }

    private void tryLendLight(Long startTime, Map<String, String> config, String lendConvertToken) {
        Long threshold = Long.valueOf(config.get("tryLendLight"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRY_LEND_LIGHT_COST, jsonMap);
        }
        //根据重转轻标识获取上次试算的耗时
        if (StringUtil.isNotEmpty(lendConvertToken)) {
            String trialTime = cacheService.queryHeavyToLightTrialTime(lendConvertToken);
            if (StringUtil.isNotEmpty(trialTime)) {
                long trialTimeCost = Long.valueOf(trialTime);
                long tryLendCost = System.currentTimeMillis() - startTime;
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("cost", trialTimeCost + tryLendCost);
                MetricsLogger.logJson(HEAVY_TO_LIGHT_TRIAL_AND_TRY_COST, jsonMap);
            }
        }
    }

    private void tryLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(TRY_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void tryLendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(TRY_LEND_LIGHT_EXCEPTION, jsonMap);
    }

    private void trialSchemeHeavyCost(Long startTime, Map<String, String> config, String loanLifeToken) {
        Long threshold = Long.valueOf(config.get("trialSchemeHeavyCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRIAL_SCHEME_HEAVY_COST, jsonMap);
        }
        //新加耗时拆分
        sendLendSchemeDisassembleTime(System.currentTimeMillis() - startTime, TRIAL_SCHEME_HEAVY_DISASSEMBLE_COST);
        //缓存重转轻流程耗时
        heavyToLightTrialSchemeThreshold(System.currentTimeMillis() - startTime, loanLifeToken);
    }

    private void sendLendSchemeDisassembleTime(long time, String type) {
        //新加耗时拆分
        Map<String, Object> allCost = new HashMap<>();
        allCost.put("totalTime", time);
        String lendCouponTime = cacheService.queryLendSchemeCouponTimeConsuming(ParameterThreadLocal.getRequestId());
        String lendRouteTime = cacheService.queryLendSchemeRouteTimeConsuming(ParameterThreadLocal.getRequestId());
        String lendSchemeTime = cacheService.queryLendSchemeSchemeTimeConsuming(ParameterThreadLocal.getRequestId());
        String lendInsureTime = cacheService.queryLendSchemeInsureTimeConsuming(ParameterThreadLocal.getRequestId());

        if (StringUtil.isNotEmpty(lendCouponTime)) {
            allCost.put("lendCouponTime", Integer.valueOf(lendCouponTime));
        }
        if (StringUtil.isNotEmpty(lendRouteTime)) {
            allCost.put("lendRouteTime", lendRouteTime);
        }
        if (StringUtil.isNotEmpty(lendSchemeTime)) {
            allCost.put("lendSchemeTime", lendSchemeTime);
        }
        if (StringUtil.isNotEmpty(lendInsureTime)) {
            allCost.put("lendInsureTime", lendInsureTime);
        }
        MetricsLogger.logJson(type, allCost);
    }

    private void trialSchemeLightCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("trialSchemeLightCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRIAL_SCHEME_LIGHT_COST, jsonMap);
        }
        //新加耗时拆分
        sendLendSchemeDisassembleTime(System.currentTimeMillis() - startTime, TRIAL_SCHEME_LIGHT_DISASSEMBLE_COST);
    }

    private void vipTrialSchemeHeavyCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("vipTrialSchemeHeavyCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRIAL_SCHEME_HEAVY_VIP_COST, jsonMap);
        }
    }

    private void vipTrialSchemeLightCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("vipTrialSchemeLightCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(TRIAL_SCHEME_LIGHT_VIP_COST, jsonMap);
        }
    }

    private void trialSchemeHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(TRIAL_SCHEME_HEAVY_EXCEPTION, jsonMap);
    }

    private void trialSchemeLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(TRIAL_SCHEME_LIGHT_EXCEPTION, jsonMap);
    }

    private void vipTrialSchemeHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(VIP_TRIAL_SCHEME_HEAVY_EXCEPTION, jsonMap);
    }

    private void vipTrialSchemeLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(VIP_TRIAL_SCHEME_LIGHT_EXCEPTION, jsonMap);
    }


    private void preLendHeavyCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("preLendHeavyCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(PRE_LEND_HEAVY_COST, jsonMap);
        }
    }

    private void preLendLightCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("preLendLightCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(PRE_LEND_LIGHT_COST, jsonMap);
        }
    }

    private void preLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(PRE_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void preLendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(PRE_LEND_LIGHT_EXCEPTION, jsonMap);
    }

    private void vcodeSendHeavyCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("vcodeSendHeavyCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(VCODE_SEND_HEAVY_COST, jsonMap);
        }
    }

    private void vcodeSendLightCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("vcodeSendLightCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(VCODE_SEND_LIGHT_COST, jsonMap);
        }
    }

    private void vcodeSendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(VCODE_SEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void vcodeSendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(VCODE_SEND_LIGHT_EXCEPTION, jsonMap);
    }

    private void confirmLendHeavyCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("confirmLendHeavyCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(CONFIRM_LEND_HEAVY_COST, jsonMap);
        }
    }

    private void confirmLendLightCost(Long startTime, Map<String, String> config) {
        Long threshold = Long.valueOf(config.get("confirmLendLightCost"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(CONFIRM_LEND_LIGHT_COST, jsonMap);
        }
    }

    private void confirmLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(CONFIRM_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void confirmLendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(CONFIRM_LEND_LIGHT_EXCEPTION, jsonMap);
    }

    private void securityLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(SECURITY_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void securityLendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(SECURITY_LEND_LIGHT_EXCEPTION, jsonMap);
    }

    private void confirmV3LendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(CONFIRM_LEND_V3_HEAVY_EXCEPTION, jsonMap);
    }

    private void confirmV3LendLightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(CONFIRM_LEND_V3_LIGHT_EXCEPTION, jsonMap);
    }

    private void securityPreLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(SECURITY_PRE_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void confirmV3PreLendHeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(CONFIRM_PRE_LEND_V3_HEAVY_EXCEPTION, jsonMap);
    }

    private void lendExitException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(HBLOANDEAL_LEND_EXIT_EXCEPTION, jsonMap);
    }

    public void metricsLogJson(String bizKey) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put(CommonConstants.TIMES, 1);
        MetricsLogger.logJson(bizKey, jsonMap);
    }

    /**
     * 构建接口基础的返回异常
     */
    public Object initExceptionMsg(Exception ex, String result, LogMonitorExceptionBaseBo logDom) {
        if (ex != null) {
            if (ex instanceof CjjException) {
                CjjException cjjEx = (CjjException) ex;
                logDom.setRespCode(String.valueOf(cjjEx.getCode()));
                logDom.setRespMsg(cjjEx.getMessage());
                logDom.setDevMsg(cjjEx.getDeveloperMessage());
            } else if (ex instanceof HttpClientException && ((HttpClientException) ex).getErrorResponse() != null) {
                ErrorResponse errorResponse = ((HttpClientException) ex).getErrorResponse();
                logDom.setRespCode(String.valueOf(errorResponse.getCode()));
                logDom.setRespMsg(errorResponse.getMessage());
                logDom.setDevMsg(errorResponse.getDeveloperMessage());
            } else {
                boolean isTimeOut = org.apache.commons.lang.StringUtils.contains(ex.getMessage(), FLAG_TIMEOUT);
                logDom.setRespCode(isTimeOut ? "timeout_http" : ex.getClass().getSimpleName());
                logDom.setRespMsg(isTimeOut ? "外部服务调用超时" : "外部服务调用失败");
                logDom.setDevMsg(isTimeOut ? FLAG_TIMEOUT : ex.getMessage());
            }
        } else if (result != null && canParseJSONObject(result)) {
            JSONObject jo = JSON.parseObject(JSON.toJSONString(result));
            String respCode = extractValue(jo, "code", "respCode", "hbCode");
            String respMsg = extractValue(jo, "msg", "message", "respMsg", "desc");
            String devMsg = extractValue(jo, "devMsg", "developerMessage", "developerMsg", "devMessage");

            logDom.setRespCode(TradeUtils.nvl(respCode, LogMonitorConstants.NULL_VALUE));
            logDom.setRespMsg(TradeUtils.nvl(respMsg, LogMonitorConstants.NULL_VALUE));
            logDom.setDevMsg(TradeUtils.nvl(devMsg, LogMonitorConstants.NULL_VALUE));
        } else {
            logDom.setRespCode(LogMonitorConstants.NULL_VALUE);
            logDom.setRespMsg(LogMonitorConstants.NULL_VALUE);
            logDom.setDevMsg(LogMonitorConstants.NULL_VALUE);
        }
        return logDom;
    }

    private String extractValue(JSONObject jo, String... extractKeys) {
        if (jo == null || extractKeys == null || extractKeys.length == 0) {
            return null;
        }
        for (String extractKey : extractKeys) {
            String value = jo.getString(extractKey);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private boolean canParseJSONObject(Object result) {
        if (result == null) {
            return false;
        }
        return (JSON.parse(JSON.toJSONString(result)) instanceof JSONObject);
    }

    public void countDownExposure(String uid, String clickBehavior) {
        CountDownRecordBo cacheCountDownRecordBo = cacheService.getCacheCountDownRecordBo(uid);
        if (cacheCountDownRecordBo == null) {
            return;
        }
        cacheCountDownRecordBo.setClickbehavior(clickBehavior);
        MetricsLogger.logJson(COUNT_DOWN_EXPOSURE, cacheCountDownRecordBo);
        cacheService.deleteCacheCountDownRecordBo(uid);
    }


    private void lendT0Time(long startTime, String accountType) {
        try {
            //获取总耗时
            Long threshold = System.currentTimeMillis() - startTime;
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                lendV4Threshold(threshold, T0_LEND_V4_HEAVY_COST);
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                lendV4Threshold(threshold, T0_LEND_V4_LIGHT_COST);
            }
        } catch (Exception e) {
            log.info("借款T0耗时监控异常");
        }
    }

    private void lendV4Time(LendSchemeSceneEnum scene, String loanLifeToken, String accountType, String service, Long startTime) {
        try {
            //4.0灰度
            if (BooleanUtils.isFalse(tryLendV4Manage.hitLendV4Gray(loanLifeToken, accountType, scene))) {
                return;
            }
            //获取总耗时
            Long threshold = System.currentTimeMillis() - startTime;
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                if (TRY_LEND.equals(service)) {
                    lendV4Threshold(threshold, TRY_LEND_V4_HEAVY_COST);
                    return;
                }

                if (TRIAL_SCHEME.equals(service)) {
                    lendV4Threshold(threshold, TRIAL_SCHEME_V4_HEAVY_COST);
                    return;
                }

                if (PRE_LEND.equals(service)) {
                    lendV4Threshold(threshold, PRE_LEND_V4_HEAVY_COST);
                    return;
                }

                if (SURE_LEND.equals(service)) {
                    lendV4Threshold(threshold, SURE_LEND_V4_HEAVY_COST);
                }
            } else if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                if (TRY_LEND.equals(service)) {
                    lendV4Threshold(threshold, TRY_LEND_V4_LIGHT_COST);
                    return;
                }

                if (TRIAL_SCHEME.equals(service)) {
                    lendV4Threshold(threshold, TRIAL_SCHEME_V4_LIGHT_COST);
                    return;
                }

                if (PRE_LEND.equals(service)) {
                    lendV4Threshold(threshold, PRE_LEND_V4_LIGHT_COST);
                    return;
                }

                if (SURE_LEND.equals(service)) {
                    lendV4Threshold(threshold, SURE_LEND_V4_LIGHT_COST);
                }
            }
        } catch (Exception e) {
            log.info("借款4.0耗时监控异常");
        }
    }

    private void lendV4Threshold(Long threshold, String logKey) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("cost", threshold);
        MetricsLogger.logJson(logKey, jsonMap);
    }

    private void heavyToLightTrialSchemeThreshold(Long threshold, String loanLifeToken) {
        //根据loanLifeToken 获取重转轻唯一标识
        String token = cacheService.queryHeavyToLightToken(loanLifeToken);
        if (StringUtil.isNullOrEmpty(token)) {
            return;
        }
        //根据重转轻唯一标识缓存当前试算耗时
        cacheService.cacheHeavyToLightTrialTime(token, threshold);
    }

    private void lendT0HeavyException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(T0_LEND_HEAVY_EXCEPTION, jsonMap);
    }

    private void lendT0LightException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(T0_LEND_LIGHT_EXCEPTION, jsonMap);
    }

    //轻资产后置贷中补件阻断告警
    public void preLendLightSupplementException(String riskBlockType, String loanLifeToken) {
        try {
            String accountType = cacheService.getAccountType(loanLifeToken);
            if (StringUtil.isNullOrEmpty(accountType)) {
                return;
            }
            if (ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                return;
            }
            if (LendRiskBlockType.BLOCK.name().equals(riskBlockType)) {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("times", 1);
                MetricsLogger.logJson(PRE_LEND_LIGHT_SUPPLEMENT_EXCEPTION, jsonMap);
            }
        } catch (Exception e) {
            log.info("构建轻资产后置贷中补件阻断告警失败");
        }
    }

    //剔除灵活还款后，存在全部不可用的还款方式则告警
    public void noEnableRepayWayException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(NO_ENABLE_REPAY_WAY_EXCEPTION, jsonMap);
    }

    /**
     * 打印重签约结果
     *
     * @param resignHandleContext
     * @param currentChannelStr
     * @param strategyExecuteTimes
     */
    public void parseResignResult(ResignHandleContext resignHandleContext, String currentChannelStr, Integer strategyExecuteTimes) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            ResignEntryHandleReq resignEntryHandleReq = new ResignEntryHandleReq();
            jsonMap.put("uid", resignEntryHandleReq.getUid());
            jsonMap.put("scene", resignEntryHandleReq.getScene());
            jsonMap.put("currentChannelStr", currentChannelStr);
            jsonMap.put("strategyExecuteTimes", strategyExecuteTimes);
            MetricsLogger.logJson(RESIGN_RESULT, jsonMap);
        } catch (Exception e) {
            log.error(" 打印重签约结果异常:{},{},{}", JSON.toJSONString(resignHandleContext), currentChannelStr, strategyExecuteTimes, e);
        }
    }

    /**
     * 上传借款凭证失败
     */
    public void uploadEvidenceFailException() {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(UPLOAD_EVIDENCE_FAIL_EXCEPTION, jsonMap);
    }

    /**
     * 卡过滤策略执行异常
     *
     * @param uid
     * @param errMsg
     * @param cardList
     */
    public void logCardFilterSparklingErr(String uid, String errMsg, List<CardInfoResp.CardInfo> cardList) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("uid", uid);
        jsonMap.put("errMsg", errMsg);
        jsonMap.put("cardList", cardList);
        MetricsLogger.logJson(CARD_FILTER_ERR, jsonMap);
    }

    /**
     * 组件化灰度内外耗时监控
     *
     * @param startTime 起始时间
     */
    private void layoutComponentTime(Long startTime) {
        try {
            boolean isLayout = cacheService.queryLayoutType(ParameterThreadLocal.getRequestId());
            //获取总耗时
            Long threshold = System.currentTimeMillis() - startTime;
            if (BooleanUtils.isTrue(isLayout)) {
                lendV4Threshold(threshold, TRIAL_SCHEME_COMPONENT_COST);
            } else {
                lendV4Threshold(threshold, TRIAL_SCHEME_NO_COMPONENT_COST);
            }
        } catch (Exception e) {
            log.info("组件化灰度内外耗时监控异常");
        }
    }

    /**
     * 产品协议签约策略执行结果
     *
     * @param uid
     * @param protocolSignSprklingResultBo
     */
    public void logProductSignSparklingResult(String uid, ProtocolSignSprklingResultBo protocolSignSprklingResultBo) {
        try {
            if (Objects.isNull(protocolSignSprklingResultBo)) {
                return;
            }
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("uid", uid);
            jsonMap.put("needSign", protocolSignSprklingResultBo.getNeedSign());
            jsonMap.put("mustNeedVCode", protocolSignSprklingResultBo.getMustNeedVCode());
            MetricsLogger.logJson(PRODUCT_SIGN_SPARKLING_RESULT, jsonMap);
        } catch (Exception e) {
            log.info("logProductSignSparklingResult error:uid:{},result:{}", uid, JSON.toJSONString(protocolSignSprklingResultBo));
        }
    }

    // 预借款耗时监控
    private void sendPreLoanConsumingMsg(String logKey, long startTime) {
        long cost = System.currentTimeMillis() - startTime;
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("cost", cost);
        MetricsLogger.logJson(logKey, jsonMap);
    }

    /**
     * 卡是否可用对客信息埋点 抽数到dp 数据分析用
     *
     * @param lendCardList
     * @param repayCardList
     * @param loanLifeToken
     * @param lendScene
     */
    public void trialSchemeCardListAvailableMsg(List<CardInfoResp.CardInfo> lendCardList, List<CardInfoResp.CardInfo> repayCardList, String loanLifeToken, String lendScene) {
        try {
            String uid = ParameterThreadLocal.getUid();
            taskExecutor.execute(() -> {
                // 获取当前业务场景
                String scene = getTrailSchemeCardLogScene(loanLifeToken, lendScene);

                // 打印logmonitor
                if (CollectionUtils.isNotEmpty(repayCardList)) {
                    repayCardList.forEach(cardInfo -> {
                        if (!cardInfo.getAvailable()) {
                            String tips = cardInfo.getCardAvailableTips();
                            if (cardInfo.getRetryAuthAble()) {
                                tips = "重新认证";
                            }
                            LogMonitorTrailSchemeCardMsg logMonitorTrailSchemeCardMsg =
                                    LogMonitorTrailSchemeCardMsg.builder()
                                            .uid(uid)
                                            .cardId(cardInfo.getCardId())
                                            .tips(tips)
                                            .scene(scene)
                                            .createdAt(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"))
                                            .cardUseType("还款卡")
                                            .loanLifeToken(loanLifeToken)
                                            .disableCode("")
                                            .build();
                            MetricsLogger.logJson(TRIAL_SCHEME_CARD_AVAILABLE_MSG, logMonitorTrailSchemeCardMsg);
                        }
                    });
                }
                if (CollectionUtils.isNotEmpty(lendCardList)) {
                    lendCardList.forEach(cardInfo -> {
                        if (!cardInfo.getAvailable()) {
                            String tips = cardInfo.getCardAvailableTips();
                            if (cardInfo.getRetryAuthAble()) {
                                tips = "重新认证";
                            }
                            LogMonitorTrailSchemeCardMsg logMonitorTrailSchemeCardMsg =
                                    LogMonitorTrailSchemeCardMsg.builder()
                                            .uid(uid)
                                            .cardId(cardInfo.getCardId())
                                            .tips(tips)
                                            .scene(scene)
                                            .createdAt(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"))
                                            .cardUseType("借款卡")
                                            .loanLifeToken(loanLifeToken)
                                            .disableCode("")
                                            .build();
                            MetricsLogger.logJson(TRIAL_SCHEME_CARD_AVAILABLE_MSG, logMonitorTrailSchemeCardMsg);
                        }
                    });
                }
            });
        } catch (Exception e) {
            log.warn("卡是否可用对客信息埋点信息处理异常，{}", loanLifeToken, e);
        }
    }

    /**
     * 获取当前业务场景
     *
     * @param loanLifeToken
     * @param lendScene
     * @return
     */
    private String getTrailSchemeCardLogScene(String loanLifeToken, String lendScene) {
        String scene = "借款";
        if (StringUtils.isNotBlank(lendScene) && LendTypeEnum.LOAN.name().equals(lendScene)) {
            // 获取当前轻重
            String accountType = cacheService.getAccountType(loanLifeToken);
            if (ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                scene = "轻资产借款";
            } else {
                scene = "重资产借款";
            }
        } else if (LendTypeEnum.PRELOAN.name().equals(lendScene)) {
            scene = "预借款";
        }
        return scene;
    }

    /**
     * 解绑卡片查询默认卡片为空打印logmonitor做告警
     *
     * @param cardUnBindBo 包含解绑信息的卡片对象，例如用户ID和卡片ID。
     * @param bank         包含银行资产信息的对象，例如资产ID和银行信息。
     *                     该方法不返回任何内容。
     */
    public void unbindCardQueryDefaultCardNull(CardUnBindBo cardUnBindBo, BankAssetBo bank) {
        try {
            // 如果传入的解绑卡片对象为null，则直接返回，不进行任何操作
            if (Objects.isNull(cardUnBindBo)) {
                return;
            }
            // 创建一个HashMap用于存储要记录的日志信息
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("uid", cardUnBindBo.getUid());
            jsonMap.put("cardId", cardUnBindBo.getCardId());
            jsonMap.put("assetId", bank.getAssetId());
            jsonMap.put("assetBank", bank.getBank());
            // 打印logmonitor
            MetricsLogger.logJson(UNBIND_CARD_QUERY_DEFAULT_CARD_NULL, jsonMap);
        } catch (Exception e) {
            log.info("unbindCardQueryDefaultCardNull error:uid:{},result:{}", cardUnBindBo.getUid(), JSON.toJSONString(cardUnBindBo));
        }
    }


    /**
     * 发送借款试算组件日志
     *
     * @param req               借款参数
     * @param trialSchemeV2Resp 借款试算返回
     * @param components        组件列表
     *                          该方法不返回任何内容。
     */
    public void sendTrialSchemeComponentLog(TrialSchemeV2Req req, TrialSchemeV2Resp trialSchemeV2Resp, List<LendLayoutComponent> components) {
        try {
            // 固定区借款金额-处理
            JSONObject lendInfo = null;
            LendLayoutComponent component = components.stream()
                    .filter(x -> LendComponentEnum.LEND_COUPON_MARKET.name().equals(x.getComponentKey()))
                    .findFirst().orElse(null);
            if (null != component && null != component.getComponentBo()) {
                lendInfo = JSON.parseObject(JSON.toJSONString(component.getComponentBo()));
            }

            // 获取轻重类型
            String accountType = trialSchemeV2Resp.getAccountType();

            // 循环处理
            for (LendLayoutComponent lendLayoutComponent : components) {
                String componentKey = lendLayoutComponent.getComponentKey();
                // 固定区借款金额-处理
                if (LendComponentEnum.LEND_AMOUNT.name().equals(componentKey)) {
                    Map<String, Object> result = Maps.newHashMap();
                    result.put("lendAmount", req.getLendAmount());
                    result.put("maxAmount", lendInfo.get("maxAmount"));
                    result.put("minAmount", lendInfo.get("minAmount"));
                    sendComponentLogMonitor(req, LendComponentEnum.LEND_AMOUNT, JSON.toJSONString(result), accountType);
                    continue;
                }
                // 固定区借款分期-处理
                if (LendComponentEnum.LEND_STAGE.name().equals(componentKey)) {
                    sendComponentLogMonitor(req, LendComponentEnum.LEND_STAGE,
                            JSON.toJSONString(lendInfo.get("h5StageInfo")), accountType);
                    continue;
                }
                // 固定区还款方式-处理
                if (LendComponentEnum.LEND_REPAY_METHOD.name().equals(componentKey)) {
                    Object componentBo = lendLayoutComponent.getComponentBo();
                    if (null != componentBo) {
                        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(componentBo));
                        sendComponentLogMonitor(req, LendComponentEnum.LEND_REPAY_METHOD,
                                JSON.toJSONString(jsonObject.get("h5RepaymentMethodInfo")), accountType);
                        continue;
                    }
                }
                // 固定区还款计划-处理
                if (LendComponentEnum.LEND_REPAY_PLAN.name().equals(componentKey)) {
                    Object componentBo = lendLayoutComponent.getComponentBo();
                    if (null != componentBo) {
                        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(componentBo));
                        sendComponentLogMonitor(req, LendComponentEnum.LEND_REPAY_PLAN,
                                JSON.toJSONString(jsonObject.get("repayDetailBo")), accountType);
                        continue;
                    }
                }
                // 固定区卡栏位-处理
                if (LendComponentEnum.LEND_CARD.name().equals(componentKey)) {
                    Object componentBo = lendLayoutComponent.getComponentBo();
                    if (null != componentBo) {
                        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(componentBo));
                        String lendCardInfoResp = JSON.toJSONString(jsonObject.get("lendCardInfoResp"));
                        sendComponentLogMonitor(req, LendComponentEnum.LEND_CARD, lendCardInfoResp, accountType);
                        continue;
                    }
                }
                // 固定区优惠券-处理
                if (LendComponentEnum.LEND_COUPON.name().equals(componentKey)) {
                    Object componentBo = lendLayoutComponent.getComponentBo();
                    if (null != componentBo) {
                        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(componentBo));
                        String couponDetailBo = JSON.toJSONString(jsonObject.get("couponDetailBo"));
                        sendComponentLogMonitor(req, LendComponentEnum.LEND_COUPON, couponDetailBo, accountType);
                        continue;
                    }
                }
                // 固定区-借款营销优惠券-处理
                if (LendComponentEnum.LEND_COUPON_MARKET.name().equals(componentKey)) {
                    String couponMarket = JSON.toJSONString(trialSchemeV2Resp.getTryLendV2Info().getCouponMarket());
                    sendComponentLogMonitor(req, LendComponentEnum.LEND_COUPON_MARKET, couponMarket, accountType);
                    continue;
                }
                // 固定区-优惠总计栏位-处理
                if (LendComponentEnum.LEND_DISCOUNT.name().equals(componentKey)) {
                    String usersDiscountInfo = JSON.toJSONString(trialSchemeV2Resp.getUsersDiscountInfo());
                    sendComponentLogMonitor(req, LendComponentEnum.LEND_DISCOUNT, usersDiscountInfo, accountType);
                    continue;
                }
                // 利率组件特殊处理
                if (LendComponentEnum.LEND_RATE.name().equals(componentKey)) {
                    String lendRate;
                    LendRateResp lendRateResp = trialSchemeV2Resp.getLendRateResp();
                    if (null != lendRateResp) {
                        lendRate = JSON.toJSONString(lendRateResp);
                    } else {
                        lendRate = JSON.toJSONString(lendLayoutComponent.getComponentBo());
                    }
                    sendComponentLogMonitor(req, LendComponentEnum.LEND_RATE, lendRate, accountType);
                    continue;
                }

                LendComponentEnum otherComponent;
                try {
                    otherComponent = LendComponentEnum.valueOf(lendLayoutComponent.getComponentKey());
                } catch (Exception e) {
                    log.warn("LendComponentEnum.valueOf warn", e);
                    continue;
                }

                // 其他组件
                String result = null;
                LendLayoutComponentData componentData = lendLayoutComponent.getComponentData();
                if (null != componentData && null != componentData.getData()) {
                    result = JSON.toJSONString(componentData.getData());
                }
                if (StringUtils.isBlank(result)) {
                    result = JSON.toJSONString(lendLayoutComponent.getComponentBo());
                }
                sendComponentLogMonitor(req, otherComponent, result, accountType);
            }
        } catch (Exception e) {
            log.warn("sendTrialSchemeComponentLog warn", e);
        }
    }

    /**
     * 发送组件日志监控信息
     * 此方法用于记录借贷组件的日志信息，以便于后续分析和监控
     * 当用户展示值为空或为默认值时，不执行任何操作
     *
     * @param req               请求对象，包含借贷相关的请求参数
     * @param lendComponentEnum 借贷组件枚举，用于标识具体的组件
     * @param userShowValue     用户展示值，描述用户在界面上展示的信息
     */
    public void sendComponentLogMonitor(TrialSchemeV2Req req, LendComponentEnum lendComponentEnum,
                                        String userShowValue, String accountType) {
        // 检查用户展示值是否为空或为字符串类型，如果不满足条件则直接返回
        if (!StringUtil.isNotEmptyAndString(userShowValue)) {
            return;
        }
        // 检查用户展示值是否为默认值（空对象），如果是则直接返回
        if ("{}".equals(userShowValue)) {
            return;
        }
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("componentKey", lendComponentEnum.name());
        jsonMap.put("componentName", LendComponentEnum.queryDescribe(lendComponentEnum));
        jsonMap.put("componentValue", userShowValue);
        jsonMap.put("loanLifeToken", req.getLoanLifeToken());
        jsonMap.put("uid", req.getUid());
        jsonMap.put("lendType", req.getLendType());
        jsonMap.put("cjjId", ParameterThreadLocal.getCjjId());
        jsonMap.put("osType", ParameterThreadLocal.getOs());
        jsonMap.put("innerVersion", String.valueOf(ParameterThreadLocal.getIv()));
        jsonMap.put("borrowVersion", String.valueOf(ParameterThreadLocal.getBorrowVersion()));
        jsonMap.put("channel", ParameterThreadLocal.getRequestChannel());
        jsonMap.put("accountType", accountType);
        jsonMap.put("createdAt", cn.caijiajia.hbloandeal.util.DateUtil.
                convert2Str(new Date(), cn.caijiajia.hbloandeal.util.DateUtil.ALL_2));
        MetricsLogger.logJson(LEND_TRIAL_SCHEME_COMPONENT_LOG, jsonMap);
    }


    /**
     * 打印获取协议数据失败log
     *
     * @param params 协议获取上下文信息
     */
    public void sendContractRespErr(AgreementContextParamsBo params) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("params", JSON.toJSONString(params));
            MetricsLogger.logJson(SEND_CONTRACT_RESP_ERR, jsonMap);
        } catch (Exception e) {

        }
    }

    /**
     * 权益确认异常err log
     *
     * @param errorMsg      异常信息
     * @param errType       异常类型
     * @param loanLifeToken 借款流水号
     */
    public void sureEquityErr(String errorMsg, String errType, String loanLifeToken) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("errorType", errType);
            jsonMap.put("errMag", errorMsg);
            jsonMap.put("loanlifetoken", loanLifeToken);
            MetricsLogger.logJson(SURE_EQUITY_ERR, jsonMap);
        } catch (Exception e) {
            log.warn("sendSureEquityErr warn", e);
        }
    }

    /**
     * 打印借款第一步前置校验拦截log
     *
     * @param req          借款第一步请求参数
     * @param interceptKey 拦截key
     */
    public void tryLendPreCheckIntercept(TryLendV2Req req, String interceptKey) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("loanlifetoken", req.getLoanLifeToken());
            MetricsLogger.logJson(interceptKey, jsonMap);
        } catch (Exception e) {
            log.warn("tryLendPreCheckIntercept warn", e);
        }
    }

    /**
     * 试算组件并行化结果校验不通过
     *
     * @param interceptKey 异常key
     */
    public void asyncCheckResultErr(String interceptKey) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            MetricsLogger.logJson(interceptKey, jsonMap);
        } catch (Exception e) {
            log.warn("asyncCheckResultErr error", e);
        }
    }

    /**
     * 出让订单受让方Code为空
     */
    public void soldOrderSoldToCodeEmpty(String uid, String orderNo) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("uid", uid);
            jsonMap.put("orderNo", orderNo);
            MetricsLogger.logJson("sold_order_sold_to_code_empty", jsonMap);
        } catch (Exception e) {
            log.warn("soldOrderSoldToCodeEmpty error", e);
        }
    }
}
