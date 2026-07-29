package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.applycenter.common.bo.QCloudFaceDataBo;
import cn.caijiajia.applycenter.common.bo.apply.ImageInfoBO;
import cn.caijiajia.applycenter.common.constant.InfoCollectSceneEnum;
import cn.caijiajia.applycenter.common.constant.InfoSupplerEnum;
import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.req.JudgeNeedFaceRecognizeReq;
import cn.caijiajia.applycenter.common.req.supplement.SaveFaceInfoReq;
import cn.caijiajia.applycenter.common.resp.JudgeNeedFaceRecognizeResp;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.contract.common.constant.ContractDealStatusEnum;
import cn.caijiajia.contract.common.constant.ContractReconSourceEnum;
import cn.caijiajia.contract.common.req.ContractReconSubmitReq;
import cn.caijiajia.contract.common.resp.ContractReconResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.QuerySnapshotsReq;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.BuryingPoint;
import cn.caijiajia.hbloandeal.aspect.AgreementParamType;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.configs.RebuildPbcAgreementPopConfigs;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.AsyncBuildAgreementParamsBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.enums.AgreementEmailReconEnum;
import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;
import cn.caijiajia.hbloandeal.configuration.BankFaceIdentifyConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.lend.req.FaceIdentifyReq;
import cn.caijiajia.hbloandeal.lend.resp.*;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.AsyncBuildAgreementReq;
import cn.caijiajia.hbloandeal.lend.v4.AgreementEmailReq;
import cn.caijiajia.hbloandeal.lend.v4.AgreementEmailResp;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.correlation.CorrelationService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.utils.crypto.Base64Utils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_LENDRATEIRR;

/**
 * @author shehong
 * @date 2019/6/12
 */

@Service
@Slf4j
public class FaceIdentifyService {

    public static final String A = "a";
    @Autowired
    private DecisionflowFeignClient decisionflowDelegator;

    @Value("${aws.s3.bucketName.applycenter}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private ExceptionCommonService exceptionCommonService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private CorrelationService correlationService;

    @Autowired
    private UnionLoanService unionLoanService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private BusinessSupplementRecordService recordService;

    @Autowired
    private CreditCoreDelegator creditCoreDelegator;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private ContractFeignClient contractFeignClient;

    @Autowired
    private PersonalInformationService personalInformationService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Autowired
    private MagicService magicService;


    public static final String FACE_IDENTIFY_CACHE_KEY_SUFFIX = "_faceIdentify";

    private static ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);

    /**
     * 查询人行授权协议
     *
     * @param assetBank 资金方
     * @return LicenseAgreementResp
     */
    public LicenseAgreementResp queryLicenseAgreement(String assetBank) {
        Map<String, PbcAgreementPopBo> licenseAgreementMap = configs.getPbcAgreementPopConfig();
        PbcAgreementPopBo licenseAgreement = null;
        if (StringUtils.isBlank(assetBank)) {
            licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        } else {
            String[] assetBanks = assetBank.split(",");
            List<String> assetBankList = new ArrayList<>();
            Collections.addAll(assetBankList, assetBanks);
            assetBankList = assetBankList.stream().distinct().collect(Collectors.toList());
            for (String bank : assetBankList) {
                if (licenseAgreementMap.get(bank) != null) {
                    licenseAgreement = licenseAgreementMap.get(bank);
                    if (licenseAgreementMap.get(bank).getShowAgreement()) {
                        break;
                    }
                }
            }
            if (licenseAgreement == null) {
                licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
            }
        }

        List<PbcAgreementPopBo.AgreementBo> agreementBoList = licenseAgreement.getAgreementList();
        List<LicenseAgreementResp.CheckBoxInfo.AgreementInfo> agreementList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(agreementBoList)) {
            for (PbcAgreementPopBo.AgreementBo agreementBo : agreementBoList) {
                LicenseAgreementResp.CheckBoxInfo.AgreementInfo agreementInfo = LicenseAgreementResp.CheckBoxInfo.AgreementInfo.builder()
                        .agreementName(agreementBo.getAgreementName())
                        .agreementUrl(agreementBo.getAgreementUrl())
                        .isOldLendProtocol(agreementBo.getIsOldLendProtocol())
                        .build();
                agreementList.add(agreementInfo);
            }
        }
        LicenseAgreementResp.CheckBoxInfo checkBoxInfo = LicenseAgreementResp.CheckBoxInfo.builder()
                .defaultCheck(licenseAgreement.getDefaultCheck())
                .checkDesc(licenseAgreement.getCheckDesc())
                .tipForUnchecked(licenseAgreement.getTipForUnchecked())
                .agreementList(agreementList)
                .build();
        if (BooleanUtils.isNotTrue(licenseAgreement.getShowAgreement())) {
            return LicenseAgreementResp.builder()
                    .needPop(false)
                    .checkBoxInfo(checkBoxInfo)
                    .popContractInfo(null)
                    .build();
        }
        LicenseAgreementResp.PopContractInfo.AgreementPop agreementPop = LicenseAgreementResp.PopContractInfo.AgreementPop.builder()
                .needCountDown(licenseAgreement.getNeedCountDown())
                .countDownTimes(licenseAgreement.getCountDownTimes())
                .popButtonName(licenseAgreement.getPopButtonName())
                .protocolUrl(licenseAgreement.getProtocolUrl())
                .title(licenseAgreement.getTitle())
                .build();
        ArrayList<LicenseAgreementResp.PopContractInfo.AgreementPop> list = Lists.newArrayList(agreementPop);
        LicenseAgreementResp.PopContractInfo popContractInfo = LicenseAgreementResp.PopContractInfo.builder()
                .popContractBeanList(list)
                .build();
        return LicenseAgreementResp.builder()
                .needPop(licenseAgreement.getShowAgreement())
                .checkBoxInfo(checkBoxInfo)
                .popContractInfo(popContractInfo)
                .build();
    }


    /**
     * 根据资金方获取配置 - 借款提交
     *
     * @param assetBanks    资金方
     * @param loanLifeToken 借款生命周期
     * @param uid           用户id
     * @param amount        借款金额
     * @param stage         分期
     * @return licenseAgreement
     */
    public PbcAgreementPopBo queryAgreementConfigInLendSubmit(String assetBanks, String loanLifeToken, String uid, Integer amount, Integer stage) {
        PbcAgreementPopBo pbcAgreementPopBo = queryAgreementConfig(assetBanks, loanLifeToken);
        try {
            //强制阅读-取资方协议列表
            List<String> showAgreementBankList = configs.getShowAgreementBankList();
            if (CollectionUtils.isEmpty(showAgreementBankList)) {
                return pbcAgreementPopBo;
            }
            List<String> assetBankList = new ArrayList<>();
            Collections.addAll(assetBankList, assetBanks.split(","));
            assetBankList = assetBankList.stream().distinct().collect(Collectors.toList());
            for (String bank : assetBankList) {
                if (showAgreementBankList.contains(bank)) {
                    //实时调用资方接口，获取协议更新覆盖
                    PreLendApplyResp resp = unionLoanService.preLend(UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(amount).bank(bank).stage(stage).build());
                    pbcAgreementPopBo.setProtocolUrl(resp.getPopupProtocolUrl());
                }
            }
        } catch (Exception e) {
            log.info("实时调用资方接口，获取协议更新异常:{}", loanLifeToken);
        }
        return pbcAgreementPopBo;
    }

    /**
     * 根据资金方获取配置
     *
     * @param assetBanks 资金方
     * @return licenseAgreement
     */
    public PbcAgreementPopBo queryAgreementConfig(String assetBanks, String loanLifeToken) {
        Map<String, PbcAgreementPopBo> licenseAgreementMap = configs.getPbcAgreementPopConfig();
        return getPbcAgreementPopBo(assetBanks, licenseAgreementMap, loanLifeToken);
    }

    /**
     * @param assetBanks
     * @param licenseAgreementMap
     * @return
     */
    public PbcAgreementPopBo getPbcAgreementPopBo(String assetBanks, Map<String, PbcAgreementPopBo> licenseAgreementMap, String loanLifeToken) {
        PbcAgreementPopBo licenseAgreement = null;

        if (StringUtils.isEmpty(assetBanks)) {
            return licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        }

        List<String> assetBankList = new ArrayList<>();
        Collections.addAll(assetBankList, assetBanks.split(","));
        assetBankList = assetBankList.stream().distinct().collect(Collectors.toList());

        for (String bank : assetBankList) {
            if (licenseAgreementMap.get(bank) != null) {
                licenseAgreement = licenseAgreementMap.get(bank);
                if (configs.getLightLendAgreement().get(bank) != null) {
                    licenseAgreement.getAgreementList().add(configs.getLightLendAgreement().get(bank));
                }
                if (licenseAgreement.getShowAgreement()) {
                    break;
                }
            }
        }

        if (licenseAgreement == null) {
            licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        }

        // 借款环节人行协议强制阅读改造 http://wiki.caijj.net/pages/viewpage.action?pageId=193881713
        rebuildPbcAgreementPopBo(licenseAgreement, loanLifeToken,false);

        return licenseAgreement;
    }

    /**
     * 借款环节人行协议强制阅读改造
     *
     * @param licenseAgreement
     */
    public void rebuildPbcAgreementPopBo(PbcAgreementPopBo licenseAgreement, String loanLifeToken, boolean pupopAgreementBetterSwitch) {

        if (!switchConfigService.judgeLendPbcAgreementPopupSwitch() || !HbloandealConstants.HEAVY.equals(lendV2CacheService.getAccountType(loanLifeToken))) {
            return;
        }
        RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = configs.getRebuildPbcAgreementPopConfigs();
        // 重庆小贷人行征信逻辑判断
        boolean needSignPeopleCredit = faceIdentifyService.queryNeedPeopleCreditByTrialScheme(loanLifeToken, rebuildPbcAgreementPopConfigs);

        // 中禾信人行征信逻辑判断
        boolean needZhx = rebuildPbcAgreementPopConfigs.getNeedZhx();

        // 重新组装协议列表
        rebuildPbcAgreementPop(needSignPeopleCredit, needZhx, licenseAgreement, rebuildPbcAgreementPopConfigs, pupopAgreementBetterSwitch);
    }

    /**
     * 缓存重庆人行协议强弹标识
     */
    public boolean queryNeedPeopleCreditByTrialScheme(String loanLifeToken, RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs) {
        Boolean needPeopleCreditByCache = lendV2CacheService.getNeedPeopleCreditByCache(loanLifeToken);
        if (null == needPeopleCreditByCache) {
            // 重庆小贷人行征信逻辑判断
            needPeopleCreditByCache = judgeNeedSignPeopleCredit(rebuildPbcAgreementPopConfigs);
            lendV2CacheService.cacheNeedPeopleCreditByTrialScheme(loanLifeToken, needPeopleCreditByCache);
        }
        return needPeopleCreditByCache;
    }

    /**
     * 重新组装协议列表
     *
     * @param needSignPeopleCredit
     * @param needZhx
     * @param licenseAgreement
     */
    private void rebuildPbcAgreementPop(boolean needSignPeopleCredit, boolean needZhx, PbcAgreementPopBo licenseAgreement, RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs, boolean agreementBetterSwitch) {
        // 如果资方，中禾信，重庆小贷都不需要
        if (!licenseAgreement.getShowAgreement() && !needSignPeopleCredit && !needZhx) {
            return;
        }
        // 二合一
        PbcAgreementPopBo.AgreementBo agreementBo = null;
        if (needSignPeopleCredit && needZhx) {
            agreementBo = rebuildPbcAgreementPopConfigs.getPeopleCreditAndZhxAgreementBo();
            licenseAgreement.setNeedPeopleCredit(true);
            licenseAgreement.setTitle(rebuildPbcAgreementPopConfigs.getTitle());
        }
        // 中禾信
        if (needZhx && !needSignPeopleCredit) {
            agreementBo = rebuildPbcAgreementPopConfigs.getZhxAgreementBo();
            licenseAgreement.setNeedPeopleCredit(true);
            licenseAgreement.setTitle(rebuildPbcAgreementPopConfigs.getTitle());
        }
        // 重庆小贷
        if (!needZhx && needSignPeopleCredit) {
            agreementBo = rebuildPbcAgreementPopConfigs.getPeopleCreditAgreementBo();
            licenseAgreement.setNeedPeopleCredit(true);
            licenseAgreement.setTitle(rebuildPbcAgreementPopConfigs.getTitle());
        }
        if (Objects.nonNull(agreementBo)) {
            licenseAgreement.getAgreementList().add(agreementBo);
            if (BooleanUtils.isTrue(agreementBetterSwitch) && StringUtils.isNotBlank(agreementBo.getAgreementUrl())) {
                licenseAgreement.setProtocolUrl(agreementBo.getAgreementUrl());
            }
        }

        // 其他场景下协议都需要强弹
        licenseAgreement.setNeedCheckBox(false);
        licenseAgreement.setShowAgreement(true);
    }

    /**
     * 重庆小贷人行征信逻辑判断
     *
     * @param rebuildPbcAgreementPopConfigs
     * @return
     */
    public boolean judgeNeedSignPeopleCredit(RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs) {
        boolean needSignPeopleCredit;
        try {
            QuerySnapshotsReq querySnapshotsReq = QuerySnapshotsReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .templateCodes(rebuildPbcAgreementPopConfigs.getNeedQueryTemplateCodes())
                    .build();
            List<SnapshotResponse> snapshotResponseList = esignFeignDelegator.querySnapshotsInfo(querySnapshotsReq);
            if (CollectionUtils.isEmpty(snapshotResponseList)) {
                needSignPeopleCredit = true;
            } else {
                Date latestSignTim = snapshotResponseList.stream()
                        .sorted(Comparator.comparing(SnapshotResponse::getSealTime).reversed())
                        .map(SnapshotResponse::getSealTime)
                        .findFirst()
                        .orElseGet(Date::new);
                needSignPeopleCredit = DateUtil.getDiffDays(latestSignTim, new Date()) > rebuildPbcAgreementPopConfigs.getPeopleCreditSignDays();
            }
        } catch (Exception e) {
            needSignPeopleCredit = true;
        }
        return needSignPeopleCredit;
    }

    /**
     * 查询资金方特殊的借款协议
     *
     * @param assetBanks 资金方
     * @return LicenseAgreementResp.CheckBoxInfo
     */
    public AssetLoanAgreementResp queryAssetLoanAgreement(String assetBanks, String loanLifeToken) {
        PbcAgreementPopBo licenseAgreement = queryAgreementConfig(assetBanks, loanLifeToken);
        List<PbcAgreementPopBo.AgreementBo> agreementBoList = licenseAgreement.getAgreementList();
        List<AssetLoanAgreementResp.AgreementInfo> agreementList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(agreementBoList)) {
            for (PbcAgreementPopBo.AgreementBo agreementBo : agreementBoList) {
                AssetLoanAgreementResp.AgreementInfo agreementInfo = AssetLoanAgreementResp.AgreementInfo.builder()
                        .agreementName(agreementBo.getAgreementName())
                        .agreementUrl(agreementBo.getAgreementUrl())
                        .build();
                agreementList.add(agreementInfo);
            }
        }
        return AssetLoanAgreementResp.builder()
                .defaultCheck(licenseAgreement.getDefaultCheck())
                .checkDesc(licenseAgreement.getCheckDesc())
                .tipForUnchecked(licenseAgreement.getTipForUnchecked())
                .agreementList(agreementList)
                .build();
    }

    /**
     * 构建资方借款协议(极速借款/试算老流程)
     *
     * @param lendType
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @return
     */
    public AssetLoanAgreementResp obtainAssetLoanAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                                           String bizType, Integer lendAmount, Integer stage,
                                                           String lendCardNo, String repayCardNo, String assetId) {
        // 协议老流程
        if (switchConfigService.asyncBuildAgreementSwitch(assetBank)) {
            // 异步获取协议信息
            return asyncBuildAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId);
        } else {
            // 同步获取协议信息
            return syncBuildAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId);
        }
    }

    /**
     * 异步构建协议 fix借款试算 提交获取协议慢的问题
     *
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @return
     */
    public AssetLoanAgreementResp asyncBuildAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                                      String bizType, Integer lendAmount, Integer stage,
                                                      String lendCardNo, String repayCardNo, String assetId) {
        // 协议异步获取redisKey
        String asyncAgreementKey = loanLifeToken + stage + lendAmount;

        // 缓存基础参数，防止后续从缓存拿不到协议需要实时获取
        cacheAsyncBuildAgreementParams(AsyncBuildAgreementParamsBo.builder()
                .assetBank(assetBank).assetId(assetId).bizType(bizType)
                .lendAmount(lendAmount).lendCardNo(lendCardNo)
                .loanLifeToken(loanLifeToken).repayCardNo(repayCardNo)
                .stage(stage).uid(uid).lendType(lendType).build(), asyncAgreementKey);

        // 获取协议基础信息
        PbcAgreementPopBo licenseAgreement = faceIdentifyService.queryAgreementConfig(assetBank, loanLifeToken);

        // 组装协议信息，异步处理
        AssetLoanAgreementResp assetLoanAgreementResp = lendMatchManage.buildAssetLoanAgreementLendV3(licenseAgreement);
        startBuildAgreement(lendType, uid, loanLifeToken, assetBank,
                bizType, lendAmount, stage,
                lendCardNo, repayCardNo, assetId,
                asyncAgreementKey, licenseAgreement, assetLoanAgreementResp);
        assetLoanAgreementResp.setNeedAsyncAgreement(true);
        assetLoanAgreementResp.setAsyncAgreementKey(asyncAgreementKey);
        return assetLoanAgreementResp;
    }

    /**
     * 缓存异步获取协议的参数信息
     *
     * @param asyncBuildAgreementParamsBo
     */
    public void cacheAsyncBuildAgreementParams(AsyncBuildAgreementParamsBo asyncBuildAgreementParamsBo, String asyncAgreementKey) {
        String asyncBuildAgreementParamsKey = "Params_" + asyncAgreementKey;
        cacheService.set(asyncBuildAgreementParamsKey, JSON.toJSONString(asyncBuildAgreementParamsBo), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
    }

    /**
     * 开启异步组装协议线程
     *
     * @param lendType
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @param asyncAgreementKey
     */
    private void startBuildAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                     String bizType, Integer lendAmount, Integer stage,
                                     String lendCardNo, String repayCardNo, String assetId,
                                     String asyncAgreementKey, PbcAgreementPopBo licenseAgreement, AssetLoanAgreementResp assetLoanAgreementResp) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        AssetLoanAgreementResp finalAssetLoanAgreementResp = assetLoanAgreementResp;
        executorService.execute(() -> {
            log.info("开启异步线程缓存协议信息:{},{},{}", uid, loanLifeToken, assetBank);
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            // 组装协议信息
            AsyncBuildAgreementResp asyncBuildAgreementResp = dealAsyncBuildAgreementResp(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId, licenseAgreement, finalAssetLoanAgreementResp);
            // 放入缓存
            cacheService.set(asyncAgreementKey, JSON.toJSONString(asyncBuildAgreementResp), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        });
    }

    /**
     * 处理构建协议信息
     *
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @param licenseAgreement
     * @param assetLoanAgreementResp
     * @return
     */
    private AsyncBuildAgreementResp dealAsyncBuildAgreementResp(String lendType, String uid, String loanLifeToken, String assetBank, String bizType, Integer lendAmount, Integer stage, String lendCardNo, String repayCardNo, String assetId, PbcAgreementPopBo licenseAgreement, AssetLoanAgreementResp assetLoanAgreementResp) {

        // 获取资方协议信息
        UnionLoanReq unionLoanReq = UnionLoanReq.builder()
                .uid(uid)
                .loanLifeToken(loanLifeToken)
                .amount(lendAmount)
                .bank(assetBank)
                .stage(stage)
                .lendType(lendType)
                .lendCardId(lendCardNo)
                .build();
        PreLendApplyResp preLendApplyResp = unionLoanService.getOrFlashPreLendApplyResp(unionLoanReq);

        // 替换协议(拿到最终的借款协议)
        replaceAgreementUrl(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount,
                stage, lendCardNo, repayCardNo, assetId, preLendApplyResp.getUrl(),
                assetLoanAgreementResp);

        List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
        if (licenseAgreement.getShowAgreement()) {
            popContractBeanList = getPbcAgreements(licenseAgreement, preLendApplyResp, assetBank);
        }
        // 处理强弹协议内容
        return AsyncBuildAgreementResp.builder()
                .assetLoanAgreement(assetLoanAgreementResp)
                .pbcAgreement(PbcAgreementResp.builder().popContractBeanList(popContractBeanList).build())
                .build();
    }

    @NotNull
    private List<PbcAgreementResp.PbcAgreement> getPbcAgreements(PbcAgreementPopBo pbcAgreementPopBo, PreLendApplyResp preLendApplyResp, String assetBank) {
        List<String> showAgreementBankList = configs.getShowAgreementBankList();
        List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
        boolean replaceUrl = CollectionUtils.isNotEmpty(showAgreementBankList) && showAgreementBankList.contains(assetBank) && Objects.nonNull(preLendApplyResp) && StringUtils.isNotBlank(preLendApplyResp.getPopupProtocolUrl());
        if (replaceUrl) {
            pbcAgreementPopBo.setProtocolUrl(preLendApplyResp.getPopupProtocolUrl());
        }
        if (pbcAgreementPopBo != null && pbcAgreementPopBo.getShowAgreement()) {
            PbcAgreementResp.PbcAgreement pbcAgreement = PbcAgreementResp.PbcAgreement.builder()
                    .countDownTimes(pbcAgreementPopBo.getCountDownTimes())
                    .needCountDown(pbcAgreementPopBo.getNeedCountDown())
                    .popButtonName(pbcAgreementPopBo.getPopButtonName())
                    .title(pbcAgreementPopBo.getTitle())
                    .protocolUrl(pbcAgreementPopBo.getProtocolUrl())
                    .build();
            popContractBeanList.add(pbcAgreement);
        }
        return popContractBeanList;
    }

    /**
     * 同步构建协议信息
     *
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @return
     */
    @NotNull
    public AssetLoanAgreementResp syncBuildAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                                     String bizType, Integer lendAmount, Integer stage,
                                                     String lendCardNo, String repayCardNo, String assetId) {
        // 马上联合贷触发轻资产联合借款协议
        String assetProtocolUrl = null;
        UnionLoanReq unionLoanReq = UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(lendAmount).bank(assetBank).stage(stage).lendType(lendType).lendCardId(lendCardNo).build();
        if (configs.getUnionLendV2Switch() == 1) {
            assetProtocolUrl = unionLoanService.getAssetProtocolUrl(unionLoanReq);
        }
        if (StringUtils.isEmpty(assetProtocolUrl)) {
            assetProtocolUrl = getAssetProtocolUrl(unionLoanReq);
        }
        AssetLoanAgreementResp assetLoanAgreementResp;

        /**借款3.0*/
        if (configs.getLendV3Gray() == 1) {
            PbcAgreementPopBo licenseAgreement = faceIdentifyService.queryAgreementConfig(assetBank, loanLifeToken);
            assetLoanAgreementResp = lendMatchManage.buildAssetLoanAgreementLendV3(licenseAgreement);
        } else {
            assetLoanAgreementResp = queryAssetLoanAgreement(assetBank, loanLifeToken);
        }
        // 替换协议
        replaceAgreementUrl(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId, assetProtocolUrl, assetLoanAgreementResp);

        return assetLoanAgreementResp;
    }

    /**
     * 协议信息替换
     *
     * @param lendType
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param bizType
     * @param lendAmount
     * @param stage
     * @param lendCardNo
     * @param repayCardNo
     * @param assetId
     * @param assetProtocolUrl
     * @param assetLoanAgreementResp
     */
    private void replaceAgreementUrl(String lendType, String uid, String loanLifeToken, String assetBank,
                                     String bizType, Integer lendAmount, Integer stage,
                                     String lendCardNo, String repayCardNo, String assetId,
                                     String assetProtocolUrl, AssetLoanAgreementResp assetLoanAgreementResp) {
        List<AssetLoanAgreementResp.AgreementInfo> agreementList = assetLoanAgreementResp.getAgreementList();
        if (CollectionUtils.isNotEmpty(agreementList)) {
            for (AssetLoanAgreementResp.AgreementInfo agreementInfo : agreementList) {
                //从assetLoanAgreementResp来的新增的轻资产协议地址不要改url
                if (StringUtils.isNotEmpty(assetProtocolUrl) && getLightLendAgreementName(agreementInfo, assetBank)) {
                    agreementInfo.setAgreementUrl(assetProtocolUrl);
                    continue;
                }
                String agreementUrl = agreementInfo.getAgreementUrl();
                if (StringUtils.isNotBlank(agreementUrl)) {
                    agreementInfo.setAgreementUrl(buildLendProtocolParam(lendType, agreementUrl, assetBank, bizType,
                            lendAmount, stage, lendCardNo, repayCardNo, uid, loanLifeToken, assetId, AgreementParamType.STATIC));
                } else {
                    log.info("agreementUrl为空,uid:{},AgreementInfo:{}", ParameterThreadLocal.getUid(), JSON.toJSONString(agreementInfo));
                }
            }
        }
    }

    /**
     * 新增的轻资产协议地址不要改变
     *
     * @param agreementInfo
     * @param assetBank
     * @return
     */
    private boolean getLightLendAgreementName(AssetLoanAgreementResp.AgreementInfo agreementInfo, String assetBank) {
        if (configs.getLightLendAgreement().get(assetBank) == null) {
            return true;
        }
        return !(agreementInfo.getAgreementName().equals(configs.getLightLendAgreement().get(assetBank).getAgreementName()));
    }

    public AssetOpenAccountAgreement obtainAssetOpenAccountAgreement(String assetBank) {
        // 特殊资方列表:此次针对大地保险
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (specialBanks.contains(assetBank)) {
            //新增底部协议：此次针对大地保险
            AssetOpenAccountAgreement openAccountAgreement = new AssetOpenAccountAgreement();
            Map<String, LandAgreementBo> landAgreementMap = configs.getTrialSchemeLandAgreement();
            if (MapUtils.isEmpty(landAgreementMap)) {
                return null;
            }
            LandAgreementBo landAgreementBo = landAgreementMap.get(assetBank);
            if (null == landAgreementBo) {
                return null;
            }
            List<AssetOpenAccountAgreement.AgreementInfo> agreementInfoList = Lists.newArrayList();
            landAgreementBo.getAgreementList().stream().forEach(agreementBo -> {
                AssetOpenAccountAgreement.AgreementInfo agreementInfo = new AssetOpenAccountAgreement.AgreementInfo();
                agreementInfo.setAgreementName(agreementBo.getAgreementName());
                agreementInfo.setAgreementUrl(agreementBo.getAgreementUrl());
                agreementInfoList.add(agreementInfo);
            });
            openAccountAgreement.setAgreementList(agreementInfoList);
            openAccountAgreement.setCheckDesc(landAgreementBo.getCheckDesc());
            return openAccountAgreement;
        }
        return null;
    }

    /**
     * 借款协议拼装参数；
     * 1，借款2.0，借款协议的参数由服务端拼装；
     * 2，部分因为用户操作产生的参数，由客户端继续拼接；
     *
     * @param lendType      借款类型
     * @param agreementUrl  原协议地址
     * @param assetBank     资方包
     * @param bizType       业务类型
     * @param lendAmount    借款金额
     * @param stage         分期
     * @param lendCardId    借入卡号
     * @param repayCardId   还款卡号
     * @param uid           用户编码
     * @param loanLifeToken 借款生命周期
     * @param assetId       资产ID
     * @param paramType     参数类型
     * @return 拼装后的协议
     */
    public String buildLendProtocolParam(String lendType, String agreementUrl, String assetBank, String bizType,
                                         Integer lendAmount, Integer stage, String lendCardId, String repayCardId,
                                         String uid, String loanLifeToken, String assetId, AgreementParamType paramType) {
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "bank", assetBank);
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "useStep", "LOAN_STEP");
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "businessType", bizType);
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendType", lendType);
        if (1 == configs.getLendAgreementAddGray()) {
            if (StringUtil.isNotEmpty(assetId)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "assetId", assetId);
            }
            //增加productCd字段(灵活还款需求后-优先判断le路由返回的)
            String productCd = lendV2CacheService.queryFreeRepayProductCd(loanLifeToken);
            if (StringUtil.isNotEmpty(productCd)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "productCd", productCd);
            }
        }
        String lendAmountStr = String.valueOf(lendAmount);
        //android版本协议金额单位为元，IOS版本协议金额单位为分，做兼容
        if (!AgreementParamType.FORCE.equals(paramType)) {
            if (A.equals(ParameterThreadLocal.getOs())) {
                lendAmountStr = TradeUtils.fenInteger2YuanBigDecimal(lendAmount).toString();
            }
        }
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "principle", lendAmountStr);
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "stage", String.valueOf(stage));

        if (!agreementUrl.contains("protocolTrigger")) {
            if (BusinessTypeEnum.CASH.name().equals(bizType)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "protocolTrigger", "LOAN_CASH_STEP");
            } else if (BusinessTypeEnum.HUGE_LOAN.name().equals(bizType)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "protocolTrigger", "HUGE_LOAN");
            } else if (BusinessTypeEnum.BUSINESS_LOAN.name().equals(bizType)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "protocolTrigger", "BUSINESS_LOAN");
            } else {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "protocolTrigger", "");
            }
        }

        if (StringUtils.isNotBlank(lendCardId)) {
            CardBo lendCard = cardDelegator.getCardsByCardId(lendCardId);
            if (Objects.nonNull(lendCard)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendCardNo", lendCard.getCardNo());
                List<String> agreementBankNameList = configs.getAgreementBankNameListConfig();
                if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.get(0).equals("ALL")) {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendCardName", lendCard.getBankName());
                } else if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.contains(assetBank)) {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendCardName", lendCard.getBankName());
                } else {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendCardName", lendCard.getCardName());
                }
            }
        }

        if (StringUtils.isNotBlank(repayCardId)) {
            CardBo repayCard = cardDelegator.getCardsByCardId(repayCardId);
            if (Objects.nonNull(repayCard)) {
                agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "repayCardNo", repayCard.getCardNo());
                List<String> agreementBankNameList = configs.getAgreementBankNameListConfig();
                if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.get(0).equals("ALL")) {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "repayCardName", repayCard.getBankName());
                } else if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.contains(assetBank)) {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "repayCardName", repayCard.getBankName());
                } else {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "repayCardName", repayCard.getCardName());
                }
            }
        }

        //众安保险需要
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (CollectionUtils.isNotEmpty(specialBanks) && specialBanks.contains(assetBank)) {
            Map<String, BigDecimal> landBankRateMap = lendV2CacheService.queryLandBankCacheRate(uid);
            if (org.apache.commons.collections4.MapUtils.isNotEmpty(landBankRateMap)) {
                BigDecimal discountRate = landBankRateMap.get(LAND_BANK_RATE_CASH_LENDRATEIRR);
                if (discountRate != null) {
                    agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "discountRate", discountRate.toString());
                }

            }
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "amount", String.valueOf(lendAmount));
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendToken", loanLifeToken);
        }
        //轻资产需要展示多资方协议but不从资金获取的资方
        List<String> moreAgreementLightBanks = configs.getMoreAgreementLightBanks();
        if (CollectionUtils.isNotEmpty(moreAgreementLightBanks) && moreAgreementLightBanks.contains(assetBank)) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "amount", String.valueOf(lendAmount));
        }
        //断直连模式
        String businessModel = lendV2CacheService.queryBusinessModel(loanLifeToken);
        if (StringUtil.isNotEmpty(businessModel)) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "businessModel", businessModel);
        }
        //资金担保模式
        String fundGuaranteeMode = lendV2CacheService.queryFundGuaranteeMode(loanLifeToken);
        if (StringUtil.isNotEmpty(fundGuaranteeMode)) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "fundGuaranteeMode", fundGuaranteeMode);
        }

        // 借款用途
        String choosePurpose = lendV2CacheService.queryChoosePurpose(loanLifeToken);
        if (StringUtil.isNotEmpty(choosePurpose)) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "loanUsage", choosePurpose);
        }

        // 资金成本
        String irrPreposition = lendV2CacheService.queryCapitalIRRPreposition(loanLifeToken);
        if (StringUtil.isNotEmpty(irrPreposition)) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "feeRate", irrPreposition);
        }
        return agreementUrl;
    }

    /**
     * 查询人行弹框协议
     *
     * @param assetBanks 资金方
     * @return LicenseAgreementResp
     */
    @BuryingPoint(type = UserLendBehaviorStepEnum.PBC_AGREEMENT)
    public PbcAgreementResp queryPbcAgreement(String assetBanks, Integer stage, Integer amount, String loanLifeToken, String uid) {
        PbcAgreementPopBo licenseAgreement = queryAgreementConfigInLendSubmit(assetBanks, loanLifeToken, uid, amount, stage);
        List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
        if (licenseAgreement != null && licenseAgreement.getShowAgreement()) {
            PbcAgreementResp.PbcAgreement pbcAgreement = PbcAgreementResp.PbcAgreement.builder()
                    .countDownTimes(licenseAgreement.getCountDownTimes())
                    .needCountDown(licenseAgreement.getNeedCountDown())
                    .popButtonName(licenseAgreement.getPopButtonName())
                    .title(licenseAgreement.getTitle())
                    .protocolUrl(licenseAgreement.getProtocolUrl())
                    .build();
            popContractBeanList.add(pbcAgreement);
            return PbcAgreementResp.builder().popContractBeanList(popContractBeanList).build();
        }
        return null;
    }

    /**
     * 是否需要人脸识别
     *
     * @param assetBank 资金方
     * @return NeedFaceIdentifyResp
     */
    @BuryingPoint(type = UserLendBehaviorStepEnum.FACE_IDENTIFY)
    public NeedFaceIdentifyResp needFaceIdentify(String assetBank, String loanLifeToken) {
        String faceIdentifyAssetBankKey = loanLifeToken + FACE_IDENTIFY_CACHE_KEY_SUFFIX;
        String faceIdentifyAssetBank = cacheService.get(faceIdentifyAssetBankKey);
        //获取业务补件流水记录
        BusinessSupplementRecord record = recordService.queryRecord();
        if (StringUtils.isBlank(assetBank) || assetBank.equals(faceIdentifyAssetBank)) {
            record.setEnTerFaceIdentityTimes(1);
            recordService.storageRecord(record);
            log.info("人脸识别-资方为空，assetBank:{},faceIdentifyAssetBank:{}", assetBank, faceIdentifyAssetBank);
            return NeedFaceIdentifyResp.builder().needFaceIdentify(false).build();
        }

        BankFaceIdentifyConfig bankFaceIdentifyConfig = configs.getBankFaceIdentifyConfig();
        Map<String, FaceIdentifyPopBo> popMap = configs.getFaceIdentifyPopConfig();
        FaceIdentifyPopBo faceIdentifyPopBo;
        boolean needFace = false;
        String[] assetBanks = assetBank.split(",");
        List<String> assetBankList = new ArrayList<>();
        Collections.addAll(assetBankList, assetBanks);
        assetBankList = assetBankList.stream().distinct().collect(Collectors.toList());
        String uid = ParameterThreadLocal.getUid();
        NeedFaceIdentifyResp resp = null;
        String resultBank = null;

        for (String bank : assetBankList) {
            BankFaceIdentifyConfig.BankFaceIdentify bankFaceIdentify = bankFaceIdentifyConfig.getBankFaceIdentifyMap().get(bank);
            if (bankFaceIdentify != null) {
                faceIdentifyPopBo = popMap.get(bank);
                if (faceIdentifyPopBo == null) {
                    continue;
                }
                needFace = true;
                resultBank = bank;
                resp = NeedFaceIdentifyResp.builder()
                        .infoSupplier(bankFaceIdentify.getSupplier())
                        .assetId(bank)
                        .toastContent(faceIdentifyPopBo.getToastContent())
                        .needHalfScreenPop(faceIdentifyPopBo.getNeedHalfScreenPop())
                        .halfScreenPop(NeedFaceIdentifyResp.HalfScreenPop.builder()
                                .popButtonName(faceIdentifyPopBo.getPopButtonName())
                                .popContent(faceIdentifyPopBo.getPopContent())
                                .imageUrl(faceIdentifyPopBo.getPopImageUrl())
                                .title(faceIdentifyPopBo.getPopTitle())
                                .build())
                        .failPop(NeedFaceIdentifyResp
                                .FailPop.builder().failContent(faceIdentifyPopBo.getFailContent())
                                .failLeftButtonName(faceIdentifyPopBo.getFailLeftButtonName())
                                .failRightButtonName(faceIdentifyPopBo.getFailRightButtonName()).build())
                        .needFaceIdentify(true)
                        .build();
                log.info("人脸识别-resp：{}", JSON.toJSONString(resp));
                break;
            }
        }
        if (!needFace) {
            log.info("不需要进行人脸识别；");
            return NeedFaceIdentifyResp.builder().needFaceIdentify(false).build();
        }
        boolean needFaceDetect = false;

        //是否改用魔方调用方式
        needFaceDetect = buildValueByMagic(resultBank, bankFaceIdentifyConfig, uid, resp);
        if (!needFaceDetect) {
            return NeedFaceIdentifyResp.builder().needFaceIdentify(false).build();
        }

        log.info("人脸识别-响应结果：{}", JSON.toJSONString(resp));
        return resp;
    }


    /**
     * 判断是否需要人脸识别
     */
    private boolean buildTencentParam(String uid, NeedFaceIdentifyResp resp) {
        if (configs.getTencentFaceAssetList().contains(resp.getAssetId()) || InfoSupplerEnum.FACE_QCLOUD.name().equals(resp.getInfoSupplier())) {
            UserApplyInfo userApplyInfo = userApplyInfoDelegator.getUserApplyInfo(uid);
            JudgeNeedFaceRecognizeResp judgeNeedFaceRecognizeResp = applyCenterFeignClient.judgeNeedFaceRecognize(JudgeNeedFaceRecognizeReq.builder()
                    .uid(uid)
                    .name(userApplyInfo.getName())
                    .idNo(userApplyInfo.getIdentificationNo())
                    .mobile(userApplyInfo.getMobile())
                    .infoCollectScene(InfoCollectSceneEnum.LEND_FOR_QCLOUD_FACE)
                    .build());

            if (Boolean.TRUE.equals(judgeNeedFaceRecognizeResp.getNeedFaceRecognition())) {
                resp.setNonce(judgeNeedFaceRecognizeResp.getQCloudFacePreData().getNonceStr());
                resp.setSign(judgeNeedFaceRecognizeResp.getQCloudFacePreData().getSign());
                resp.setOrderNo(judgeNeedFaceRecognizeResp.getQCloudFacePreData().getOrderNo());
                resp.setFaceId(judgeNeedFaceRecognizeResp.getQCloudFacePreData().getFaceId());
                resp.setLivingType(judgeNeedFaceRecognizeResp.getQCloudFacePreData().getLivingType());
                resp.setInfoSupplier(judgeNeedFaceRecognizeResp.getSupplier().name());
                resp.setMobile(userApplyInfo.getMobile());
                resp.setApiVersion("1.0.0");
                resp.setInfoSupplier(InfoSupplerEnum.FACE_QCLOUD.name());
            }
            return Boolean.TRUE.equals(judgeNeedFaceRecognizeResp.getNeedFaceRecognition());
        }
        return true;
    }

    /**
     * 提交人脸识别资料
     *
     * @param faceIdentifyReq 人脸识别资料
     */
    public void faceIdentify(FaceIdentifyReq faceIdentifyReq) {
        checkFaceIdentifyReq(faceIdentifyReq);
        String uid = faceIdentifyReq.getUid();
        String assetId = faceIdentifyReq.getAssetId();
        String loanLifeToken = faceIdentifyReq.getLoanLifeToken();
        if (StringUtils.isEmpty(assetId)) {
            assetId = lendV2CacheService.getAssetBank(loanLifeToken);
        }
        SaveFaceInfoReq saveFaceInfoReq = new SaveFaceInfoReq();
        saveFaceInfoReq.setUid(uid);
        saveFaceInfoReq.setSupplementScene(CommonConstants.SUPPLEMENT_SCENE);
        saveFaceInfoReq.setSupplier(CommonConstants.DEFAULT_SUPPLIER);
        saveFaceInfoReq.setLivenessData(faceIdentifyReq.getLivenessData());
        saveFaceInfoReq.setSubScene(assetId);
        saveFaceInfoReq.setNeedQuerySupplier(true);
        saveFaceInfoReq.setSupplier(faceIdentifyReq.getInfoSupplier());

        List<String> correlationFaceDataList = Lists.newArrayList();

        if (InfoSupplerEnum.FACE_QCLOUD.name().equals(faceIdentifyReq.getInfoSupplier())) {
            String fileName = uploadEncryptFaceImage(faceIdentifyReq.getUserImageString(), true);
            correlationFaceDataList.add(fileName);
            saveFaceInfoReq.setQCloudFaceDataBo(QCloudFaceDataBo.builder()
                    .faceId(faceIdentifyReq.getFaceId())
                    .liveRate(faceIdentifyReq.getLiveRate())
                    .orderNo(faceIdentifyReq.getOrderNo())
                    .sign(faceIdentifyReq.getSign())
                    .similarity(faceIdentifyReq.getSimilarity())
                    .userImageBo(ImageInfoBO.builder()
                            .bucketName(bucketName)
                            .fileName(fileName)
                            .filePath(CommonConstants.FACE_PHOTO_ST_PATH)
                            .build())
                    .livingType(faceIdentifyReq.getLivingType())
                    .build());
        } else {
            //验签
            creditCoreDelegator.verifySignSt(uid, faceIdentifyReq.getProtobufSign(), faceIdentifyReq.getLivenessData());
            List<String> photoDir = new ArrayList<>();
            for (String photo : faceIdentifyReq.getQueryImages()) {
                photoDir.add(uploadEncryptFaceImage(photo, true));
            }
            correlationFaceDataList.addAll(photoDir);
            ImageInfoBO initImageInfoBo = ImageInfoBO.builder().bucketName(bucketName).fileName(photoDir.get(0)).filePath(CommonConstants.FACE_PHOTO_ST_PATH).build();
            ImageInfoBO[] imageInfoBOS = new ImageInfoBO[]{initImageInfoBo, initImageInfoBo, initImageInfoBo, initImageInfoBo};
            IntStream.range(0, photoDir.size()).forEach(i -> imageInfoBOS[i] = ImageInfoBO.builder().bucketName(bucketName).fileName(photoDir.get(i)).filePath(CommonConstants.FACE_PHOTO_ST_PATH).build());

            saveFaceInfoReq.setPhoto1(imageInfoBOS[0]);
            saveFaceInfoReq.setPhoto2(imageInfoBOS[1]);
            saveFaceInfoReq.setPhoto3(imageInfoBOS[2]);
            saveFaceInfoReq.setPhoto4(imageInfoBOS[3]);
            saveFaceInfoReq.setSupplier("SHANG_TANG");
        }

        applyCenterFeignClient.saveFaceInfo(saveFaceInfoReq);
        String faceIdentifyAssetBankKey = loanLifeToken + FACE_IDENTIFY_CACHE_KEY_SUFFIX;
        cacheService.set(faceIdentifyAssetBankKey, assetId, 1, TimeUnit.HOURS);

        correlationService.sendFaceCorrelationData(faceIdentifyReq, bucketName, correlationFaceDataList, CommonConstants.FACE_PHOTO_ST_PATH);
    }

    private void checkFaceIdentifyReq(FaceIdentifyReq faceIdentifyReq) {
        if (faceIdentifyReq == null
                || (CollectionUtils.isEmpty(faceIdentifyReq.getQueryImages()) && !InfoSupplerEnum.FACE_QCLOUD.name().equals(faceIdentifyReq.getInfoSupplier()))
                || (StringUtils.isEmpty(faceIdentifyReq.getUserImageString()) && InfoSupplerEnum.FACE_QCLOUD.name().equals(faceIdentifyReq.getInfoSupplier()))) {
            throw new CjjClientException(ErrorResponseConstants.FACE_IDENTIFY_ERROR_CODE, ErrorResponseConstants.FACE_IDENTIFY_ERROR_MSG);
        }
    }

    private String uploadEncryptFaceImage(String encryptFaceImage, boolean isBase64) {
        byte[] bytes;
        try {
            bytes = encryptFaceImage.getBytes("utf-8");
        } catch (IOException e) {
            throw new CjjClientException(ErrorResponseConstants.CHARSET_ERROR_CODE, ErrorResponseConstants.CHARSET_ERROR_MSG);
        }

        if (isBase64) {
            bytes = Base64Utils.decodeBase64(bytes);
        }

        InputStream in = new ByteArrayInputStream(bytes);
        String filename = UUID.randomUUID().toString();

        s3Service.uploadFile(bucketName, CommonConstants.FACE_PHOTO_ST_PATH, filename, in,
                null, (long) bytes.length);

        return filename;
    }

    public Boolean buildValueByMagic(String bank, BankFaceIdentifyConfig bankFaceIdentifyConfig, String uid, NeedFaceIdentifyResp resp) {
        BankFaceIdentifyConfig.BankFaceIdentify bankFaceIdentify = bankFaceIdentifyConfig.getBankFaceIdentifyMap().get(bank);
        String itemKey = bankFaceIdentify.getMagicItemKey();
        if (StringUtil.isNotEmpty(itemKey)) {
            //魔方初始参数
            List<String> mfKeys = Lists.newArrayList();
            Map<String, Object> mfParams = Maps.newHashMap();
            mfParams.put(uid, uid);
            //改用魔方构造参数
            mfKeys.add(itemKey);
            if (1 == configs.getMagicQueryGrayConfig()) {
                Map<String, FetchFeatureResultResp> resultRespMap = magicService.getMagicDataV2(uid, mfKeys);
                if (MapUtils.isNotEmpty(resultRespMap) && null != resultRespMap.get(itemKey)
                        && resultRespMap.get(itemKey).isSuccessInclude21000()
                        && null != resultRespMap.get(itemKey).getResult()) {
                    Map<String, Boolean> resultMap = (Map<String, Boolean>) resultRespMap.get(itemKey).getResult();
                    Boolean result = resultMap.get("needFaceDetect");
                    log.info("FaceIdentifyService-buildValueByMagic: key-{},result-{}", JSON.toJSONString(mfKeys), result);
                    return result;
                }
            } else {
                CommonResponseV2 response = magicQueryApiService.getValuesV2(uid, mfKeys, mfParams);
                if (response != null && response.getData() != null && response.getData().get(itemKey) != null) {
                    exceptionCommonService.dealMagicResp(response);
                    Map<String, Boolean> resultMap = (Map<String, Boolean>) response.getData().get(itemKey).getValue();
                    return resultMap.get("needFaceDetect");
                }
            }
        } else {
            return buildTencentParam(uid, resp);
        }
        return null;
    }


    /**
     * 根据配置是否需要去资方获取协议连接
     *
     * @param unionLoanReq
     * @return
     */
    public String getAssetProtocolUrl(UnionLoanReq unionLoanReq) {
        if (configs.getAgreementFromAssetList() != null && configs.getAgreementFromAssetList().contains(unionLoanReq.getBank())) {
            PreLendApplyResp preLendApplyResp = unionLoanService.getOrFlashPreLendApplyResp(unionLoanReq);
            if (preLendApplyResp != null && StringUtils.isNotEmpty(preLendApplyResp.getUrl())) {
                return preLendApplyResp.getUrl();
            }
        }
        return null;
    }

    /**
     * 异步获取协议信息（从借款流程剥离协议）
     *
     * @param asyncBuildAgreementReq
     * @return
     */
    public AsyncBuildAgreementResp asyncBuildAgreement(AsyncBuildAgreementReq asyncBuildAgreementReq) {

        // 从缓存获取协议信息
        String agreementInfo = cacheService.get(asyncBuildAgreementReq.getAsyncAgreementKey());
        if (Objects.nonNull(asyncBuildAgreementReq.getUserAction()) && Boolean.TRUE.equals(asyncBuildAgreementReq.getUserAction())) {
            if (StringUtils.isNotBlank(agreementInfo)) {
                return JSON.parseObject(agreementInfo, AsyncBuildAgreementResp.class);
            } else {
                log.info("异步获取协议信息为空，同步获取协议信息:{}", JSON.toJSONString(asyncBuildAgreementReq));
                // 实时获取协议信息
                String paramsInfo = cacheService.get("Params_" + asyncBuildAgreementReq.getAsyncAgreementKey());
                AsyncBuildAgreementParamsBo asyncBuildAgreementParamsBo = JSON.parseObject(paramsInfo, AsyncBuildAgreementParamsBo.class);
                // 获取协议基础信息
                PbcAgreementPopBo licenseAgreement = faceIdentifyService.queryAgreementConfig(asyncBuildAgreementParamsBo.getAssetBank(), asyncBuildAgreementParamsBo.getLoanLifeToken());
                // 借款协议内容
                AssetLoanAgreementResp assetLoanAgreementResp = lendMatchManage.buildAssetLoanAgreementLendV3(licenseAgreement);

                return dealAsyncBuildAgreementResp(asyncBuildAgreementParamsBo.getLendType(),
                        asyncBuildAgreementParamsBo.getUid(),
                        asyncBuildAgreementParamsBo.getLoanLifeToken(),
                        asyncBuildAgreementParamsBo.getAssetBank(),
                        asyncBuildAgreementParamsBo.getBizType(),
                        asyncBuildAgreementParamsBo.getLendAmount(),
                        asyncBuildAgreementParamsBo.getStage(),
                        asyncBuildAgreementParamsBo.getLendCardNo(),
                        asyncBuildAgreementParamsBo.getRepayCardNo(),
                        asyncBuildAgreementParamsBo.getAssetId(),
                        licenseAgreement,
                        assetLoanAgreementResp);
            }
        } else {
            // userAction 为false则表示该次调用是前端系统调用行为，从缓存取，取不到返回空即可
            if (StringUtils.isNotBlank(agreementInfo)) {
                return JSON.parseObject(agreementInfo, AsyncBuildAgreementResp.class);
            } else {
                return null;
            }
        }
    }

    /**
     * 协议自动对账 - 获取邮箱地址
     *
     * @param
     * @return
     */
    public String queryAgreementEmailAddress(String uid) {
        try {
            // 客户中心sdk迁移
            List<UserApplyInfoResp> userApplyInfoList = customerSdk.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());
            if (CollectionUtils.isEmpty(userApplyInfoList)) {
                return null;
            }
            return userApplyInfoList.get(0).getEmail();
        } catch (Exception e) {
            log.warn("协议自动对账获取邮箱地址异常");
        }
        return null;
    }

    /**
     * 协议自动对账 - 发送协议邮件
     *
     * @param agreementEmailReq
     * @return
     */
    public AgreementEmailResp sendAgreementEmail(AgreementEmailReq agreementEmailReq) {

        // 调用ac更新邮箱
        personalInformationService.saveEmailManage(agreementEmailReq.getUid(),
                agreementEmailReq.getEmail(), agreementEmailReq.getBizSerial(), SceneEnum.AUTO_AGREEMENT_EMAIL.name());

        // 构建contract请求
        ContractReconSubmitReq req = new ContractReconSubmitReq();
        req.setUid(agreementEmailReq.getUid());
        req.setBizSerial(agreementEmailReq.getBizSerial());
        req.setTemplateCodes(agreementEmailReq.getTemplateCodes());
        req.setDirectRecon(true);
        req.setOperator(ParameterThreadLocal.getUid());
        req.setSystemSource(ContractReconSourceEnum.APP.name());
        req.setEmail(agreementEmailReq.getEmail());
        // 获取配置对客信息
        Map<String, AlertInfo> config = configs.getAgreementEmailCustomerConfig();
        AlertInfo success = config.get(AgreementEmailReconEnum.SUCCESS.name());
        AlertInfo failed = config.get(AgreementEmailReconEnum.FAILED.name());
        AlertInfo timeout = config.get(AgreementEmailReconEnum.TIMEOUT.name());
        ContractReconResp contractReconResp;
        try {
            contractReconResp = contractFeignClient.contractReconSubmit(req);
        } catch (Exception e) {
            log.warn("协议自动对账流程-获取自动对账结果异常");
            return AgreementEmailResp.builder()
                    .status(AgreementEmailReconEnum.FAILED.name())
                    .alertInfo(timeout)
                    .build();
        }
        List<ContractReconResp.ReconInfo> reconInfos = Optional.ofNullable(contractReconResp).map(ContractReconResp::getReconInfo).orElse(null);
        if (CollectionUtils.isEmpty(reconInfos)) {
            return AgreementEmailResp.builder()
                    .status(AgreementEmailReconEnum.FAILED.name())
                    .alertInfo(timeout)
                    .build();
        }
        boolean resultStatus = reconInfos.stream().anyMatch(x -> ContractDealStatusEnum.S.name().equals(x.getReconStatus()));
        if (BooleanUtils.isTrue(resultStatus)) {
            return AgreementEmailResp.builder()
                    .status(AgreementEmailReconEnum.SUCCESS.name())
                    .alertInfo(success)
                    .build();
        }
        return AgreementEmailResp.builder()
                .status(AgreementEmailReconEnum.FAILED.name())
                .alertInfo(failed)
                .build();
    }
}
