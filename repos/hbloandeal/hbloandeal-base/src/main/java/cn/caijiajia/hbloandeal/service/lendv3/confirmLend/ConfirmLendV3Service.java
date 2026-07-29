package cn.caijiajia.hbloandeal.service.lendv3.confirmLend;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.clientface.api.UserBehaviorService;
import cn.caijiajia.clientface.api.bo.UserBehaviorBo;
import cn.caijiajia.clientface.api.constants.BehaviorResultEnum;
import cn.caijiajia.clientface.api.constants.UserBehaviorSceneEnum;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.hbloandeal.bo.VerifyOtpBo;
import cn.caijiajia.hbloandeal.bo.convenient.ConvenientV4ShowConfigBo;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.CardFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.producer.VipProducer;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.ConfirmLendV2Service;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.PreLendManage;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.service.tradepwd.TradePasswordService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.StrategyItemBo;
import cn.caijiajia.lendengine.common.req.LendNeedFaceDetectReq;
import cn.caijiajia.lendengine.common.req.LendStrategyReq;
import cn.caijiajia.lendengine.common.resp.LendNeedFaceDetectResp;
import cn.caijiajia.lendengine.common.resp.LendStrategyResp;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.userauth.common.constants.SceneEnum;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import cn.caijiajia.userauth.common.req.FaceAuthLogReq;
import cn.caijiajia.userauth.common.resp.DealPasswordIsSetResp;
import cn.caijiajia.userauth.common.resp.FaceAuthLogResp;
import cn.caijiajia.userauth.feignclient.UserauthFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.hbloandeal.common.constant.AntiFraudConstant.*;
import static cn.caijiajia.lendengine.common.constant.BizTypeTagCode.QUICK_LEND_V4;

/**
 * 基于借款3.0-反欺诈借款确认接口
 *
 * @author: gyk
 * @date: 2021/07/05
 **/
@Slf4j
@Service
public class ConfirmLendV3Service {


    @Autowired
    private LendEngineFunctionFeignClient functionFeignClient;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private RiskaccountengineFeignClient riskaccountengineFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private TradePasswordService tradePasswordService;

    @Autowired
    private ConfirmLendV2Service confirmLendV2Service;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private UserauthFeignClient userauthFeignClient;

    @Autowired
    private LendAlarmRecordService lendAlarmRecordService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private AntiFraudRecordService antiFraudRecordService;

    @Autowired
    private VipProducer vipProducer;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LoanProductCdService loanProductCdService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private HbloandealLoanMapService loanMapService;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private PreLendManage preLendManage;


    /**
     * 有可能是降级来的，lendType = LOAN，
     * 预借款进来的，lendType = PRELOAN
     */
    public SecurityLendResp preLoanSecurityLend(SecurityLendReq req) {
        //判断下是否是预借款
        if (LendTypeUtil.isPreLoan(req.getLendType())) {
            //灰度外
            if (0 == configs.getAntiFraudPreLendSwitch()) {
                return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.LEND_V2_OLD_LOGIC).build();
            } else {
                return securityLend(req, true);
            }
        }
        //非预借款走老流程
        return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.LEND_V2_OLD_LOGIC).build();
    }

    public SecurityLendResp loanSecurityLend(SecurityLendReq req) {
        //新旧逻辑
        if (0 == configs.getAntiFraudTradeSafeSwitchConfig()) {
            return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.LEND_V2_OLD_LOGIC).build();
        }
        return securityLend(req, false);
    }


    public SecurityLendResp securityLend(SecurityLendReq req, boolean isPreLend) {
        String loanLifeToken = req.getLoanLifeToken();
        String otpSerial = req.getOtpSerial();
        String bizType = buildBizType(isPreLend, loanLifeToken, req.getBusinessType());
        String passWordProcessToken = req.getPassWordProcessToken();

        //校验动码(预借款不需要再验证动码,客户端会单独调用验证动码接口)
        if (!isPreLend && StringUtils.isNotEmpty(req.getSeqNo()) && StringUtils.isNotEmpty(req.getVcode())) {
            VerifyVCodeResp verifyVCodeResp = confirmLendV2Service.verifyVcode(req.getSeqNo(), req.getVcode(), req.getLoanLifeToken(), true);
            //异步绑卡逻辑
            if (null != verifyVCodeResp && BooleanUtils.isTrue(verifyVCodeResp.isNeedQueryResult())) {
                return SecurityLendResp.builder()
                        .nextStepInfo(ConfirmLendNextStep.ASY_CARD_RESULT)
                        .verifyVCodeResp(verifyVCodeResp)
                        .build();
            }
        }
        //获取策略执行项
        LendStrategyResp resp = flowTraceProxyUtil.getBean(this.getClass()).dealLendTrade(req, bizType, isPreLend, req.getBanks(), req.getAssetIds());
        //极速借款校验
        SecurityLendResp convenientCheckResult = checkConvenientLendStrategy(req, resp);
        if (null != convenientCheckResult) {
            return convenientCheckResult;
        }
        //获取本地配置
        Map<String, Object> countConfig = configs.getAntiFraudErrorCountConfig();
        //快捷交易当前流程连续错误上限次数，返回给客户端
        Integer fastPayErrorCount = (Integer) countConfig.get(FAST_PAY_ERROR_COUNT);
        //人脸验证当前流程连续错误上限次数
        Integer faceErrorCount = (Integer) countConfig.get(FACE_ERROR_COUNT);
        //小程序借款校验(不支持快捷交易)
        SecurityLendResp appletCheck = checkAppletLendStrategy(resp, fastPayErrorCount, faceErrorCount, loanLifeToken);
        if (null != appletCheck) {
            loanMapService.securityRespFaceTrack(req.getUid(), loanLifeToken);
            return appletCheck;
        }
        //策略异常默认走人脸
        if (null == resp) {
            return buildFaceResp(req.getUid(), faceErrorCount, fastPayErrorCount, loanLifeToken, isPreLend, null);
        }
        //获取交易密码场景（区分正常借款和预借款）
        UsageSubScene usageSubScene = getUsageSubScene(isPreLend, req);
        if (CollectionUtils.isNotEmpty(resp.getExecuteItems())) {
            StrategyItemBo itemBo = resp.getExecuteItems().get(0);
            Map<String, Object> extMap = itemBo.getExtMap();
            //策略异常默认走人脸
            if (MapUtils.isEmpty(extMap) || StringUtil.isNullOrEmpty(itemBo.getItemCode())) {
                return buildFaceResp(req.getUid(), faceErrorCount, fastPayErrorCount, loanLifeToken, isPreLend, itemBo);
            }
            //是否需要做人脸增验
            int faceCheckFlag = 0;
            if (null != extMap.get(FACE_CHECK_FLAG)) {
                if (StringUtil.isNotEmpty((String) extMap.get(FACE_CHECK_FLAG))) {
                    faceCheckFlag = Integer.parseInt((String) extMap.get(FACE_CHECK_FLAG));
                }
            }
            //连续失败次数大于该值，执行人脸增验
            int faceOperateCount = 0;
            if (null != extMap.get(FACE_OPERATE_COUNT)) {
                if (StringUtil.isNotEmpty((String) extMap.get(FACE_OPERATE_COUNT))) {
                    faceOperateCount = Integer.parseInt((String) extMap.get(FACE_OPERATE_COUNT));
                }
            }
            switch (itemBo.getItemCode()) {
                case ITEM_CODE_0:
                    return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.SUBMIT_CONFIRM).build();
                case ITEM_CODE_1://人脸
                    return buildFaceResp(req.getUid(), faceErrorCount, fastPayErrorCount, loanLifeToken, isPreLend, itemBo);
                case ITEM_CODE_2://人脸+使用交易密码
                    return flowTraceProxyUtil.getBean(this.getClass()).checkFaceAndTradePassword(otpSerial, req, usageSubScene, fastPayErrorCount, faceErrorCount, loanLifeToken, isPreLend, itemBo);
                case ITEM_CODE_3://使用交易密码
                    return flowTraceProxyUtil.getBean(this.getClass()).checkTradePassword(otpSerial, faceCheckFlag, faceOperateCount, faceErrorCount, fastPayErrorCount, req, usageSubScene, loanLifeToken, isPreLend, itemBo, passWordProcessToken);
                case ITEM_CODE_4: //快捷交易
                    return flowTraceProxyUtil.getBean(this.getClass()).checkFastPay(otpSerial, faceCheckFlag, faceOperateCount, faceErrorCount, fastPayErrorCount, req, usageSubScene, loanLifeToken, isPreLend, itemBo, passWordProcessToken);
                default:
                    return buildFaceResp(req.getUid(), faceErrorCount, fastPayErrorCount, loanLifeToken, isPreLend, itemBo);
            }
        }
        //默认走人脸
        return buildFaceResp(req.getUid(), faceErrorCount, fastPayErrorCount, loanLifeToken, isPreLend, null);
    }

    // 构建人脸返回
    private SecurityLendResp buildFaceResp(String uid, Integer faceErrorCount, Integer fastPayErrorCount, String loanLifeToken, boolean isPreLend, StrategyItemBo itemBo) {
        loanMapService.securityRespFaceTrack(uid, loanLifeToken);
        return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.FACE)
                .faceErrorCount(faceErrorCount)
                .fastPayErrorCount(fastPayErrorCount)
                .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, isPreLend, itemBo))
                .build();
    }

    //初始化人脸增验日志流水
    private String initFaceItemLog(String loanLifeToken, boolean isPreLend, StrategyItemBo itemBo) {
        try {
            String remark = null;
            String reason = null;
            if (null != itemBo) {
                Map<String, Object> extMap = itemBo.getExtMap();
                remark = itemBo.getRemark();
                if (Objects.nonNull(extMap) && null != extMap.get(REASON)) {
                    reason = (String) extMap.get(REASON);
                }
            }
            FaceAuthLogReq req = new FaceAuthLogReq();
            req.setScene(FACE_SCENE);
            req.setAction(LOAN_KEY);
            req.setStage(LOAN_KEY);
            req.setUid(ParameterThreadLocal.getUid());
            req.setSubStage(BooleanUtils.isTrue(isPreLend) ? UsageSubScene.LEND1_0.name() : UsageSubScene.LEND2_0.name());
            req.setAuthType("1");
            req.setStatus(FACE_INIT_STATUS);
            req.setReasonCode(remark);
            req.setReasonDescription(reason);
            FaceAuthLogResp resp = userauthFeignClient.saveOrUpdateFaceAuthLog(req);
            if (null != resp) {
                //初始化userBehavior
                initFaceItemLogUserBehavior(resp.getFaceAuthLogSerialNo(), loanLifeToken);
                return resp.getFaceAuthLogSerialNo();
            }
            return null;
        } catch (Exception e) {
            log.info("初始化人脸增验日志流水异常:{}", loanLifeToken);
        }
        return null;
    }

    //初始化人脸userBehavior
    private void initFaceItemLogUserBehavior(String faceAuthLogSerialNo, String loanLifeToken) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put(FACE_AUTH_LOG_SERIAL_NO, faceAuthLogSerialNo);
            userBehavior.put(LOAN_LIFE_TOKEN, loanLifeToken);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(FACE_SCENE)
                    .step(FACE_STEP)
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("sendFaceItemLogUserBehavior发送埋点信息失败:{}", loanLifeToken, e);
        }
    }

    //初始化快捷交易userBehavior
    private void initFastPayItemLogUserBehavior(String loanLifeToken) {
        try {
            Map<String, Object> userBehavior = Maps.newHashMap();
            userBehavior.put(LOAN_LIFE_TOKEN, loanLifeToken);
            UserBehaviorBo userBehaviorBo = UserBehaviorBo.builder()
                    .scene(UserBehaviorSceneEnum.LEND.name())
                    .process(FAST_PAY_SCENE)
                    .step(FAST_PAY_SCENE)
                    .behaviorResult(BehaviorResultEnum.SUCCESS.name())
                    .userBehavior(JSON.toJSONString(userBehavior))
                    .build();
            userBehaviorService.saveBehavior(userBehaviorBo);
        } catch (Exception e) {
            log.warn("initFastPayItemLogUserBehavior发送埋点信息失败:{}", loanLifeToken, e);
        }
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LEND_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public SecurityLendResp checkFaceAndTradePassword(String otpSerial, @FlowNodeBizData(type = ContextBizDataType.PROXY) SecurityLendReq req, UsageSubScene usageSubScene, Integer fastPayErrorCount, Integer faceErrorCount, String loanLifeToken, boolean isPreLend, StrategyItemBo itemBo) {
        //判断otp是否为null
        if (StringUtil.isNotEmpty(otpSerial)) {
            return verifyTransactionPassword(req, usageSubScene);
        }
        return SecurityLendResp.builder()
                .nextStepInfo(ConfirmLendNextStep.FACE_PASSWORD)
                .faceErrorCount(faceErrorCount)
                .fastPayErrorCount(fastPayErrorCount)
                .tradeScene(usageSubScene)
                .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, isPreLend, itemBo))
                .build();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LEND_STRATEGY_RESP_PASSWORD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public SecurityLendResp checkTradePassword(String otpSerial, Integer faceCheckFlag, Integer faceOperateCount, Integer faceErrorCount, Integer fastPayErrorCount, @FlowNodeBizData(type = ContextBizDataType.PROXY) SecurityLendReq req, UsageSubScene usageSubScene, String loanLifeToken, boolean isPreLend, StrategyItemBo itemBo, String passWordProcessToken) {
        //判断otp是否为null
        if (StringUtil.isNotEmpty(otpSerial)) {
            if (1 == faceCheckFlag && BooleanUtils.isTrue(errorCountPassTradePasswordItem(faceOperateCount, passWordProcessToken))) {
                return SecurityLendResp.builder()
                        .nextStepInfo(ConfirmLendNextStep.FACE)
                        .faceErrorCount(faceErrorCount)
                        .fastPayErrorCount(fastPayErrorCount)
                        .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, isPreLend, itemBo))
                        .build();
            } else {
                return verifyTransactionPassword(req, usageSubScene);
            }
        }
        return SecurityLendResp.builder()
                .nextStepInfo(ConfirmLendNextStep.TRADE_PASSWORD)
                .tradeScene(usageSubScene)
                .faceErrorCount(faceErrorCount)
                .fastPayErrorCount(fastPayErrorCount)
                .build();
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LEND_STRATEGY_RESP_FAST, contextSourceType = ContextSourceType.METHOD_PARAM)
    public SecurityLendResp checkFastPay(String otpSerial, Integer faceCheckFlag, Integer faceOperateCount, Integer faceErrorCount, Integer fastPayErrorCount, @FlowNodeBizData(type = ContextBizDataType.PROXY) SecurityLendReq req, UsageSubScene usageSubScene, String loanLifeToken, boolean isPreLend, StrategyItemBo itemBo, String passWordProcessToken) {
        //otp不为null，则当前借款流程一定是刚做过交易密码
        if (StringUtil.isNotEmpty(otpSerial)) {
            if (1 == faceCheckFlag && BooleanUtils.isTrue(errorCountPassTradePasswordItem(faceOperateCount, passWordProcessToken))) {
                return SecurityLendResp.builder()
                        .nextStepInfo(ConfirmLendNextStep.FACE)
                        .faceErrorCount(faceErrorCount)
                        .fastPayErrorCount(fastPayErrorCount)
                        .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, isPreLend, itemBo))
                        .build();
            } else {
                return verifyTransactionPassword(req, usageSubScene);
            }
        }
        //初始化快捷交易userBehavior
        initFastPayItemLogUserBehavior(loanLifeToken);
        return SecurityLendResp.builder()
                .nextStepInfo(ConfirmLendNextStep.FAST_TRADE)
                .tradeScene(usageSubScene)
                .faceErrorCount(faceErrorCount)
                .fastPayErrorCount(fastPayErrorCount)
                .build();
    }


    //根据提交维度去用户中心查询交易密码的错误次数与策略输出的连续错误上限次进行比对， false 可能不需要进行人脸，true 可能需要进行人脸
    private boolean errorCountPassTradePasswordItem(Integer faceOperateCount, String passWordProcessToken) {
        Integer userTradePasswordErrorCount = userauthFeignClient.queryLoanDealPasswordFailCount(passWordProcessToken);
        if (null != userTradePasswordErrorCount && userTradePasswordErrorCount >= faceOperateCount) {
            return true;
        }
        return false;
    }

    //是否已经设置过交易密码
    public boolean isTradePassWordSet(String uid) {
        DealPasswordIsSetResp setResp = userauthFeignClient.dealPasswordIsSet(uid);
        if (null != setResp) {
            return setResp.isSet();
        }
        return false;
    }

    //最近一次人脸比对分数是否通过
    private boolean isFaceComparisonScorePass(String uid) {
        Integer faceCheckResult = userauthFeignClient.queryLastestFaceCheckResult(uid);
        if (null == faceCheckResult) {
            return false;
        }
        if (faceCheckResult == 1) {
            return true;
        } else if (faceCheckResult == 0) {
            return false;
        } else {
            return false;
        }
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_LEND_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public LendStrategyResp dealLendTrade(@FlowNodeBizData(type = ContextBizDataType.PROXY) SecurityLendReq req, String bizType, boolean isPreLend, String banks, String assetIds) {
        LendStrategyResp resp = lendV2CacheService.queryTradeSafeResult(req.getTradeSafeToken());
        if (null == resp) {
            try {
                long start = System.currentTimeMillis();
                Map<String, String> bizData = Maps.newHashMap();
                bizData.put(HbloandealServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, req.getLoanLifeToken());
                FlowTraceContextThreadLocal.addBizData(bizData);
                loanMapService.addUnStatusBizFlowKey(req.getLoanLifeToken());

                resp = functionFeignClient.getLendTradeStrategy(buildLendTradeReq(req, bizType, isPreLend, banks, assetIds));
                long end = System.currentTimeMillis();
                //反欺诈日志耗时记录
                antiFraudRecordService.sendCommonMsg(resp, end - start);
                lendV2CacheService.cacheTradeSafeResult(req.getTradeSafeToken(), resp);
            } catch (Exception e) {
                log.info("反欺诈获取风险策略异常:{}", JSON.toJSONString(e));
                //前置流水表
                lendPrepositionRecordService.lendStrategyInitRecord(req.getLoanLifeToken(), e);
                //反欺诈日志异常记录
                antiFraudRecordService.sendLendStrategyExceptionMsg(e, JSON.toJSONString(resp));
            }
        }
        return resp;
    }


    private Integer getAvailableLimit(String bizType) {
        List<GetLimitResp> getLimitList = riskaccountengineFeignClient.listLimits(ParameterThreadLocal.getUid(), Lists.newArrayList(bizType), false);
        if (CollectionUtils.isNotEmpty(getLimitList)) {
            return getLimitList.stream().mapToInt(getLimitResp -> Optional.ofNullable(getLimitResp.getRiskAvailableAcl()).orElse(0)).sum();
        }
        return null;
    }

    private LendStrategyReq buildLendTradeReq(SecurityLendReq req, String bizType, boolean isPreLend, String banks, String assetIds) {
        String loanLifeToken = req.getLoanLifeToken();
        String uid = ParameterThreadLocal.getUid();
        LendStrategyReq lendStrategyReq = new LendStrategyReq();
        lendStrategyReq.setUid(uid);
        lendStrategyReq.setBizType(AF_TYPE);
        // 灵活还款需求后-优先判断le路由返回的
        String productCd = loanProductCdService.buildProductCd(loanLifeToken);
        if (StringUtil.isNotEmpty(productCd)) {
            lendStrategyReq.setProductCd(productCd);
        }
        lendStrategyReq.setLendSource(tryLendV4Manage.buildLendSource());
        lendStrategyReq.setBizSerial(loanLifeToken);
        lendStrategyReq.setScene(SCENE_TYPE);
        Map<String, Object> extMap = Maps.newHashMap();
        extMap.put(UID_KEY, req.getUid());
        extMap.put(INPUT_ITEM_BIND_CARD_V_CODE, lendV2CacheService.querySignAgreementResult(req.getLoanLifeToken()));
        extMap.put(INPUT_ITEM_QUICK_DEAL_NAME, req.getSetUpQuickTrade());
        extMap.put(INPUT_ITEM_APP_VERSION_NO, ParameterThreadLocal.getIv());
        extMap.put(INPUT_ITEM_BANK_NAME, BooleanUtils.isTrue(isPreLend) ? banks : lendV2CacheService.getAssetBank(req.getLoanLifeToken()));
        // 当前用户是否已设置交易密码
        extMap.put(INPUT_ITEM_IF_SET_PWD, BooleanUtils.isTrue(isTradePassWordSet(uid)) ? "1" : "0");
        // 是否是预借款 ，预借款走不到这里
        extMap.put(INPUT_ITEM_IF_PRE_LOAN_FLG, BooleanUtils.isTrue(isPreLend) ? "1" : "0");
        extMap.put(INPUT_ITEM_CURRENT_AMOUNT, req.getLendAmount());
        extMap.put(INPUT_ITEM_CURRENT_LIMIT, getAvailableLimit(bizType));
        extMap.put(INPUT_ITEM_CURRENT_BSY_TYPE, bizType);
        // 当前用户当天该流程活体比对连续失败次数
        extMap.put(INPUT_ITEM_CURRENT_FACE_COUNT, userauthFeignClient.queryUserTodayFaceAuthFailCount(uid, LOAN_KEY));
        // 当前用户近6个月该流程活体比对连续失败次数
        extMap.put(INPUT_ITEM_6M_FACE_COUNT, userauthFeignClient.queryUserSixMonthFaceAuthFailCount(uid, LOAN_KEY));
        extMap.put(SCENE_KEY, SCENE_TYPE);
        // 构建人脸相关信息
        buildNeedFaceData(extMap, uid, loanLifeToken, req.getLendCardId(), assetIds, isPreLend, banks);
        // 极速借款相关
        if (null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name())) {
            extMap.put(INPUT_ITEM_IF_IS_CONVENIENT_LEND, "1");
        } else {
            extMap.put(INPUT_ITEM_IF_IS_CONVENIENT_LEND, "0");
        }
        // 极速三期
        if (LendSchemeSceneEnum.isConvenientLendV3(req.getScene())) {
            extMap.put(INPUT_ITEM_CONVENIENT_VERSION, QUICK_LEND_V4);
        }
        // 兜底还呗动码验证相关
        extMap.put(INPUT_ITEM_VERIFY_HB_V_CODE, lendV2CacheService.queryHBVerifyCode(req.getLoanLifeToken()));
        lendStrategyReq.setExtMap(extMap);
        return lendStrategyReq;
    }

    private SecurityLendResp verifyTransactionPassword(SecurityLendReq req, UsageSubScene usageSubScene) {
        boolean validateResult = tradePasswordService.validateOtp(VerifyOtpBo.builder()
                .uid(req.getUid())
                .subScene(usageSubScene)
                .scene(SceneEnum.USAGE_DEAL_PASSWORD)
                .otp(req.getOtpSerial())
                .loanLifeToken(req.getLoanLifeToken())
                .build());
        if (validateResult) {
            lendPrepositionRecordService.lendConfirmPassWordRecord("1", null, LendPrepositionRecordService.PASS_WORD_STATUS_SUCCESS, DateUtil.convert2Str(new Date(), DateUtil.NYRSFM), req.getLoanLifeToken(), false);
        } else {
            lendPrepositionRecordService.lendConfirmPassWordRecord("1", null, LendPrepositionRecordService.PASS_WORD_STATUS_FAIL, DateUtil.convert2Str(new Date(), DateUtil.NYRSFM), req.getLoanLifeToken(), true);
        }
        if (!validateResult) {
            return SecurityLendResp.builder()
                    .nextStepInfo(ConfirmLendNextStep.CONFIRM_TOOLTIP)
                    .confirmInfo(ConfirmInfo.builder()
                            .message("交易密码输入错误，请您重新输入")
                            .negativeInfo(ConfirmInfo.NegativeInfo.builder()
                                    .text("忘记密码")
                                    .url("huanbei://retrieveDealPassword")
                                    .build())
                            .positiveInfo(ConfirmInfo.PositiveInfo.builder()
                                    .text("重新输入")
                                    .build())
                            .build())
                    .build();
        }
        return SecurityLendResp.builder()
                .nextStepInfo(ConfirmLendNextStep.SUBMIT_CONFIRM)
                .build();

    }


    public boolean afterLendSubmitFast(String setUpQuickTrade, String uid, String supportQuickTrade) {
        Integer switchGuide = configs.getAntiFraudLendQuickPayGuideSwitch();
        Map<String, Object> countConfig = configs.getAntiFraudErrorCountConfig();
        if (0 == switchGuide) {
            return false;
        }
        if (!NOT_VALUE.equals(setUpQuickTrade)) {
            return false;
        }
        if (!(isFaceComparisonScorePass(uid) && isTradePassWordSet(uid))) {
            return false;
        }
        if (!(YES_VALUE.equals(supportQuickTrade))) {
            return false;
        }
        Integer guideCount = (Integer) countConfig.get(GUIDE_COUNT);
        if (lendV2CacheService.afterLendSubmitFastPayCount(uid, guideCount)) {
            return true;
        }
        return false;
    }

    public void buildNeedFaceData(Map<String, Object> extMap, String uid, String loanLifeToken, String lendCardId, String assetIds, boolean isPreLend, String bank) {
        boolean isNeedFace;
        if (isPreLend) {
            isNeedFace = needFaceIdentifyForPreLend(uid, bank, assetIds, lendCardId);
        } else {
            isNeedFace = confirmLendV2Service.needFaceIdentify(uid, loanLifeToken, lendCardId);
        }
        extMap.put(ASSET_ID, BooleanUtils.isTrue(isPreLend) ? assetIds : lendV2CacheService.getAssetProductId(loanLifeToken));
        extMap.put(SUB_SCENE, UsageSubScene.LEND2_0.name());
        extMap.put(NEED_FACE_DEDUCT, String.valueOf(isNeedFace));
    }

    private UsageSubScene getUsageSubScene(boolean isPreLend, SecurityLendReq req) {
        if (isPreLend) {
            if (StringUtil.isNotEmpty(req.getLendType())) {
                return tradePasswordService.getUsageSubScene(req.getLendType(), false);
            } else {
                return UsageSubScene.PRE_LEND;
            }
        } else {
            String lendType = lendV2CacheService.getLendType(req.getLoanLifeToken());
            return tradePasswordService.getUsageSubScene(lendType, true);
        }
    }

    private String buildBizType(boolean isPreLend, String loanLifeToken, String bizType) {
        if (isPreLend) {
            return bizType;
        } else {
            return lendV2CacheService.getBizType(loanLifeToken);
        }
    }

    /**
     * 预借款 - 是否需要人脸判断
     *
     * @return
     */
    public boolean needFaceIdentifyForPreLend(String uid, String bank, String assetId, String lendCardId) {
        if (AppVersionConfig.supported(AppVersionEnum.QHJT_FACE_DEDUCT, configs)
                && confirmLendV2Service.specialAssertNeedFaceIdentify(assetId)) {
            return true;
        }
        //人脸识别-日志监控
        lendAlarmRecordService.sendConfirmFaceMetricsLogger(uid, bank, ParameterThreadLocal.getIv());
        if (assetBankConfigService.needFaceIdentify(bank, assetId)
                && AppVersionConfig.supported(AppVersionEnum.QHJT_FACE_DEDUCT, configs)) {
            UserRealInfo userRealInfo = cardFeignClient.getUserRealInfo(uid);
            CardBo cardBo = cardDelegator.getCardsByCardId(lendCardId);
            try {
                LendNeedFaceDetectResp lendNeedFaceDetectResp = lendEngineFeignClient.needFaceDetect(LendNeedFaceDetectReq.builder()
                        .uid(uid)
                        .bank(bank)
                        .assetId(assetId)
                        .idNumber(userRealInfo.getCertificateNo())
                        .openBank(cardBo.getBankName())
                        .userMobile(userRealInfo.getMobile())
                        .userName(userRealInfo.getUname())
                        .cardNo(cardBo.getCardNo())
                        .build());
                return BooleanUtils.isTrue(lendNeedFaceDetectResp.getNeedFaceDetect());
            } catch (Exception e) {
                log.warn("预借款-获取是否人脸异常,uid:{}", uid);
            }
        }
        return false;
    }

    /**
     * 极速借款拦截校验
     *
     * @param req  反欺诈接口入参
     * @param resp 账户安全策略返回
     * @return 拦截信息
     */
    private SecurityLendResp checkConvenientLendStrategy(SecurityLendReq req, LendStrategyResp resp) {
        LendSchemeSceneEnum scene = req.getScene();
        if (null == scene) {
            return null;
        }
        if (LendSchemeSceneEnum.isConvenientLend(scene.name())) {
            if (null == resp) {
                return null;
            }
            if (CollectionUtils.isEmpty(resp.getExecuteItems())) {
                return null;
            }
            StrategyItemBo itemBo = resp.getExecuteItems().get(0);
            // 三期支持 人脸 + 交易密码
            if (LendSchemeSceneEnum.isConvenientLendV3(scene)) {
                if (ITEM_CODE_2.equals(itemBo.getItemCode()) || ITEM_CODE_4.equals(itemBo.getItemCode())) {
                    return buildConvenientDefaultResp(req);
                } else {
                    return null;
                }
            }
            if (ITEM_CODE_2.equals(itemBo.getItemCode()) || ITEM_CODE_3.equals(itemBo.getItemCode()) || ITEM_CODE_4.equals(itemBo.getItemCode())) {
                return buildConvenientDefaultResp(req);
            }
        }
        return null;
    }

    /**
     * 构建极速借款拦截返回
     *
     * @param req 反欺诈接口入参
     * @return 拦截信息
     */
    private SecurityLendResp buildConvenientDefaultResp(SecurityLendReq req) {
        ConfirmInfo confirmInfo;
        // 极速三期
        if (LendSchemeSceneEnum.isConvenientLendV3(req.getScene())) {
            ConvenientV4ShowConfigBo convenientV4ShowConfigBo = lendUpgradeConfigs.getConvenientV4ShowConfigBo();
            if (null == convenientV4ShowConfigBo) {
                return null;
            }
            confirmInfo = preLendManage.buildConvenientConfirm(convenientV4ShowConfigBo.getConvenientConfirmConfig());
        } else {
            ConvenientLendConfig config = configs.getConvenientLendInfo();
            if (null == config) {
                return null;
            }
            confirmInfo = preLendManage.buildConvenientConfirm(config.getConvenientConfirmConfig());
        }
        return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.CONFIRM_TOOLTIP).confirmInfo(confirmInfo).build();
    }


    public void sendPayVipMessage(ConfirmLendV3Req req) {
        if (null == req.getVipInfo() || BooleanUtils.isNotTrue(req.getVipInfo().getHasSelected())) {
            return;
        }
        VipInfo vipInfo = req.getVipInfo();
        if (EquityCommonService.isEquityProduct(vipInfo.getVipProductClass())) {
            return;
        }
        vipInfo.setCommonParams(ParameterThreadLocal.getAllParamsMap());
        vipProducer.sendPayVipMsg(vipInfo);
    }

    private SecurityLendResp checkAppletLendStrategy(LendStrategyResp resp, Integer fastPayErrorCount, Integer faceErrorCount, String loanLifeToken) {
        if (appletSupportService.isHitGray()) {
            if (null == resp) {
                return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.FACE)
                        .faceErrorCount(faceErrorCount)
                        .fastPayErrorCount(fastPayErrorCount)
                        .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, false, null))
                        .build();
            }
            if (CollectionUtils.isNotEmpty(resp.getExecuteItems())) {
                StrategyItemBo itemBo = resp.getExecuteItems().get(0);
                if (ITEM_CODE_4.equals(itemBo.getItemCode())) {
                    return SecurityLendResp.builder().nextStepInfo(ConfirmLendNextStep.FACE)
                            .faceErrorCount(faceErrorCount)
                            .fastPayErrorCount(fastPayErrorCount)
                            .faceAuthLogSerialNo(initFaceItemLog(loanLifeToken, false, null))
                            .build();
                }
            }
        }
        return null;
    }
}
