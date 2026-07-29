package cn.caijiajia.hbloandeal.service.lendv2.confirmlend;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.card.ResignBo;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.bo.constant.CardType;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.lendv2.LendCacheInfo;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeVerifyInput;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.common.LogMonitorUtil;
import cn.caijiajia.hbloandeal.common.bo.ItemBo;
import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.RepaymentMethodEnum;
import cn.caijiajia.hbloandeal.common.enums.ResignSceneEnums;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.configuration.*;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.domain.*;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.insure.req.TyingLendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.lend.v4.EquityPopUpBo;
import cn.caijiajia.hbloandeal.lend.v4.LendConfirmErrorFlagBo;
import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.mapper.LendIpProxyMapper;
import cn.caijiajia.hbloandeal.mapper.LendSubmitPlanMapper;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.card.ICardService;
import cn.caijiajia.hbloandeal.service.card.signcard.SignAgreementService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.lend.ConfirmLendService;
import cn.caijiajia.hbloandeal.service.lend.UserOccupationService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2CardService;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.hbloandeal.service.lendv3.bo.LendMatchBo;
import cn.caijiajia.hbloandeal.service.lendv4.LendOperationRecordService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.ProxyLendService;
import cn.caijiajia.hbloandeal.service.lendv4.sureLend.SureLendV4Manage;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.service.resignentry.ResignEntryBaseService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.lendengine.common.bo.LendRouteVersionEnum;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.req.LendNeedFaceDetectReq;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendNeedFaceDetectResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * ConfirmLendService - confirmLendService
 *
 * @author: huang_jiangling
 * @date: 2019/11/6
 **/
@Slf4j
@Service
public class ConfirmLendV2Service {

    private static final String DEFAULT = "DEFAULT";

    @Autowired
    private ICardService cardService;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    @Autowired
    private ConfirmLendService confirmLendService;

    @Autowired
    private UserOccupationService userOccupationService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Resource
    private LendV2CacheService lendV2CacheService;

    @Resource
    private SupplementLoanLogMapper supplementLoanLogMapper;

    @Autowired
    private VcodeFeignClient vcodeDelegator;

    @Resource
    private SignAgreementService signAgreementService;

    @Autowired
    private PersonalInformationService personalInformationService;

    @Autowired
    private LendAlarmRecordService lendAlarmRecordService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private LendLocationService lendLocationService;

    @Autowired
    private LendIpProxyMapper lendIpProxyMapper;

    @Autowired
    private LendSubmitPlanMapper lendSubmitPlanMapper;

    @Autowired
    private FeatureHubLendService featureHubLendService;

    @Autowired
    private SureLendV4Manage sureLendV4Manage;

    @Autowired
    private RepaySwitchConfigs repaySwitchConfigs;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private ResignEntryBaseService resignEntryBaseService;

    @Autowired
    private LoanProductCdService loanProductCdService;

    @Autowired
    private VcodeHandleService vcodeHandleService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private HbloandealLoanMapService hbloandealLoanMapService;

    @Autowired
    private ProxyLendService proxyLendService;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private LendOperationRecordService lendOperationRecordService;

    @Autowired
    private CustomerSdkSupportService customerSdk;

    public static final Integer EQUITY_HOLD_CODE = 102014088;


    private static String ABUNDANT = "abundant";

    private static String SINGLE = "single";

    private static String TYPE = "type";


    /**
     * 协议签约入口引导新流程
     *
     * @param req
     */
    public ResignButtonInfo dealNewResign(ConfirmLendV2Req req) {
        try {
            //卡信息
            String cardId = req.getLendCardId();
            CardBo cardBo = cardDelegator.getCardsByCardId(cardId);
            if (CardType.CREDIT.name().equals(cardBo.getCardType())) {
                // 如是果是信用卡则取还款卡信息
                cardId = req.getRepayCardId();
                cardBo = cardDelegator.getCardsByCardId(cardId);
            }

            Future<ResignEntryHandleResp> future = resignEntryBaseService.exeResignEntryHandle(ResignEntryHandleReq.builder()
                    .uid(req.getUid())
                    .assetBank(lendV2CacheService.getAssetBank(req.getLoanLifeToken()))
                    .assetId(lendV2CacheService.getAssetProductId(req.getLoanLifeToken()))
                    .accountType(lendV2CacheService.getAccountType(req.getLoanLifeToken()))
                    .bankName(cardBo.getBankName())
                    .cardNo(cardBo.getCardNo())
                    .scene(ResignSceneEnums.LEND_RESULT_PAGE.name())
                    .cardId(cardId)
                    .build()
            );
            ResignEntryHandleResp resignEntryHandleResp = resignEntryBaseService.resignEntryHandle(future);
            if (resignEntryHandleResp.getShowEntry()) {
                return resignEntryHandleResp.getResignButtonInfo();
            }
        } catch (Exception e) {
            log.warn("借款结果页组装签约入口信息异常:{}", JSON.toJSONString(req), e);
        }
        return null;
    }

    /**
     * 重资产借款提交重签约入口
     *
     * @param req
     * @param
     */
    public ResignButtonInfo dealOldResign(ConfirmLendV2Req req) {
        if (1 == repaySwitchConfigs.getResignNewSwitch()) {
            ResignBo resignBo = signCardService.resignEntryInfo(req.getUid(), req.getLendCardId(), VCodeSceneCode.LEND_SUBMIT.name());
            log.info("重新签约入口,LEND{}", JSON.toJSONString(resignBo));
            boolean needSign = resignBo.isNeedSign();
            if (Boolean.TRUE.equals(needSign)) {
                ResignButtonInfo resignButtonInfo = configs.getResignPaymentText();
                if ("alipay".equalsIgnoreCase(resignBo.getType())) {
                    resignButtonInfo.setResignSubmitTopText(resignButtonInfo.getAlipySignText());
                    resignButtonInfo.getButtonInfo().getPositiveInfo().setText(resignButtonInfo.getAlipySignButtonText());
                    resignButtonInfo.getButtonInfo().getPositiveInfo().setUrl(resignButtonInfo.getButtonInfo().getPositiveInfo().getUrl() + "&type=alipay");
                }
                if ("docking".equalsIgnoreCase(resignBo.getType())) {
                    List<BankAssetBo> bankAssets = resignBo.getBankList();
                    if (null != bankAssets.get(0).getAssetId() && null != bankAssets.get(0).getBank()) {
                        resignButtonInfo.getButtonInfo().getPositiveInfo().setUrl(resignButtonInfo.getButtonInfo().getPositiveInfo().getUrl() + "&assetBank=" + bankAssets.get(0).getBank() + "&assetProductId=" + bankAssets.get(0).getAssetId());
                    }
                }
                return resignButtonInfo;
            }

        } else {
            List<BankAssetBo> bankAssets = signCardService.notResignBankInConfList(req.getUid(), req.getLendCardId());
            if (bankAssets.isEmpty()) {
                boolean needSignPayment = signCardService.showResignEntry(req.getUid(), req.getLendCardId());
                if (needSignPayment) {
                    return configs.getResignPaymentText();
                }
            } else {
                ResignButtonInfo rebut = configs.getResignPaymentText();
                if (null != bankAssets.get(0).getAssetId() && null != bankAssets.get(0).getBank()) {
                    rebut.getButtonInfo().getPositiveInfo().setUrl(rebut.getButtonInfo().getPositiveInfo().getUrl() + "&assetBank=" + bankAssets.get(0).getBank() + "&assetProductId=" + bankAssets.get(0).getAssetId());
                }
                return rebut;
            }
        }
        return null;
    }


    /**
     * 轻资产重构-确认继续借款信息
     *
     * @param req
     * @param confirmLendV2Resp
     * @return
     */
    public ConfirmLendV2Resp lightContinue(ConfirmLendV2Req req, ConfirmLendV2Resp confirmLendV2Resp) {
        try {
            log.info("轻资产重构-lightContinue-confirmLendV2Resp:{}", JSONObject.toJSONString(confirmLendV2Resp));
            // 判断是否支持再借一笔
            boolean supportContinueLend = isSupportContinueLend(req, confirmLendV2Resp);

            if (supportContinueLend) {
                //缓存获取所有可用资方信息
                LendMatchBo lendMatchBo = getLendMatchBo(req);
                //循环获取所有资方的可用额度
                Integer surplusAvailableLimit = surplusAvailableLimit(lendMatchBo, req);
                //构建轻资产对客信息
                ConfirmLendV2Resp resp = buildLightConfirmInfo(surplusAvailableLimit, lendMatchBo, req, confirmLendV2Resp);
                if (resp != null) {
                    return resp;
                }
            }
        } catch (Exception e) {
            log.warn("轻资产重构-确认继续借款信息-构建异常", e);
        }
        return null;
    }

    /**
     * 判断当前借款流程是否支持再借一笔
     *
     * @param req  借款确认请求参数
     * @param resp 借款确认结果
     * @return 当前借款流程是否支持再借一笔
     */
    private boolean isSupportContinueLend(ConfirmLendV2Req req, ConfirmLendV2Resp resp) {

        // 当前流程是否要弹出权益，如展示权益，则不展示再借一笔弹窗(当前支持权益但是未勾选权益并且当前打开了权益hold单)
        EquityPopUpBo.SureLendEquityPopUpBo equityPopUp = resp.getEquityPopUp();

        VipInfo vipInfo = req.getVipInfo();
        EquityInfo equityInfo = req.getEquityInfo();

        // 判断是否勾选了权益/会员（优先vipInfo）
        boolean hasSelectedEquity = false;
        if (Objects.nonNull(vipInfo) && EquityCommonService.isEquityProduct(vipInfo.getVipProductClass())) {
            hasSelectedEquity = BooleanUtils.isTrue(vipInfo.getHasSelected());
        } else if (Objects.nonNull(equityInfo)) {
            hasSelectedEquity = BooleanUtils.isTrue(equityInfo.getHasSelectedEquity());
        }

        boolean showEquityPopUp = (cacheService.queryCanUseEquity(req.getLoanLifeToken()) && !hasSelectedEquity)
                && Objects.nonNull(equityPopUp)
                && BooleanUtils.isTrue(equityPopUp.getShow());
        if (showEquityPopUp) {
            return false;
        }

        // 轻资产借款且不是轻资产预借款且开关打开，则支持再借款一笔
        boolean lightAssetBankLend = cacheService.isLightAssetBankLend(req.getLoanLifeToken());
        //是轻资产且灰度打开,轻资产预借款不展示
        String lendType = lendV2CacheService.getLendType(req.getLoanLifeToken());
        boolean lightPreFlag = !StringUtil.isNotEmpty(lendType) || !lendType.equals(LendTypeEnum.LIGHT_PRELOAN.name());
        return lightAssetBankLend && 1 == configs.getLendV3Gray() && 1 == configs.getLightLendGray() && lightPreFlag;
    }

    /**
     * 从借款第一步路由做的缓存中获取所有可用资方信息
     *
     * @param req 借款确认请求
     * @return 路由结果
     */
    private LendMatchBo getLendMatchBo(ConfirmLendV2Req req) {
        LendMatchBo lendMatchBo = new LendMatchBo();
        LendMatchV2Resp lendMatchV2Resp = cacheService.queryLendMatchV2(req.getLoanLifeToken());
        List<cn.caijiajia.lendengine.common.bo.BankInfoBo> banksInfo = lendMatchV2Resp.getLightLendInfo().getBanksInfo();
        List<cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo> bankInfoBos = JSON.parseArray(JSON.toJSONString(banksInfo), cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo.class);
        lendMatchBo.setBanksInfo(bankInfoBos);
        return lendMatchBo;
    }

    /**
     * 循环获取所有资方的可用额度
     *
     * @param lendMatchBo 路由结果
     * @param req         借款确认请求
     * @return 盈余可用额度
     */
    private Integer surplusAvailableLimit(LendMatchBo lendMatchBo, ConfirmLendV2Req req) {
        int totalAvailableLimit = 0;
        if (null != lendMatchBo && CollectionUtils.isNotEmpty(lendMatchBo.getBanksInfo())) {
            totalAvailableLimit = lendMatchBo.getBanksInfo().stream().filter(cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo::isEnable).mapToInt(cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo::getAvailableLimit).sum();
        }
        Integer lendAmount = req.getLendAmount() == null ? 0 : req.getLendAmount();
        return totalAvailableLimit - lendAmount;
    }

    /**
     * 构建轻资产对客信息
     *
     * @param surplusAvailableLimit 盈余可用额度
     * @param lendMatchBo           路由结果
     * @param req                   借款确认请求
     * @param confirmLendV2Resp     借款确认返回
     * @return 借款确认返回
     */
    private ConfirmLendV2Resp buildLightConfirmInfo(Integer surplusAvailableLimit, LendMatchBo lendMatchBo, ConfirmLendV2Req req, ConfirmLendV2Resp confirmLendV2Resp) {
        Map<String, Object> continueConfigMap = configs.getLightConfirmLendContinueConfig();
        String type = (String) continueConfigMap.get(TYPE);
        LightConfirmInfo result = new LightConfirmInfo();
        if (ABUNDANT.equals(type)) {
            result = JSONObject.parseObject(JSONObject.toJSONString(continueConfigMap.get(ABUNDANT)), LightConfirmInfo.class);
            result.setLendAmount(surplusAvailableLimit);
        } else if (SINGLE.equals(type)) {
            result = JSONObject.parseObject(JSONObject.toJSONString(continueConfigMap.get(SINGLE)), LightConfirmInfo.class);
        }

        if (null != lendMatchBo && CollectionUtils.isNotEmpty(lendMatchBo.getBanksInfo())) {
            //获取当前提交资方
            result.setBank(cacheService.getAssetBank(req.getLoanLifeToken()));
            //是否展示轻资产
            if (needShowLight(lendMatchBo, req)) {
                confirmLendV2Resp.setLightConfirmInfo(result);
                confirmLendV2Resp.setNextStepInfo(ConfirmLendNextStep.LIGHT_CONFIRM_TOOLTIP);
                return confirmLendV2Resp;
            }
        }

        return null;
    }


    private boolean needShowLight(LendMatchBo lendMatchBo, ConfirmLendV2Req req) {
        List<cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo> bankInfoBos = lendMatchBo.getBanksInfo().stream().filter(cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo::isEnable).collect(Collectors.toList());
        for (cn.caijiajia.hbloandeal.service.lendv3.bo.BankInfoBo bankInfoBo : bankInfoBos) {
            String assetBank = cacheService.getAssetBank(req.getLoanLifeToken());
            Integer availableLimit = LendAmountUtils.floorBai(bankInfoBo.getAvailableLimit());
            if (assetBank.equals(bankInfoBo.getBank())) {
                if (availableLimit - req.getLendAmount() > 500) {
                    return true;
                }
            } else {
                if (availableLimit > 500) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 验证动码；
     *
     * @param seqNo seqNo；
     * @param vcode 验证码；
     */
    public VerifyVCodeResp verifyVcode(String seqNo, String vcode, String loanLifeToken, boolean needSendLog) {
        try {
            String token = lendV2CacheService.getMobileChangeVcodeInfo(seqNo);
            if (switchConfigService.protocolSignSwitch() && vcodeHandleService.hbvCodeSend(VCodeVerifyInput.builder().seqNo(seqNo).build())) {
                // 为后续反欺诈做完成兜底动码的输入项
                lendV2CacheService.cacheHBVerifyCode("1", loanLifeToken);
                // 借款提交兜底vcode发码验证
                flowTraceProxyUtil.getBean(this.getClass()).lendVcodeVerfiy(seqNo, vcode, ParameterThreadLocal.getUid(), loanLifeToken);
            } else if (loanLifeToken.equals(token)) {
                // 反欺诈更换手机号vcode发码验证
                Map<String, String> params = new HashMap<>(8);
                String mobile = signAgreementService.getRegisterMobile();
                params.put("mobile", mobile);
                params.put("seqNo", seqNo);
                params.put("vcode", vcode);
                vcodeDelegator.verifyCode(params);
                SupplementLoanLogExample updateExample = new SupplementLoanLogExample();
                updateExample.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
                SupplementLoanLog supplementLoanLog = new SupplementLoanLog();
                supplementLoanLog.setCodeSuppTime(new Date());
                supplementLoanLogMapper.updateByExampleSelective(supplementLoanLog, updateExample);
            } else {
                if (lendV2CardService.isPaymentEngine(seqNo)) {
                    return cardService.paymentEngineCodeVerify(VCodeVerifyInput.builder()
                            .seqNo(seqNo)
                            .vcode(vcode)
                            .banks(cacheService.getAssetBank(loanLifeToken))
                            .loanLifeToken(loanLifeToken)
                            .build());
                } else {
                    hbloandealLoanMapService.securityLendVcodeVerify(() -> cardService.signCardVCodeVerify(VcodeVerifyReq.builder()
                            .seqNo(seqNo)
                            .vcode(vcode)
                            .banks(cacheService.getAssetBank(loanLifeToken))
                            .loanLifeToken(loanLifeToken)
                            .build()), ParameterThreadLocal.getUid(), loanLifeToken);
                }
            }
        } catch (Exception e) {
            lendPrepositionRecordService.lendConfirmVCodeRecord(DateUtil.convert2Str(new Date(), DateUtil.NYRSFM), "0", loanLifeToken, true);
            log.warn("更新验证动码修改手机号错误", e);
            throw e;
        }
        lendPrepositionRecordService.lendConfirmVCodeRecord(DateUtil.convert2Str(new Date(), DateUtil.NYRSFM), "1", loanLifeToken, needSendLog);
        return null;
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_SECURITYLEND_VCODE_VERIFY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lendVcodeVerfiy(String seqNo, String vcode, @FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String loanLifeToken) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        vcodeHandleService.vCodeVerify(VCodeVerifyInput.builder().seqNo(seqNo).vcode(vcode).build());
    }

    public ConfirmLendV2Resp obtainConfirmLendV2Resp(String loanLifeToken, ConfirmLendV2Req req) {
        Map<String, Map<String, String>> confirmLendMsg = configs.getConfirmLendMsg();
        String assetBank = cacheService.getAssetBank(loanLifeToken);
        String assetProductId = cacheService.getAssetProductId(loanLifeToken);
        Integer lendAmount = req.getLendAmount();
        Integer stage = req.getStage();
        InsureLendReq insureLendReq = req.getInsureLendReq();
        TyingLendReq tyingBoParams = req.getTyingBoParams();
        String lendCardId = req.getLendCardId();
        // 拼装返回数据；
        ConfirmLendV2Resp resp = new ConfirmLendV2Resp();
        resp.setStatusTitle(confirmLendMsg.get(DEFAULT).get("title"));
        resp.setDescribe(confirmLendMsg.get(DEFAULT).get("describe"));
        List<ItemBo> itemBos = confirmLendService.buildItemBo(lendAmount, stage, insureLendReq, tyingBoParams, lendCardId, assetBank, assetProductId);
        resp.setItemBoList(itemBos);
        resp.setBottomText(configs.getLendConfirmBottomText());
        // ----------start 借款提交时，进行重新签约协议支付路由(资方+还呗)-----------
        //  借款提交时，进行重新签约协议支付路由(资方+还呗+支付宝)
        ResignButtonInfo resignButtonInfo;
        if (switchConfigService.signEntryPreLendResultSwitch(SwitchConfigService.SIGN_ENTRY_HEAVY_LIGHT_LEND_RESULT_SWITCH)) {
            // 协议签约入口引导新流程 (轻重同一个)
            resignButtonInfo = dealNewResign(req);
        } else {
            resignButtonInfo = dealOldResign(req);
        }
        resp.setResignButtonInfo(resignButtonInfo);
        // ----------end 借款提交时，进行重新签约协议支付路由(资方+还呗)-----------
        return resp;
    }

    private InsureLendReq buildInsureLendReq(ConfirmLendV2Req confirmLendReq) {
        InsureLendReq insureLendReq = confirmLendReq.getInsureLendReq();
        TyingLendReq tyingLendReq = confirmLendReq.getTyingBoParams();
        if (tyingLendReq != null && tyingLendReq.getTyingToken() != null) {
            InsureLendReq.InsureInfo insureInfo = new InsureLendReq.InsureInfo();
            insureInfo.setAmount(tyingLendReq.getAmount());
            insureInfo.setInsureName(tyingLendReq.getTyingName());
            if (insureLendReq == null) {
                insureLendReq = InsureLendReq.builder()
                        .insureCodeList(Lists.newArrayList(tyingLendReq.getTyingCode()))
                        .insureContentList(Lists.newArrayList(insureInfo))
                        .insureToken(tyingLendReq.getTyingToken())
                        .orderNo(tyingLendReq.getOrderNo())
                        .transLogId(tyingLendReq.getTransLogId()).build();
            } else {
                insureLendReq.getInsureCodeList().add(tyingLendReq.getTyingCode());
                insureLendReq.getInsureContentList().add(insureInfo);
            }
        }
        return insureLendReq;
    }


    /**
     * @param confirmLendV2Req 借款提交请求参数
     */
    public void saveConfirmLendRecord(ConfirmLendV2Req confirmLendV2Req) {
        LendConfirmRecord lendConfirmRecord = new LendConfirmRecord();
        String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
        LendCacheInfo lendCacheInfo = cacheService.obtainCacheDataNullable(loanLifeToken);
        if (StringUtils.isEmpty(lendCacheInfo.getAssetBank()) || StringUtils.isEmpty(lendCacheInfo.getAssetProductId())) {
            lendCacheInfo.setAssetBank(lendV2CacheService.getAssetBank(loanLifeToken));
            lendCacheInfo.setAssetProductId(lendV2CacheService.getBizType(loanLifeToken));
        }
        lendConfirmRecord.setUid(confirmLendV2Req.getUid());
        lendConfirmRecord.setAssetBank(lendCacheInfo.getAssetBank());
        lendConfirmRecord.setAssetProductId(lendCacheInfo.getAssetProductId());
        lendConfirmRecord.setBusinessType(lendCacheInfo.getBizType());
        lendConfirmRecord.setLendAmount(confirmLendV2Req.getLendAmount());
        lendConfirmRecord.setLendCardId(confirmLendV2Req.getLendCardId());
        lendConfirmRecord.setRepayCardId(confirmLendV2Req.getRepayCardId());
        lendConfirmRecord.setLoanLifeToken(loanLifeToken);
        lendConfirmRecord.setRepaymentWayType(confirmLendV2Req.getRepaymentWayType());
        lendConfirmRecord.setStage(confirmLendV2Req.getStage());
        lendConfirmRecord.setLendPurpose(confirmLendV2Req.getLendPurposeLabel());
        lendConfirmRecord.setLendType(lendCacheInfo.getTryLendV2Info().getLendType());
        lendConfirmRecord.setVersion(ParameterThreadLocal.getIv().toString());
        setLendLocation(lendConfirmRecord, confirmLendV2Req);
        String couponId = confirmLendV2Req.getCouponId();
        if (StringUtils.isNotEmpty(couponId) && !CommonConstants.NO_USE_COUPON.equals(couponId)) {
            lendConfirmRecord.setCouponId(couponId);
        }
        Map<String, Object> extendMap = Maps.newHashMap();
        if (MapUtils.isNotEmpty(confirmLendV2Req.getUserProfessionMap())) {
            String userProfession = confirmLendV2Req.getUserProfessionMap().values().iterator().next();
            extendMap.put("userProfession", userProfession);
            lendConfirmRecord.setExtend(JSONObject.toJSONString(extendMap));
        }
        lendConfirmRecordMapper.insertSelective(lendConfirmRecord);
    }


    /**
     * @param lendConfirmRecord
     * @param confirmLendV2Req
     */
    private void setLendLocation(LendConfirmRecord lendConfirmRecord, ConfirmLendV2Req confirmLendV2Req) {
        String locationSelected = confirmLendV2Req.getLendLocationLabel();
        String loanLifeToken = confirmLendV2Req.getLoanLifeToken();
        if (StringUtils.isBlank(locationSelected)) {
            return;
        }
        //兜底开关
        if (configs.getCompatibilitySwitch() != 1) {
            lendConfirmRecord.setLocation(locationSelected);
        } else {
            boolean checkResult = lendLocationService.checkSaveLocationInfo(locationSelected, loanLifeToken, LendTypeEnum.LOAN.name());
            if (checkResult) {
                lendConfirmRecord.setLocation(locationSelected);
            }
        }
    }


    /**
     * 是否需要人脸判断
     *
     * @param loanLifeToken
     * @return
     */
    public boolean needFaceIdentify(String uid, String loanLifeToken, String lendCardId) {
        LendCacheInfo lendCacheInfo = cacheService.obtainCacheDataNullable(loanLifeToken);

        if (AppVersionConfig.supported(AppVersionEnum.QHJT_FACE_DEDUCT, configs)
                && specialAssertNeedFaceIdentify(cacheService.getAssetProductId(loanLifeToken))) {
            return true;
        }

        if (StringUtils.isEmpty(lendCacheInfo.getAssetBank()) || StringUtils.isEmpty(lendCacheInfo.getAssetProductId())) {
            lendCacheInfo.setAssetBank(lendV2CacheService.getAssetBank(loanLifeToken));
            lendCacheInfo.setAssetProductId(lendV2CacheService.getAssetProductId(loanLifeToken));
        }
        //人脸识别-日志监控
        lendAlarmRecordService.sendConfirmFaceMetricsLogger(uid, lendCacheInfo.getAssetBank(), ParameterThreadLocal.getIv());
        if (assetBankConfigService.needFaceIdentify(lendCacheInfo.getAssetBank(), lendCacheInfo.getAssetProductId())
                && AppVersionConfig.supported(AppVersionEnum.QHJT_FACE_DEDUCT, configs)) {
            // 客户中心sdk迁移
            UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);
            CardBo cardBo = cardDelegator.getCardsByCardId(lendCardId);
            try {
                LendNeedFaceDetectResp lendNeedFaceDetectResp = lendEngineFeignClient.needFaceDetect(LendNeedFaceDetectReq.builder()
                        .uid(uid)
                        .bank(lendCacheInfo.getAssetBank())
                        .assetId(lendCacheInfo.getAssetProductId())
                        .idNumber(userRealInfo.getCertificateNo())
                        .openBank(cardBo.getBankName())
                        .userMobile(userRealInfo.getMobile())
                        .userName(userRealInfo.getUname())
                        .cardNo(cardBo.getCardNo())
                        .build());
                return BooleanUtils.isTrue(lendNeedFaceDetectResp.getNeedFaceDetect());
            } catch (Exception e) {
                log.warn("获取是否人脸异常,uid:{}", uid);
            }
        }
        return false;
    }


    // 中原分润是否需要人脸
    public boolean specialAssertNeedFaceIdentify(String assertId) {
        log.info("资方 {} 判断是否需要人脸", assertId);
        List<String> specialBanks = configs.getSpecialFaceAssertConfig();
        return specialBanks.contains(assertId);
    }


    public LendConfirmRequest buildConfirmRequest(ConfirmLendV2Req req) {
        String loanLifeToken = req.getLoanLifeToken();
        LendConfirmRequest confirmRequest = new LendConfirmRequest();
        confirmRequest.setUid(req.getUid());
        confirmRequest.setLendLocationLabel(req.getLendLocationLabel());
        String bizType = cacheService.getBizType(loanLifeToken);
        confirmRequest.setBizType(bizType);
        confirmRequest.setLendSource(tryLendV4Manage.buildLendSource());
        if (req.getLoanLifeToken() != null) {
            confirmRequest.setBizSerial(loanLifeToken);
        } else {
            confirmRequest.setBizSerial(UUID.randomUUID().toString());
        }
        confirmRequest.setLendCardId(req.getLendCardId());
        String assetBank = cacheService.getAssetBank(loanLifeToken);
        String assetProductId = cacheService.getAssetProductId(loanLifeToken);
        confirmRequest.setAssetBank(assetBank);
        confirmRequest.setAssetProductId(assetProductId);
        confirmRequest.setLendAmount(req.getLendAmount());
        confirmRequest.setStage(req.getStage());
        String lendType = lendV2CacheService.getLendType(loanLifeToken);
        confirmRequest.setLendType(lendType);
        String fundLendMode = lendV2CacheService.queryFundLendMode(loanLifeToken);
        confirmRequest.setFundLendMode(fundLendMode);
        if (MapUtils.isNotEmpty(req.getLendPurposeMap())) {
            confirmRequest.setLendPurpose(req.getLendPurposeMap().get(assetBank));
        }
        confirmRequest.setSkipVcode(true);
        confirmRequest.setRepayCardId(LoandealUtils.nvl(req.getRepayCardId(), req.getLendCardId()));
        confirmRequest.setCouponId(Optional.ofNullable(req.getCouponId()).filter(e -> !"0".equals(e)).orElse(null));
        confirmRequest.setNewRouteFlag(true);
        String loanFundMode = lendV2CacheService.queryLoanFundMode(loanLifeToken);
        confirmRequest.setLoanFundMode(loanFundMode); //资金模式

        //灵活还款需求后-优先判断le路由返回的
        String productCd = loanProductCdService.buildProductCd(loanLifeToken);
        if (StringUtil.isNotEmpty(productCd)) {
            confirmRequest.setProductCd(productCd);
        }
        Map<String, Object> params = Maps.newHashMap();

        //构建bizTypeTag
        buildBizTypeTagForConfirm(loanLifeToken, req.getRepaymentWayType(), params, confirmRequest, req);

        //构建保险信息
        buildInsureInfo(req, params, confirmRequest);

        //大地保险需要传协议时间
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (specialBanks.contains(assetBank)) {
            params.put("agrSignTime", cacheService.queryLandBankCacheDate());
        }
        //构建用户职业信息
        if (1 == lendUpgradeConfigs.getOccupationOptimizeGrayConfig()) {
            buildUserOccupation(req);
        } else {
            buildUserOccupation(req, assetBank, params);
        }

        //个人信息精简需求--> 婚姻、收入、公司
        try {
            personalInformationService.saveApplySupplementInLend(req);
        } catch (Exception e) {
            log.info("借款确认-保存个人信息精简异常:{}", req, e);
        }
        params.put("assetBank", req.getAssetBank());
        params.put("remoteAddr", ParameterThreadLocal.getRemoteAddr());

        //众安保险-回溯码
        if (StringUtil.isNotEmpty(req.getBacktrackingCode())) {
            params.put("backtrackingCode", req.getBacktrackingCode());
        }
        //轻资产-借款居住地
        String location = lendV2CacheService.queryLightLocationH5(loanLifeToken, assetBank);
        if (StringUtil.isNotEmpty(location)) {
            params.put("lightLendLocationAddress", location);
        }

        // 可用期数
        List<Integer> enableStages = lendV2CacheService.queryEnableStages(loanLifeToken);
        if (CollectionUtils.isNotEmpty(enableStages)) {
            params.put("enableStages", enableStages);
        }
        confirmRequest.setExtField(params);
        //对公账户相关
        if (BooleanUtils.isTrue(req.isCorporatePaymentFlag())) {
            confirmRequest.setCorporatePaymentFlag(req.isCorporatePaymentFlag());
            confirmRequest.setCorporateCardInfoBo(req.getCorporateCardInfoBo());
        }
        return confirmRequest;
    }

    public LendConfirmResponse requestLendConfirm(ConfirmLendV2Req req) {
        LendConfirmErrorFlagBo errorFlag = LendConfirmErrorFlagBo.builder().alreadyUse(false).build();
        try {
            // 保存代理地址信息
            saveIpv6ProxyInfo(req);
            // 请求le提交接口
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);
            // 为借款倒计时提交的记录打上生成订单号的标记
            OrderNoProduceTag(req);
            // 记录借款操作日志表
            recordLendOperation(response, req.getLoanLifeToken());
            // 状态失败异常处理
            confirmResponseStatus(response, req, errorFlag);
            // 错误码处理
            dealLendConfirmErrorCode(response, req.getLoanLifeToken(), errorFlag);
            return response;
        } catch (Exception e) {
            log.info("requestLendConfirm-error:", e);
            //下游返回200且失败的情况下，不再重复记录失败原因
            if (BooleanUtils.isFalse(errorFlag.getAlreadyUse())) {
                if (e instanceof HttpClientException) {
                    Integer errCode = ((HttpClientException) e).getErrorResponse().getCode();
                    lendPrepositionRecordService.lendConfirmInterceptRecord(lendPrepositionRecordService.buildErrorMsg(e, null), req.getLoanLifeToken(), true, String.valueOf(errCode));
                } else {
                    lendPrepositionRecordService.lendConfirmInterceptRecord(lendPrepositionRecordService.buildErrorMsg(e, null), req.getLoanLifeToken(), true, String.valueOf(422));
                }
            }
            // 这里没有code码话术映射，直接使用le的错误描述
            throw new CjjClientException(422, ExceptionUtils.analysisHttpClientExceptionMessage(e.getMessage(), e));
        }
    }


    private void dealLendConfirmErrorCode(LendConfirmResponse response, String loanLifeToken, LendConfirmErrorFlagBo errorFlag) {
        errorFlag.setAlreadyUse(true);
        Integer respCode = response.getRespCode();
        String respMsg = response.getRespMsg();
        if (respCode == 200 || EQUITY_HOLD_CODE.equals(respCode)) {
            // 200代表成功，102014088代表用户存在权益hold单子，不抛异常，给用户返回引导购买弹窗提示toast
            return;
        }
        Map<String, String> errorCodeConfig = configs.getLendConfirmErrorCodeConfig();
        if (MapUtils.isEmpty(errorCodeConfig)) {
            return;
        }
        String msg = errorCodeConfig.get(String.valueOf(respCode));
        if (StringUtil.isNullOrEmpty(msg)) {
            msg = errorCodeConfig.get("default");
        }
        if (102044080 == response.getRespCode()) {
            if (StringUtil.isNotEmpty(respMsg)) {
                String withdrawAmtLimitStr = String.valueOf(JSON.parseObject(respMsg).get("withdrawAmtLimit"));
                msg = String.format(msg, MoneyUtil.fenInteger2YuanBigDecimal(Integer.valueOf(withdrawAmtLimitStr)).toString());
            }
        }
        //发日志监控
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(LogMonitorUtil.LOAN_CONFIRM_LIMIT_CHECK_EXCEPTION, jsonMap);
        //记录前置表
        lendPrepositionRecordService.lendConfirmInterceptRecord(msg, loanLifeToken, true, String.valueOf(respCode));
        throw new CjjClientException(respCode, msg);
    }

    private void OrderNoProduceTag(ConfirmLendV2Req req) {
        if (StringUtils.isEmpty(req.getBizSerial())) {
            return;
        }
        LendSubmitPlanExample lendSubmitPlanExample = new LendSubmitPlanExample();
        lendSubmitPlanExample.createCriteria().andBizSerialEqualTo(req.getBizSerial());
        LendSubmitPlan lendSubmitPlan = new LendSubmitPlan();
        lendSubmitPlan.setOrderNoTag(1);
        lendSubmitPlanMapper.updateByExampleSelective(lendSubmitPlan, lendSubmitPlanExample);
    }


    /**
     * 保存代理地址信息
     *
     * @param req confirmLend客户端请求
     */
    public void saveIpv6ProxyInfo(ConfirmLendV2Req req) {
        // 网络加速代理随机需求
        try {
            String cacheZoneProxyTagV2 = cacheService.getCacheZoneProxyTagV2(req.getUid());
            log.info("网络加速代理随机缓存标识:{}", cacheZoneProxyTagV2);
            if (StringUtils.isNotEmpty(cacheZoneProxyTagV2)) {
                cacheService.deleteCacheZoneProxyTagV2(req.getUid());
                if (1 != req.getPreLendProxy()) {
                    String assetBank = cacheService.getAssetBank(req.getLoanLifeToken());
                    log.info("网络加速代理随机资方:{}", assetBank);
                    lendIpProxyInsert(req, cacheZoneProxyTagV2, proxyLendService.queryRandomIp(assetBank));
                    return;
                }
            }
        } catch (Exception e) {
            log.error("保存随机网络代理地址异常");
        }
        String cacheZoneProxyTag = cacheService.getCacheZoneProxyTag(req.getUid());
        if (StringUtils.isEmpty(cacheZoneProxyTag)) {
            return;
        }
        //客户端走代理兜底逻辑，存储地址肯定不对直接返回即可
        if (req.isProxyDefault()) {
            cacheService.deleteCacheZoneProxyTag(req.getUid());
            lendIpProxyInsert(req, "proxyDefault", null);
            return;
        }

        //获取代理地址检查地址后存储数据
        String remoteAddress = ParameterThreadLocal.getRemoteAddr();
        log.info("借款网络代理remoteAddress地址:{},uid:{}", remoteAddress, req.getUid());
        //服务端lend_ip_proxy落表前进行判断，为以下任何一个开头的则落表，否则不需要落表
        if (ipv6AddressCheck(remoteAddress)) {
            lendIpProxyInsert(req, cacheZoneProxyTag, remoteAddress);
        } else {
            lendIpProxyInsert(req, "ipv6CheckNotThrough", remoteAddress);
        }
        cacheService.deleteCacheZoneProxyTag(req.getUid());
    }

    public void lendIpProxyInsert(ConfirmLendV2Req req, String zoneProxyTag, String remoteAddress) {
        String assetBank = req.getAssetBank();
        if (StringUtils.isBlank(assetBank) && req.getPreLendProxy() != 1) {
            assetBank = cacheService.getAssetBank(req.getLoanLifeToken());
        }
        LendIpProxy lendIpProxy = new LendIpProxy();
        lendIpProxy.setUid(req.getUid());
        lendIpProxy.setLoanLifeToken(req.getLoanLifeToken());
        lendIpProxy.setIpv6(remoteAddress);
        lendIpProxy.setAssetBank(assetBank);
        lendIpProxy.setProxyCode(zoneProxyTag);
        lendIpProxy.setPreLendProxy(req.getPreLendProxy());
        lendIpProxyMapper.insertSelective(lendIpProxy);
    }

    /**
     * 服务端lend_ip_proxy落表前进行判断，为以下任何一个开头的则落表，否则不需要落表
     *
     * @param remoteAddress 网络
     * @return
     */
    private boolean ipv6AddressCheck(String remoteAddress) {
        List<String> remoteAddressListConfig = configs.getRemoteAddressListConfig();
        return remoteAddressListConfig.stream().anyMatch(remoteAddress::startsWith);
    }


    public void dealCacheConvenientLendResult(ConfirmLendV2Req req) {
        // 极速借款二期：删除风险捞回缓存
        cacheService.deletePreciseRecoveryResult(req.getUid());
        // 极速借款三期：尝试删除借款拒绝缓存
        cacheService.deleteLendFailResultForConvenient(req.getUid());
        // 一期灰度
        boolean convenientGray = 1 == configs.getConvenientLendGray() && featureHubConvenient(req.getUid());
        // 二期灰度
        boolean convenientV2Gray = 1 == configs.getConvenientV2LendGray() && featureHubConvenientV2(req.getUid());
        // 三期灰度
        boolean convenientV3Gray = convenientV3Gray(req.getScene());
        if (convenientGray || convenientV2Gray || convenientV3Gray) {
            //完成借款订单，缓存当前时间: 重资产
            cacheService.cacheCompletionLendOrderTime(req.getUid());
            //清除弹框频率缓存-极速借款需求
            cacheService.deleteConvenientResult(req.getUid());
            //极速借款-借款订单生成后缓存当前订单的资方
            cacheService.cacheConvenientResultBank(req.getUid(), cacheService.getAssetBank(req.getLoanLifeToken()));
        }
    }

    /**
     * 极速借款标签灰度
     */
    public boolean featureHubConvenient(String uid) {
        try {
            List<String> convenientFeatureHubList = configs.getConvenientFeatureHubList();
            if (CollectionUtils.isEmpty(convenientFeatureHubList)) {
                return true;
            }
            List<Map<String, String>> featureHubData = featureHubLendService.getFeatureValues(uid, convenientFeatureHubList, configs.getConvenientFeatureHubTime());
            for (Map<String, String> map : featureHubData) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    if (convenientFeatureHubList.contains(entry.getKey()) && "1".equals(entry.getValue())) {
                        return true;
                    }

                }
            }
            return false;
        } catch (Exception e) {
            log.info("极速借款标签灰度异常:{}", uid);
        }
        return true;
    }

    /**
     * 极速借款v2 标签灰度
     */
    public boolean featureHubConvenientV2(String uid) {
        try {
            List<String> convenientFeatureHubList = configs.getConvenientV2FeatureHubList();
            if (CollectionUtils.isEmpty(convenientFeatureHubList)) {
                return true;
            }
            List<Map<String, String>> featureHubData = featureHubLendService.getFeatureValues(uid, convenientFeatureHubList, configs.getConvenientFeatureHubTime());
            for (Map<String, String> map : featureHubData) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    if (convenientFeatureHubList.contains(entry.getKey()) && "1".equals(entry.getValue())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.info("极速借款v2标签灰度异常:{}", uid);
        }
        return true;
    }

    /**
     * 构建bizType
     * 1 电销在线借款
     * 2 随借随还 / 灵活还款
     * 3 借款降额
     * 4 轻资产预借款
     * 5 极速借款
     *
     * @param loanLifeToken    借款生命周期
     * @param repaymentWayType 还款方式
     * @param params           借款确认-扩展字段
     * @param confirmRequest   借款确认请求
     */
    private void buildBizTypeTagForConfirm(String loanLifeToken, String repaymentWayType, Map<String, Object> params, LendConfirmRequest confirmRequest, ConfirmLendV2Req req) {
        String bizTypeTag = null;
        // 电销在线借款标识
        if (BooleanUtils.isTrue(lendV2CacheService.queryOnLineLendFlag(loanLifeToken))) {
            bizTypeTag = BizTypeTagCode.CALLBOX.name();
        }
        // 随借随还改造 && 灵活还款改造
        boolean isFreeOrAny = RepaymentMethodEnum.isRepayAny(repaymentWayType) || RepaymentMethodEnum.isRepayFree(repaymentWayType);
        if (isFreeOrAny) {
            if (StringUtil.isNullOrEmpty(bizTypeTag)) {
                bizTypeTag = repaymentWayType;
            } else {
                bizTypeTag = bizTypeTag + "," + repaymentWayType;
            }
        }
        // 借款降额
        if (BooleanUtils.isTrue(lendV2CacheService.queryLendReduceLimitMessage(loanLifeToken))) {
            if (StringUtil.isNullOrEmpty(bizTypeTag)) {
                bizTypeTag = BizTypeTagCode.REDUCE_ABLE.name();
            } else {
                bizTypeTag = bizTypeTag + "," + BizTypeTagCode.REDUCE_ABLE.name();
            }
        }
        // 轻资产预借款未开户
        Boolean hasOpen = lendV2CacheService.queryLightPreLoanHasOpen(loanLifeToken);
        if (BooleanUtils.isFalse(hasOpen)) {
            if (StringUtil.isNullOrEmpty(bizTypeTag)) {
                bizTypeTag = BizTypeTagCode.LIGHT_ACCOUNT_MISSING.name();
            } else {
                bizTypeTag = bizTypeTag + "," + BizTypeTagCode.LIGHT_ACCOUNT_MISSING.name();
            }
        }
        // 极速借款
        String convenientSceneTag = buildConvenientSceneTag(req, repaymentWayType, isFreeOrAny, loanLifeToken);
        if (StringUtil.isNotEmpty(convenientSceneTag)) {
            if (StringUtil.isNullOrEmpty(bizTypeTag)) {
                bizTypeTag = convenientSceneTag;
            } else {
                bizTypeTag = bizTypeTag + "," + convenientSceneTag;
            }
        }
        // 连续借款
        if (StringUtil.isNotEmpty(req.getParentLoanLifeToken()) && !req.getParentLoanLifeToken().equals(req.getLoanLifeToken())) {
            if (StringUtil.isNullOrEmpty(bizTypeTag)) {
                bizTypeTag = BizTypeTagCode.CONTINUE_LEND.name();
            } else {
                bizTypeTag = bizTypeTag + "," + BizTypeTagCode.CONTINUE_LEND.name();
            }
        }
        if (StringUtil.isNotEmpty(bizTypeTag)) {
            confirmRequest.setBizTypeTag(bizTypeTag);
            params.put("bizTypeTag", bizTypeTag);
        }
    }

    private String buildConvenientSceneTag(ConfirmLendV2Req req, String repaymentWayType, boolean isFreeOrAny, String loanLifeToken) {
        if (null != req.getScene()) {
            if (LendSchemeSceneEnum.isConvenientLend(req.getScene().name())) {
                // 极速三期
                if (LendSchemeSceneEnum.isConvenientLendV3(req.getScene())) {
                    if (BooleanUtils.isNotTrue(isFreeOrAny)) {
                        return BizTypeTagCode.QUICK_LEND_V4.name() + "," + repaymentWayType;
                    } else {
                        return BizTypeTagCode.QUICK_LEND_V4.name();
                    }
                }
                String messageType = lendV2CacheService.queryConvenientLendMessageType(loanLifeToken);
                // 极速一期
                if (StringUtil.isNullOrEmpty(messageType)) {
                    if (BooleanUtils.isNotTrue(isFreeOrAny)) {
                        return BizTypeTagCode.QUICK_LEND.name() + "," + repaymentWayType;
                    } else {
                        return BizTypeTagCode.QUICK_LEND.name();
                    }
                    // 极速二期 - 风险精准捞回
                } else if (ConvenientBizSceneEnum.isPreciseRecovery(messageType)) {
                    if (BooleanUtils.isNotTrue(isFreeOrAny)) {
                        return BizTypeTagCode.QUICK_LEND_V2.name() + "," + repaymentWayType;
                    } else {
                        return BizTypeTagCode.QUICK_LEND_V2.name();
                    }
                    // 极速二期 - 借款结果资方拒绝
                } else if (ConvenientBizSceneEnum.isLendCapital(messageType)) {
                    if (BooleanUtils.isNotTrue(isFreeOrAny)) {
                        return BizTypeTagCode.QUICK_LEND_V3.name() + "," + repaymentWayType;
                    } else {
                        return BizTypeTagCode.QUICK_LEND_V3.name();
                    }
                }
            }
        }
        return null;
    }


    /**
     * 构建保险信息
     *
     * @param req            借款确认请求
     * @param params         借款确认-扩展字段
     * @param confirmRequest 借款确认请求
     */
    private void buildInsureInfo(ConfirmLendV2Req req, Map<String, Object> params, LendConfirmRequest confirmRequest) {
        InsureLendReq insureLendReq = buildInsureLendReq(req);
        if (insureLendReq != null) {
            params.put("insureLendReq", insureLendReq);
        }
        if (StringUtils.isNotEmpty(req.getLoanLifeToken())) {
            params.put("loanLifeToken", req.getLoanLifeToken());
        }
        if (BooleanUtils.isTrue(cacheService.getTryLendV2Req(req.getLoanLifeToken()).getLendV3Switch())) {
            params.put("routeVersion", LendRouteVersionEnum.V3.name());
            confirmRequest.setNewRouteFlag(false);
        } else {
            params.put("lendV2Flag", "1");
        }
    }

    /**
     * 构建用户职业信息
     *
     * @param req       借款确认请求
     * @param assetBank 资方bank
     * @param params    借款确认-扩展字段
     */
    private void buildUserOccupation(ConfirmLendV2Req req, String assetBank, Map<String, Object> params) {
        StringBuffer profession = new StringBuffer();
        if (MapUtils.isNotEmpty(req.getUserProfessionMap())) {
            HashMap<String, String> userProfessionMap = req.getUserProfessionMap();
            for (Map.Entry<String, String> entry : userProfessionMap.entrySet()) {
                profession.append(entry.getValue());
            }
        }
        if (MapUtils.isNotEmpty(configs.getUserOccupationConfig()) && CollectionUtils.isNotEmpty(configs.getUserOccupationConfig().get(assetBank))) {
            List<UserOccupationBo> userOccupationBoList = configs.getUserOccupationConfig().get(assetBank);
            if (StringUtils.isNotBlank(profession)) {
                params.put("job", profession);
                userOccupationService.saveUserOccupation(req.getUid(), userOccupationBoList.stream()
                                .filter(userOccupationBo -> profession.toString().equals(userOccupationBo.getOccupationDesc())).findFirst().orElse(new UserOccupationBo())
                        , req.getLoanLifeToken());
            } else {
                //走到此逻辑代码里，默认认为试算页面不展示职业信息，代表用户之前借款有选择过职业信息，并且保存到了客户中心
                String userOccupationCode = userOccupationService.getUserOccupation(req.getUid());
                //异常场景兜底
                if (StringUtil.isNullOrEmpty(userOccupationCode)) {
                    List<String> defaultCodes = configs.getOccupationRandomDefaultCode();
                    UserOccupationBo userOccupationBo1 = userOccupationBoList.stream()
                            .filter(userOccupationBo -> defaultCodes.get((int) (Math.random() * defaultCodes.size())).equals(userOccupationBo.getOccupationCode())).findFirst().orElse(new UserOccupationBo());
                    log.warn("构建职业信息走到兜底逻辑:当前资方-{},UserOccupationBo-{}", assetBank, JSON.toJSONString(userOccupationBo1));
                    params.put("job", userOccupationBo1.getOccupationDesc());
                } else {
                    UserOccupationBo userOccupationBo1 = userOccupationBoList.stream()
                            .filter(userOccupationBo -> userOccupationCode.equals(userOccupationBo.getOccupationCode())).findFirst().orElse(new UserOccupationBo());
                    params.put("job", userOccupationBo1.getOccupationDesc());
                }
            }
        }
    }

    private void confirmResponseStatus(LendConfirmResponse response, ConfirmLendV2Req req, LendConfirmErrorFlagBo errorFlag) {
        if (LoanAuditStatusEnum.REJECT.name().equals(response.getLoanAuditStatus()) ||
                LoanAuditStatusEnum.CANCEL.name().equals(response.getLoanAuditStatus()) ||
                LoanAuditStatusEnum.FAIL.name().equals(response.getLoanAuditStatus())) {
            errorFlag.setAlreadyUse(true);
            //借款失败，提示借款失败
            lendPrepositionRecordService.lendConfirmResultRecord(null, null, "0", null, req.getLoanLifeToken(), true);
            lendPrepositionRecordService.lendConfirmInterceptRecord(response.getLoanAuditStatus(), req.getLoanLifeToken(), true, "422");
            //对客户话术
            String msg = response.getRefuseReason() == null ? ErrorResponseConstants.LEND_CONFIRM_TRADE_ORDER_ERROR_MSG : response.getRefuseReason();
            throw new CjjClientException(ErrorResponseConstants.LEND_CONFIRM_TRADE_ORDER_ERROR_CODE, msg);
        }
    }


    /**
     * 获取极速借款三期总灰度
     *
     * @param scene 场景
     * @return
     */
    public boolean convenientV3Gray(LendSchemeSceneEnum scene) {
        if (null == scene) {
            return false;
        }
        if (LendSchemeSceneEnum.isRepayResultPage(scene.name())) {
            return LoanDealConfigsUtil.queryConfiguration(lendUpgradeConfigs.getConvenientV4RepayLendGray(), Integer.class) == 1;
        } else if (LendSchemeSceneEnum.isCreditLimitPage(scene.name())) {
            return LoanDealConfigsUtil.queryConfiguration(lendUpgradeConfigs.getConvenientV4CreditLendGray(), Integer.class) == 1;
        }
        return false;
    }

    /**
     * 记录第四步借款确认操作日志
     *
     * @param loanLifeToken 借款生命周期
     */
    private void recordLendOperation(LendConfirmResponse response, String loanLifeToken) {
        try {
            if (null == response || null == response.getOrderNo()) {
                return;
            }
            lendOperationRecordService.dealConfirm(loanLifeToken);
        } catch (Exception e) {
            log.warn("记录第四步借款确认-借款操作日志表异常", e);
        }
    }

    /**
     * 构建用户职业信息
     * <p>
     * {""3": "办事人员和有关人员"}
     *
     * @param req 借款确认请求
     */
    private void buildUserOccupation(ConfirmLendV2Req req) {
        StringBuffer profession = new StringBuffer();
        if (MapUtils.isNotEmpty(req.getUserProfessionMap())) {
            req.getUserProfessionMap().forEach((k, v) -> profession.append(v));
        }
        List<UserOccupationBo> userOccupationBos = lendUpgradeConfigs.getUserOccupationOptimizeConfig();
        if (CollectionUtils.isEmpty(userOccupationBos)) {
            log.error("简易业务配置未配置职业信息: bizSerial-{}", req.getLoanLifeToken());
        }
        if (StringUtils.isEmpty(profession)) {
            return;
        }
        // 用户选择了职业信息
        UserOccupationBo occupationBo = userOccupationBos.stream()
                .filter(userOccupationBo -> profession.toString().equals(userOccupationBo.getOccupationDesc()))
                .findFirst().orElse(new UserOccupationBo());
        // 通过ac进行保存职业信息
        userOccupationService.saveUserOccupation(req.getUid(), occupationBo, req.getLoanLifeToken());
    }
}
