package cn.caijiajia.hbloandeal.service.lendv2.prelend;

import cn.caijiajia.applycenter.common.constant.AgreementSceneEnum;
import cn.caijiajia.applycenter.common.req.CommonAgreementReq;
import cn.caijiajia.applycenter.feignclient.AgreementFeignClient;
import cn.caijiajia.contract.common.req.show.ShowStaticContractsBatchReq;
import cn.caijiajia.contract.common.req.show.ShowStaticContractsReq;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsBatchResp;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.aspect.AgreementParamType;
import cn.caijiajia.hbloandeal.bo.BusinessSupplementRecord;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.agreement.AgreementContextParamsBo;
import cn.caijiajia.hbloandeal.bo.agreement.PreLendApplyRespBo;
import cn.caijiajia.hbloandeal.bo.card.AppendAgreementByHLConfig;
import cn.caijiajia.hbloandeal.bo.configs.MultiAgreementConfig;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.AsyncBuildAgreementParamsBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.JudgeEnum;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.AgreementEnum;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.resp.AsyncBuildAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.BusinessSupplementRecordService;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.common.bo.CostDetailConfig;
import cn.caijiajia.hbloandeal.common.bo.CostDetailSeparateConfig;
import cn.caijiajia.hbloandeal.common.bo.SeparatePartition;
import cn.caijiajia.hbloandeal.common.enums.AgreementRenderTypeEnum;
import cn.caijiajia.hbloandeal.service.costdetail.CostDetailLenderResolver;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.impl.AgreementAppendService;
import cn.caijiajia.hbloandeal.service.impl.FaceIdentifyService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.util.LendSchemeUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DealAgreePbcAgreement - 人行协议展示
 *
 * @author: huang_jiangling
 * @date: 2019/12/3
 **/
@Service
@Slf4j
public class AgreePbcAgreementResolver implements LendResolver<PreLendV2Req, PreLendV2Resp> {

    /** 弹窗样式：分区确认（REQ-35108） */
    private static final String POP_STYLE_SEPARATE = "separate";
    /** 数据记录 costDetailShowType：融合 / 分区 */
    private static final String COST_DETAIL_SHOW_TYPE_COMBINE = "combine";
    private static final String COST_DETAIL_SHOW_TYPE_SEPARATE = "separate";

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private BusinessSupplementRecordService recordService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private Configs configs;

    @Autowired
    private AgreementFeignClient agreementFeignClient;

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private UnionLoanService unionLoanService;

    @Autowired
    private LendSchemeUtils lendSchemeUtils;

    @Autowired
    private cn.caijiajia.hbloandeal.service.costdetail.CostDetailLenderResolver costDetailLenderResolver;

    @Autowired
    private AgreementAppendService agreementAppendService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Override
    public PreLendV2Resp resolveLendProcess(PreLendV2Req preLendV2Req) {
        String loanLifeToken = preLendV2Req.getLoanLifeToken();
        boolean agreePbcAgreement = preLendV2Req.isAgreePbcAgreement();
        String assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
        String agreePbcAgreementBank = lendV2CacheService.getAgreePbcAgreementBank(loanLifeToken);
        //获取业务补件流水记录
        BusinessSupplementRecord record = recordService.queryRecord();

        //极速借款-强制阅读灰度和资方控制
        if (checkConvenientAgreement(preLendV2Req, record, loanLifeToken, assetBank)) {
            return null;
        }
        //轻资产资方在借款提交时生成协议
        lightAssetsCreateAgreement(preLendV2Req, assetBank);

        boolean hasFaceIdentified = agreePbcAgreement && assetBank.equals(agreePbcAgreementBank);
        if (hasFaceIdentified) {
            record.setNeedExecuteAgreement(JudgeEnum.NO.name());
            recordService.storageRecord(record);
            lendPrepositionRecordService.lendSubmitAgreementRecord(null, null, loanLifeToken, false);
            return null;
        }
        return pbcAgreement(preLendV2Req, loanLifeToken, assetBank, record);
    }

    /**
     * 借款第三步：强弹协议展示（入口）
     * <p>
     * REQ-34839 息费明细改造：根据灰度开关分发到不同子流程，保持主干简洁。
     *
     * @param req           借款请求
     * @param loanLifeToken 借款流水号
     * @param assetBank     当前借款资方
     * @param record        业务补件记录
     * @return 协议响应，无需弹窗时返回 null
     */
    @Nullable
    public PreLendV2Resp pbcAgreement(PreLendV2Req req, String loanLifeToken, String assetBank, BusinessSupplementRecord record) {
        // REQ-34839: 灰度开关开启 → 息费明细弹窗（按资方分组展示协议+息费明细）
        if (isCostDetailEnabled(req)) {
            return resolveCostDetailAgreementV2(req, loanLifeToken, assetBank, record);
        }
        // 灰度未命中或开关关闭 → 原有强弹协议流程
        return resolvePbcAgreementV1(req, loanLifeToken, assetBank, record);
    }

    /**
     * REQ-34839 息费明细弹窗子流程（V2）
     * <p>
     * 灰度命中后走此分支。构建息费明细弹窗协议，构建失败直接返回 null（不降级 V1）。
     *
     * @param req           借款请求
     * @param loanLifeToken 借款流水号
     * @param assetBank     当前借款资方
     * @param record        业务补件记录
     * @return 协议响应，无需弹窗时返回 null
     */
    @Nullable
    private PreLendV2Resp resolveCostDetailAgreementV2(PreLendV2Req req, String loanLifeToken, String assetBank,
                                                       BusinessSupplementRecord record) {
        PbcAgreementResp agreement = buildCostDetailAgreement(req, loanLifeToken, assetBank);
        if (agreement == null) {
            recordNoAgreement(loanLifeToken, record);
            return null;
        }
        flowTraceProxyUtil.getBean(this.getClass())
                .pbcAgreementResult(req.getUid(), loanLifeToken, assetBank, record, agreement);
        return buildPreLendV2Resp(agreement);
    }

    /**
     * 原有强弹协议子流程（V1）
     * <p>
     * 不考虑差异化资方逻辑：获取强弹协议 → 拼接参数 → 返回。
     */
    @Nullable
    private PreLendV2Resp resolvePbcAgreementV1(PreLendV2Req req, String loanLifeToken, String assetBank, BusinessSupplementRecord record) {
        // 1. 根据资方配置获取强弹协议（新版从协议系统获取，否则走老流程）
        PbcAgreementResp pbcAgreement;
        boolean dealUrlParam = true;
        if (switchConfigService.getAgreementConfBetterSwitch(assetBank)) {
            pbcAgreement = getPbcAgreementRespNew(req, assetBank);
            dealUrlParam = false;
        } else {
            pbcAgreement = getPbcAgreementRespOld(req, loanLifeToken, assetBank);
        }

        // 2. 有可弹协议时，拼接链接参数并返回
        if (pbcAgreement != null && CollectionUtils.isNotEmpty(pbcAgreement.getPopContractBeanList())) {
            if (BooleanUtils.isTrue(dealUrlParam)) {
                dealNeedParamProtocolUrl(pbcAgreement, req, loanLifeToken, assetBank);
            }
            flowTraceProxyUtil.getBean(this.getClass()).pbcAgreementResult(req.getUid(), loanLifeToken, assetBank, record, pbcAgreement);
            return buildPreLendV2Resp(pbcAgreement);
        }
        // 3. 无协议需要弹窗，标记无需执行并记录流水
        recordNoAgreement(loanLifeToken, record);
        return null;
    }

    /**
     * 标记无需强弹协议，记录流水（V1/V2 共用收尾）
     */
    private void recordNoAgreement(String loanLifeToken, BusinessSupplementRecord record) {
        lendPrepositionRecordService.lendSubmitAgreementRecord("0", null, loanLifeToken, false);
        record.setNeedExecuteAgreement(JudgeEnum.NO.name());
        recordService.storageRecord(record);
    }

    /**
     * 构建强弹协议弹窗返回体（V1/V2 共用）
     * <p>
     * REQ-35108：未显式指定渲染类型的响应（V1 原生强弹各路径）统一兜底为 LEGACY，
     * COMBINE/SEPARATE 在各自组装方法中已显式赋值。
     */
    private PreLendV2Resp buildPreLendV2Resp(PbcAgreementResp agreement) {
        if (agreement != null && agreement.getAgreementRenderType() == null) {
            agreement.setAgreementRenderType(AgreementRenderTypeEnum.LEGACY.name());
        }
        return PreLendV2Resp.builder()
                .lendSubmitNextStep(LendSubmitNextStep.SHOW_PBC_AGREEMENT)
                .pbcAgreement(agreement)
                .build();
    }

    /**
     * @param req       prelend 请求参数
     * @param assetBank 资方bank
     * @return 强弹协议信息
     */
    private PbcAgreementResp getPbcAgreementRespNew(PreLendV2Req req, String assetBank) {

        // 获取当前要展示协议的基本配置信息
        PbcAgreementPopBo licenseAgreement;
        Map<String, PbcAgreementPopBo> licenseAgreementMap = configs.getAgreementConf();
        if (StringUtils.isBlank(assetBank) || Objects.isNull(licenseAgreementMap.get(assetBank))) {
            licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        } else {
            licenseAgreement = licenseAgreementMap.get(assetBank);
        }

        // 从协议系统获取当前资方协议信息
        ShowStaticContractsResp staticContractResp = getShowStaticContractsResp(req);

        // 获取资方配置协议是否需要强弹
        boolean showAgreement = judgeAgreementPopup(staticContractResp);
        licenseAgreement.setShowAgreement(showAgreement);

        // 强弹协议列表处理
        return getPbcAgreementResp(req, licenseAgreement, staticContractResp, assetBank);

    }

    /**
     * 强弹协议列表处理
     *
     * @param req                借款提交请求参数
     * @param licenseAgreement   协议基本信息
     * @param staticContractResp 协议系统获取的资方协议信息
     * @return 强弹协议列表
     */
    @Nullable
    private PbcAgreementResp getPbcAgreementResp(PreLendV2Req req, PbcAgreementPopBo licenseAgreement, ShowStaticContractsResp staticContractResp, String assetBank) {
        boolean popupManyAgreementSwitch = switchConfigService.popupManyAgreementSwitch() && (null == req.getScene() || !LendSchemeSceneEnum.isConvenientLend(req.getScene().name()));
        if (popupManyAgreementSwitch) {
            // 多强弹协议处理
            return popupManyAgreementResp(req, licenseAgreement, staticContractResp, assetBank);
        } else {
            // 单强弹协议处理
            return popupOneAgreementResp(req, licenseAgreement, staticContractResp);
        }
    }

    /**
     * 多协议强弹处理
     *
     * @param req                借款提交请求参数
     * @param licenseAgreement   协议基本信息
     * @param staticContractResp 获取到的资方协议信息
     * @return 多强弹协议
     */
    @Nullable
    private PbcAgreementResp popupManyAgreementResp(PreLendV2Req req, PbcAgreementPopBo licenseAgreement, ShowStaticContractsResp staticContractResp, String assetBank) {

        List<PbcAgreementPopBo.AgreementBo> agreementList = Lists.newArrayList();

        // 获取人行强弹协议
        licenseAgreement.setAgreementList(new ArrayList<>());
        handlePbcAgreementPop(licenseAgreement, req.getLoanLifeToken());
        if (BooleanUtils.isTrue(licenseAgreement.getNeedPeopleCredit())) {
            agreementList.addAll(licenseAgreement.getAgreementList());
        }
        // 获取资方强弹协议
        List<PbcAgreementPopBo.AgreementBo> assetAgreementList = getAssetAgreementList(licenseAgreement, staticContractResp);
        if (CollectionUtils.isNotEmpty(assetAgreementList)) {
            agreementList.addAll(assetAgreementList);
        }

        // 构建多强弹协议返回
        boolean showAgreement = licenseAgreement.getShowAgreement() && CollectionUtils.isNotEmpty(agreementList);
        if (showAgreement) {
            List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
            agreementList.forEach(agreementBo -> popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                    .protocolUrl(agreementBo.getAgreementUrl())
                    .agreementName(agreementBo.getAgreementName())
                    .build()));
            String agreementStyle = getAgreementStyle(assetBank);
            return PbcAgreementResp.builder()
                    .finalCountDownTimes(licenseAgreement.getCountDownTimes())
                    .finalNeedCountDown(licenseAgreement.getNeedCountDown())
                    .finalTitle(licenseAgreement.getTitle())
                    .finalPopButtonName(licenseAgreement.getPopButtonName())
                    .finalNeedSlideDown(licenseAgreement.getNeedSlideDown())
                    .popContractBeanList(popContractBeanList)
                    .agreementStyle(agreementStyle)
                    .build();
        }
        return null;
    }

    /**
     * 获取协议样式
     *
     * @param assetBank 借款资方信息
     * @return 协议弹窗样式
     */
    private String getAgreementStyle(String assetBank) {
        // 根据借款类型（轻/重）获取弹出样式
        Map<String, String> agreementStyleMap = configs.getAgreementStyleConf();
        return BooleanUtils.isTrue(assetBankConfigService.isLightAssetBank(assetBank)) ? configs.getAgreementStyleConf().get(AssetTypeEnum.LIGHT.name()) : agreementStyleMap.get(AssetTypeEnum.HEAVY.name());
    }

    /**
     * 单强弹协议处理
     *
     * @param req                借款提交请求参数
     * @param licenseAgreement   协议基本信息
     * @param staticContractResp 获取到的资方协议信息
     * @return 单强弹协议
     */
    @Nullable
    private PbcAgreementResp popupOneAgreementResp(PreLendV2Req req, PbcAgreementPopBo licenseAgreement, ShowStaticContractsResp staticContractResp) {

        // 处理人行协议强制阅读协议
        handlePbcAgreementPop(licenseAgreement, req.getLoanLifeToken());

        // 处理资方强弹协议
        rebuildPbcAgreementFromContract(licenseAgreement, staticContractResp);

        // 构建单强弹协议返回信息
        return buildPbcAgreementResp(licenseAgreement);
    }

    /**
     * 获取资方强弹协议
     *
     * @param staticContractResp 从协议系统获取获取到的资方协议信息
     * @return 资方协议列表
     */
    private List<PbcAgreementPopBo.AgreementBo> getAssetAgreementList(PbcAgreementPopBo licenseAgreement, ShowStaticContractsResp staticContractResp) {

        List<PbcAgreementPopBo.AgreementBo> assetAgreementList = Lists.newArrayList();
        if (Objects.isNull(staticContractResp) || CollectionUtils.isEmpty(staticContractResp.getStaticContracts())) {
            return assetAgreementList;
        }
        // 获取强弹协议信息
        List<ShowStaticContractsResp.Contract> forceReadContractList = staticContractResp.getStaticContracts().stream().filter(ShowStaticContractsResp.Contract::isForceRead).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(forceReadContractList)) {
            return assetAgreementList;
        }

        // 组装协议列表
        forceReadContractList.forEach(contract -> assetAgreementList.add(PbcAgreementPopBo.AgreementBo.builder()
                .agreementName(contract.getContractName())
                .agreementUrl(contract.getContractUrl())
                .build()));
        licenseAgreement.setShowAgreement(true);

        return assetAgreementList;
    }

    /**
     * 处理人行协议强制阅读处理
     *
     * @param licenseAgreement 协议信息
     * @param loanLifeToken    借款流水号
     */
    private void handlePbcAgreementPop(PbcAgreementPopBo licenseAgreement, String loanLifeToken) {

        faceIdentifyService.rebuildPbcAgreementPopBo(licenseAgreement, loanLifeToken, true);
        // 判断当前人行协议是否需要强弹，如果需要则取default的协议弹出配置
        if (BooleanUtils.isTrue(licenseAgreement.getNeedPeopleCredit())) {
            PbcAgreementPopBo pbcAgreementConf = configs.getAgreementConf().get(CommonConstants.DEFAULT_CONFIG);
            licenseAgreement.setNeedCountDown(pbcAgreementConf.getNeedCountDown());
            licenseAgreement.setCountDownTimes(pbcAgreementConf.getCountDownTimes());
            licenseAgreement.setCheckPopDesc(pbcAgreementConf.getCheckPopDesc());
            licenseAgreement.setNeedSlideDown(pbcAgreementConf.getNeedSlideDown());
            licenseAgreement.setPopButtonName(pbcAgreementConf.getPopButtonName());
        }
    }

    /**
     * 判断获取到的协议是否需要强弹
     *
     * @param resp 协议信息
     * @return 是否需要强弹
     */
    private boolean judgeAgreementPopup(ShowStaticContractsResp resp) {

        if (Objects.isNull(resp) || CollectionUtils.isEmpty(resp.getStaticContracts())) {
            return false;
        }
        return resp.getStaticContracts().stream().anyMatch(ShowStaticContractsResp.Contract::isForceRead);
    }

    /**
     * 构建强弹协议返回信息
     *
     * @param licenseAgreement 强弹协议信息
     * @return 强弹协议返回信息
     */
    private PbcAgreementResp buildPbcAgreementResp(PbcAgreementPopBo licenseAgreement) {
        if (licenseAgreement != null && licenseAgreement.getShowAgreement()) {
            List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
            popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                    .countDownTimes(licenseAgreement.getCountDownTimes())
                    .needCountDown(licenseAgreement.getNeedCountDown())
                    .popButtonName(licenseAgreement.getPopButtonName())
                    .title(licenseAgreement.getTitle())
                    .protocolUrl(licenseAgreement.getProtocolUrl())
                    .build());
            return PbcAgreementResp.builder()
                    .popContractBeanList(popContractBeanList)
                    .build();
        }
        return null;
    }

    /**
     * 从协议系统获取当前资方强弹协议
     *
     * @param staticContractResp 协议系统获取到的静态协议内容
     * @param licenseAgreement   强弹协议信息
     */
    private void rebuildPbcAgreementFromContract(PbcAgreementPopBo licenseAgreement, ShowStaticContractsResp staticContractResp) {
        if (BooleanUtils.isTrue(licenseAgreement.getNeedPeopleCredit())) {
            // 如果当前需要弹人行的则不弹资方协议内容
            return;
        }
        if (Objects.nonNull(staticContractResp) && CollectionUtils.isNotEmpty(staticContractResp.getStaticContracts())) {
            // 获取强弹协议信息
            Optional<ShowStaticContractsResp.Contract> forceReadContract = staticContractResp.getStaticContracts().stream().filter(ShowStaticContractsResp.Contract::isForceRead).findFirst();
            forceReadContract.ifPresent(contract -> {
                licenseAgreement.setProtocolUrl(contract.getContractUrl());
                licenseAgreement.setShowAgreement(true);
            });
        }
    }

    /**
     * 获取静态协议信息
     *
     * @param req 借款提交参数
     * @return 从协议系统获取到的协议信息
     */
    private ShowStaticContractsResp getShowStaticContractsResp(PreLendV2Req req) {
        ShowStaticContractsResp staticContractResp = null;
        try {
            // 缓存key,在借款试算获取时落入缓存
            String assetId = lendV2CacheService.getAssetProductId(req.getLoanLifeToken());
            String cacheKey = agreementAppendService.getAgreementCacheKey(req.getLoanLifeToken(), assetId, req.getLendAmount(), req.getStage(), req.getLendCardId(), BooleanUtils.isTrue(req.getHasSelectedEquity()));
            String cacheValue = cacheService.get(cacheKey);
            AgreementContextParamsBo paramsBo;
            if (StringUtils.isNotBlank(cacheValue)) {
                paramsBo = JSON.parseObject(cacheValue, AgreementContextParamsBo.class);
                staticContractResp = paramsBo.getShowStaticContractsResp();
            } else {
                // 如果缓存为空，则塞入获取协议需要的基本参数信息
                paramsBo = AgreementContextParamsBo.builder()
                        .loanLifeToken(req.getLoanLifeToken())
                        .assetId(assetId)
                        .uid(req.getUid())
                        .hasSelectedEquity(req.getHasSelectedEquity())
                        .assetBank(lendV2CacheService.getAssetBank(req.getLoanLifeToken()))
                        .build();
            }

            // 如果缓存为空实时从接口获取
            if (Objects.isNull(staticContractResp)) {
                // 调用协议系统获取协议信息
                staticContractResp = agreementAppendService.getStaticContractsResp(paramsBo);
            }
        } catch (Exception e) {
            log.error("从协议系统获取静态协议信息异常,{}", JSON.toJSONString(req), e);
        }
        return staticContractResp;
    }

    /**
     * 借款获取强弹协议老流程
     *
     * @param req           借款提交参数
     * @param loanLifeToken 借款流水号
     * @param assetBank     资方id
     * @return 强弹协议信息
     */
    private PbcAgreementResp getPbcAgreementRespOld(PreLendV2Req req, String loanLifeToken, String assetBank) {
        PbcAgreementResp pbcAgreement;
        // 非极速借款且灰度命中走协议拼接
        if (BooleanUtils.isTrue(req.getLendV5Flag())
                && lendSchemeConfigs.getMultiAgreementConfig().isAgreementOptimizeSwitch()
                && !(req.getScene() != null && LendSchemeSceneEnum.isConvenientLend(req.getScene().name()))) {
            // 新流程
            pbcAgreement = getPopUpAgreementList(req, loanLifeToken, assetBank);
        } else {
            // 老流程
            pbcAgreement = getOldPbcAgreementResp(req, loanLifeToken, assetBank);
        }
        return pbcAgreement;
    }

    /**
     * 协议获取老流程
     *
     * @param preLendV2Req
     * @param loanLifeToken
     * @param assetBank
     * @return
     */
    private PbcAgreementResp getOldPbcAgreementResp(PreLendV2Req preLendV2Req, String loanLifeToken, String assetBank) {
        PbcAgreementResp pbcAgreement;
        if (switchConfigService.asyncBuildAgreementSwitch(assetBank)) {
            // 从缓存获取
            pbcAgreement = buildPbcAgreementByCache(loanLifeToken, preLendV2Req.getLendAmount(), preLendV2Req.getStage());
            log.info("异步获取协议信息结果:{},{}", JSON.toJSONString(preLendV2Req), JSON.toJSONString(pbcAgreement));
            if (Objects.isNull(pbcAgreement) || CollectionUtils.isEmpty(pbcAgreement.getPopContractBeanList())) {
                // 缓存为空，实时取
                pbcAgreement = faceIdentifyService.queryPbcAgreement(assetBank, preLendV2Req.getStage(), preLendV2Req.getLendAmount(), loanLifeToken, preLendV2Req.getUid());
            }
        } else {
            pbcAgreement = faceIdentifyService.queryPbcAgreement(assetBank, preLendV2Req.getStage(), preLendV2Req.getLendAmount(), loanLifeToken, preLendV2Req.getUid());
        }
        return pbcAgreement;
    }

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_PRELEND_PBCAGREEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void pbcAgreementResult(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, @FlowNodeBizData(type = ContextBizDataType.NO) String loanLifeToken, String assetBank, BusinessSupplementRecord record, PbcAgreementResp pbcAgreement) {
        lendV2CacheService.cacheAgreePbcAgreementBank(loanLifeToken, assetBank);
        record.setNeedExecuteAgreement(JudgeEnum.YES.name());
        recordService.sendMetricsLogger(record);
        //记录借款流水
        lendPrepositionRecordService.lendSubmitAgreementRecord("1", pbcAgreement, loanLifeToken, true);
    }

    /**
     * 从缓存获取强弹信息
     *
     * @param loanLifeToken
     * @param lendAmount
     * @param stage
     * @return
     */
    private PbcAgreementResp buildPbcAgreementByCache(String loanLifeToken, Integer lendAmount, Integer stage) {
        String asyncAgreementKey = loanLifeToken + stage + lendAmount;
        String agreementInfo = cacheService.get(asyncAgreementKey);
        PbcAgreementResp pbcAgreementResp = null;
        if (StringUtils.isNotBlank(agreementInfo)) {
            AsyncBuildAgreementResp asyncBuildAgreementResp = JSON.parseObject(agreementInfo, AsyncBuildAgreementResp.class);
            if (Objects.nonNull(asyncBuildAgreementResp) && Objects.nonNull(asyncBuildAgreementResp.getPbcAgreement())) {
                pbcAgreementResp = asyncBuildAgreementResp.getPbcAgreement();
            }
        }
        return pbcAgreementResp;
    }

    /**
     * 极速借款-强制阅读协议灰度与资方控制
     * <p>
     * 仅极速借款场景生效。命中后返回 true 让上层 {@link #resolveLendProcess} 直接短路（返回 null，
     * 不再走通用强弹协议流程），并通过补件记录的 needExecuteAgreement 标记本次是否需要执行协议。
     * 处理优先级：
     * <ol>
     *   <li>中禾信+人行+重资产灰度命中：本次无需弹协议，返回 false 继续后续流程；</li>
     *   <li>极速借款强制阅读灰度（convenientLendAgreementGray）开启：标记需执行协议并短路返回 true；</li>
     *   <li>与上次极速借款结果资方相同：默认不弹协议并短路返回 true。
     *       但当极速借款息费明细灰度（hbloandeal_convenient_cost_detail_config 的 gray）开启时，
     *       跳过该“相同资方不弹协议”短路，改由 {@link #pbcAgreement} 走息费明细弹窗（REQ-34839）。</li>
     * </ol>
     *
     * @param preLendV2Req  借款请求
     * @param record        业务补件记录
     * @param loanLifeToken 借款流水号
     * @param assetBank     当前借款资方
     * @return true=上层直接返回 null（短路），false=继续后续协议流程
     */
    private boolean checkConvenientAgreement(PreLendV2Req preLendV2Req, BusinessSupplementRecord record, String loanLifeToken, String assetBank) {
        LendSchemeSceneEnum scene = preLendV2Req.getScene();
        if (null == scene) {
            return false;
        }
        if (LendSchemeSceneEnum.isConvenientLend(scene.name())) {
            // 极速借款支持中禾信判断
            boolean zhxAndPeople = lendMatchManage.showAgreementByZhxAndPeople(loanLifeToken);
            boolean zhxGrayAndHeavy = switchConfigService.judgeLendPbcAgreementPopupSwitch() && HbloandealConstants.HEAVY.equals(lendV2CacheService.getAccountType(loanLifeToken));
            if (zhxGrayAndHeavy && BooleanUtils.isNotTrue(zhxAndPeople)) {
                return false;
            }
            if (1 == configs.getConvenientLendAgreementGray()) {
                record.setNeedExecuteAgreement(JudgeEnum.YES.name());
                recordService.storageRecord(record);
                lendPrepositionRecordService.lendSubmitAgreementRecord(null, null, loanLifeToken, false);
                return true;
            }
            // REQ-34839: 极速借款息费明细灰度开启时，相同资方也需走息费明细弹窗，跳过此“相同资方不弹协议”短路
            CostDetailConfig costDetailConfig = configs.getConvenientCostDetailConfig();
            boolean costDetailGrayOn = costDetailConfig != null && costDetailConfig.isGrayEnabled();
            String lastBank = lendV2CacheService.queryConvenientResultBank(preLendV2Req.getUid());
            if (!costDetailGrayOn && StringUtil.isNotEmpty(lastBank) && lastBank.equals(assetBank)) {
                record.setNeedExecuteAgreement(JudgeEnum.NO.name());
                recordService.storageRecord(record);
                lendPrepositionRecordService.lendSubmitAgreementRecord(null, null, loanLifeToken, false);
                return true;
            }
        }
        return false;
    }


    private void lightAssetsCreateAgreement(String uid) {
        // 客户中心sdk迁移
        CustomerInfoRes customerInfoRes = customerSdk.queryCustomerInfo(CustomerInfoReq.builder().uid(uid).queryAllStatus(true).build());
        if (customerInfoRes != null) {
            HashMap<Object, Object> map = new HashMap<>();
            map.put("identificationNo", customerInfoRes.getIdentificationNo());
            map.put("userName", customerInfoRes.getName());
            map.put("userMobile", customerInfoRes.getMobile());

            CommonAgreementReq commonAgreementReq = CommonAgreementReq.builder()
                    .scene(AgreementSceneEnum.COMMON_SCENE)
                    .useStep("LIGHT_STEP")
                    .retry(true)
                    .uid(uid)
                    .data(map)
                    .build();
            agreementFeignClient.commonCreateAgreement(commonAgreementReq);
        }
    }

    /**
     * 轻资产特定资方在借款提交时生成协议
     *
     * @param preLendV2Req
     * @param assetBank
     */
    private void lightAssetsCreateAgreement(PreLendV2Req preLendV2Req, String assetBank) {
        try {
            if ((switchConfigService.getAgreementConfBetterSwitch(assetBank) && assetBankConfigService.isLightAssetBank(assetBank)) || configs.getLightLendAgreement().get(assetBank) != null) {
                taskExecutor.execute(() -> lightAssetsCreateAgreement(preLendV2Req.getUid()));
            }
        } catch (Exception e) {
            log.warn("轻资产特定资方在借款提交时生成协议失败", e);
        }
    }


    /**
     * 预借款获取强弹协议列表
     *
     * @param loanLifeToken
     * @return
     */
    public PbcAgreementResp getPopUpAgreementListForPreLoan(String loanLifeToken) {
        List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();
        dealZhxByPopUp(loanLifeToken, popContractBeanList, LendTypeEnum.PRELOAN);
        // 根据多协议规则处理最终返回的强弹协议列表
        return getPbcAgreementRespByRule(popContractBeanList);
    }


    /**
     * 获取强弹协议列表
     *
     * @return
     */
    public PbcAgreementResp getPopUpAgreementList(PreLendV2Req preLendV2Req, String loanLifeToken, String assetBanks) {
        String uid = ParameterThreadLocal.getUid();
        // 多资方分割
        String[] assetBankList = assetBanks.split(HbLoandealConstants.FEN_GE_CHAR);

        // 多资方强弹协议list
        List<PbcAgreementResp.PbcAgreement> popContractBeanList = Lists.newArrayList();

        // 监管 中禾信在前  资方在后
        boolean zhxSortSwitch = Boolean.TRUE.equals(lendSchemeConfigs.getZhxAgreementSortConfig().get(HbLoandealConstants.ZHX_SORT_SWITCH));
        if (zhxSortSwitch) {
            // 处理中禾信的强弹协议
            dealZhxByPopUp(loanLifeToken, popContractBeanList, LendTypeEnum.LOAN);
        }

        // 多资方协议拼接
        for (String assetBank : assetBankList) {

            // 获取缓存和配置的强弹协议
            List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> popUpAgreementList = getCacheAndConfPopUpAgreementList(preLendV2Req, loanLifeToken, uid, popContractBeanList, assetBank);
            if (CollectionUtils.isEmpty(popUpAgreementList)) {
                continue;
            }

            // 排除没有配置url
            List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> filterBlankPopUpAgreementList = popUpAgreementList.stream().filter(item -> StringUtils.isNotBlank(item.getAgreementUrl())).collect(Collectors.toList());

            // 拼接非异步协议的强弹协议链接
            getPopAgreementByNoAsync(popContractBeanList, filterBlankPopUpAgreementList);
        }

        if (!zhxSortSwitch) {
            // 处理中禾信的强弹协议
            dealZhxByPopUp(loanLifeToken, popContractBeanList, LendTypeEnum.LOAN);
        }

        // 处理无脑by轻重的强弹协议
        dealAccountTypeByPopUp(loanLifeToken, popContractBeanList);

        // 根据多协议规则处理最终返回的强弹协议列表
        return getPbcAgreementRespByRule(popContractBeanList);
    }

    /**
     * 获取缓存和配置的强弹协议
     *
     * @param preLendV2Req
     * @param loanLifeToken
     * @param uid
     * @param popContractBeanList
     * @param assetBank
     * @return
     */
    private List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> getCacheAndConfPopUpAgreementList(PreLendV2Req preLendV2Req, String loanLifeToken, String uid, List<PbcAgreementResp.PbcAgreement> popContractBeanList, String assetBank) {
        MultiAgreementConfig.PbcAgreementPopBoV2 newPbcAgreementConfig = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement().get(assetBank);
        if (Objects.isNull(newPbcAgreementConfig)) {
            log.error("该资方{}走新流程异步获取协议配置为空", assetBank);
            return Lists.newArrayList();
        }
        MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreementBo popUpAgreementConfig = newPbcAgreementConfig.getPopUpAgreement();
        List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> popUpAgreementList = popUpAgreementConfig.getAgreementList();
        if (CollectionUtils.isEmpty(popUpAgreementList)) {
            log.error("该资方{}配置中获取强弹协议列表为空", assetBank);
            return Lists.newArrayList();
        }

        // 异步协议从缓存获取url
        if (getPopAgreementByCache(preLendV2Req, loanLifeToken, uid, popContractBeanList, assetBank, popUpAgreementList, popUpAgreementConfig)) {
            return Lists.newArrayList();
        }
        return popUpAgreementList;
    }

    /**
     * 从缓存中获取静态协议
     *
     * @param preLendV2Req
     * @param loanLifeToken
     * @param uid
     * @param popContractBeanList
     * @param assetBank
     * @param popUpAgreementList
     * @param popUpAgreementConfig
     * @return
     */
    private boolean getPopAgreementByCache(PreLendV2Req preLendV2Req, String loanLifeToken, String uid, List<PbcAgreementResp.PbcAgreement> popContractBeanList, String assetBank, List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> popUpAgreementList, MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreementBo popUpAgreementConfig) {
        if (switchConfigService.asyncBuildAgreementSwitch(assetBank)) {
            // 获取异步协议特殊配置
            MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement popUpAgreement = popUpAgreementList.stream().filter(MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement::getIsAsyncAgreement).findFirst().orElse(null);
            if (Objects.isNull(popUpAgreement)) {
                log.error("该资方{}配置中获取强弹协议缓存标识为空", assetBank);
                return true;
            }
            // 从缓存获取 没有则实时获取
            PreLendApplyRespBo preLendApplyRespBo = buildPopUpAgreementByCache(uid, loanLifeToken, preLendV2Req.getLendAmount(), preLendV2Req.getStage(), assetBank, popUpAgreement.getAgreementName(), preLendV2Req.getLendCardId());
            log.info("新流程异步获取协议信息结果:{},{}", assetBank, JSON.toJSONString(preLendApplyRespBo));

            if (Objects.isNull(preLendApplyRespBo) || StringUtils.isBlank(preLendApplyRespBo.getPopupProtocolUrl())) {
                popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                        .agreementName(popUpAgreementConfig.getDefaultPopUpAgreementName())
                        .protocolUrl(popUpAgreementConfig.getDefaultPopUpAgreementUrl())
                        .title(popUpAgreement.getTitle())
                        .popButtonName(popUpAgreement.getPopButtonName())
                        .needSlideDown(popUpAgreement.getNeedSlideDown())
                        .countDownTimes(popUpAgreement.getCountDownTimes())
                        .needCountDown(popUpAgreement.getNeedCountDown())
                        .build());
            } else {
                // 异步缓存的配置放入List
                popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                        .agreementName(preLendApplyRespBo.getAgreementName())
                        .protocolUrl(preLendApplyRespBo.getPopupProtocolUrl())
                        .title(popUpAgreement.getTitle())
                        .popButtonName(popUpAgreement.getPopButtonName())
                        .needSlideDown(popUpAgreement.getNeedSlideDown())
                        .countDownTimes(popUpAgreement.getCountDownTimes())
                        .needCountDown(popUpAgreement.getNeedCountDown())
                        .build());
            }
        }
        return false;
    }

    /**
     * 处理中禾信的强弹协议
     *
     * @param loanLifeToken
     * @param popContractBeanList
     */
    private void dealZhxByPopUp(String loanLifeToken, List<PbcAgreementResp.PbcAgreement> popContractBeanList, LendTypeEnum lendTypeEnum) {
        List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = agreementAppendService.buildZHX(loanLifeToken, AgreementEnum.POPUP, lendTypeEnum);
        if (CollectionUtils.isNotEmpty(allAppendAgreementList)) {
            allAppendAgreementList.forEach(
                    item -> popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                            .agreementName(item.getAgreementName())
                            .popButtonName(item.getPopButtonName())
                            .title(item.getTitle())
                            .needSlideDown(item.getNeedSlideDown())
                            .slideDownDesc(item.getSlideDownDesc())
                            .needCountDown(item.getNeedCountDown())
                            .countDownTimes(item.getCountDownTimes())
                            .protocolUrl(item.getAgreementUrl())
                            .build()));
        }
    }

    /**
     * 处理by轻重无脑的强弹协议
     *
     * @param loanLifeToken
     * @param popContractBeanList
     */
    private void dealAccountTypeByPopUp(String loanLifeToken, List<PbcAgreementResp.PbcAgreement> popContractBeanList) {
        List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = agreementAppendService.buildAgreementByAccountType(loanLifeToken, AgreementEnum.POPUP);
        if (CollectionUtils.isNotEmpty(allAppendAgreementList)) {
            allAppendAgreementList.forEach(
                    item -> popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                            .agreementName(item.getAgreementName())
                            .popButtonName(item.getPopButtonName())
                            .title(item.getTitle())
                            .needSlideDown(item.getNeedSlideDown())
                            .slideDownDesc(item.getSlideDownDesc())
                            .needCountDown(item.getNeedCountDown())
                            .countDownTimes(item.getCountDownTimes())
                            .protocolUrl(item.getAgreementUrl())
                            .build()));
        }
    }

    /**
     * by规则构建最后的强弹返回数据
     *
     * @param popContractBeanList
     * @return
     */
    private PbcAgreementResp getPbcAgreementRespByRule(List<PbcAgreementResp.PbcAgreement> popContractBeanList) {
        PbcAgreementResp pbcAgreementResp = PbcAgreementResp.builder().build();

        // 走到这默认为新流程 给前端标识知道取哪个字段
        pbcAgreementResp.setAgreementOptimizeSwitch(true);

        if (CollectionUtils.isNotEmpty(popContractBeanList)) {
            List<PbcAgreementResp.PbcAgreement> popUpPbcAgreementList = popContractBeanList.stream().filter(item -> StringUtils.isNotBlank(item.getProtocolUrl())).filter(lendSchemeUtils.distinctByKey(PbcAgreementResp.PbcAgreement::getProtocolUrl)).collect(Collectors.toList());
            // 去重后即可使用
            pbcAgreementResp.setPopContractBeanList(popUpPbcAgreementList);
            List<PbcAgreementResp.PbcAgreement> needSlideDownList = popUpPbcAgreementList.stream().filter(item -> Objects.nonNull(item.getNeedSlideDown()) && item.getNeedSlideDown()).collect(Collectors.toList());
            List<PbcAgreementResp.PbcAgreement> needCountDownList = popUpPbcAgreementList.stream().filter(item -> Objects.nonNull(item.getNeedCountDown()) && item.getNeedCountDown()).collect(Collectors.toList());

            // 如果滑动和倒计时都配置了
            if (CollectionUtils.isNotEmpty(needSlideDownList) && CollectionUtils.isNotEmpty(needCountDownList)) {
                pbcAgreementResp.setFinalNeedCountDown(true);
                pbcAgreementResp.setFinalNeedSlideDown(true);
                pbcAgreementResp.setFinalCountDownTimes(popUpPbcAgreementList.stream().map(PbcAgreementResp.PbcAgreement::getCountDownTimes).filter(Objects::nonNull).reduce(Integer::max).orElse(0));
                return getPbcAgreementRespByRule(pbcAgreementResp, popUpPbcAgreementList);
            }
            // 如果只配置了滑动
            if (CollectionUtils.isNotEmpty(needSlideDownList)) {
                pbcAgreementResp.setFinalNeedCountDown(false);
                pbcAgreementResp.setFinalNeedSlideDown(true);
                return getPbcAgreementRespByRule(pbcAgreementResp, popUpPbcAgreementList);
            }
            // 如果只配置了倒计时
            if (CollectionUtils.isNotEmpty(needCountDownList)) {
                pbcAgreementResp.setFinalNeedCountDown(true);
                pbcAgreementResp.setFinalNeedSlideDown(false);
                pbcAgreementResp.setFinalCountDownTimes(popUpPbcAgreementList.stream().map(PbcAgreementResp.PbcAgreement::getCountDownTimes).filter(Objects::nonNull).reduce(Integer::max).orElse(0));
                return getPbcAgreementRespByRule(pbcAgreementResp, popUpPbcAgreementList);
            }

            // 如果都不配置
            pbcAgreementResp.setFinalNeedCountDown(false);
            pbcAgreementResp.setFinalNeedSlideDown(false);
            return getPbcAgreementRespByRule(pbcAgreementResp, popUpPbcAgreementList);
        }
        return pbcAgreementResp;
    }

    /**
     * 根据产品规则获取强弹协议列表
     *
     * @param pbcAgreementResp
     * @param popUpPbcAgreementList
     * @return
     */
    private PbcAgreementResp getPbcAgreementRespByRule(PbcAgreementResp pbcAgreementResp, List<PbcAgreementResp.PbcAgreement> popUpPbcAgreementList) {

        // 公共字段  倒计时文案  滑动文案
        if (Boolean.TRUE.equals(pbcAgreementResp.getFinalNeedCountDown())) {
            pbcAgreementResp.setCountDownButtonTip(lendSchemeConfigs.getMultiAgreementConfig().getPopUpCommonAgreement().getCountDownButtonTip());
        }
        if (Boolean.TRUE.equals(pbcAgreementResp.getFinalNeedSlideDown())) {
            pbcAgreementResp.setSlideDownTipToast(lendSchemeConfigs.getMultiAgreementConfig().getPopUpCommonAgreement().getSlideDownTipToast());
            pbcAgreementResp.setSlideDownButtonTip(lendSchemeConfigs.getMultiAgreementConfig().getPopUpCommonAgreement().getSlideDownButtonTip());
        }

        // 判断配置的title和popUpButtonName和SlideDownDesc  配置的文案是否一致
        boolean hasNoSameTitle = lendSchemeUtils.hasDuplicateField(popUpPbcAgreementList, PbcAgreementResp.PbcAgreement::getTitle);
        boolean hasNoSamePopUpButtonName = lendSchemeUtils.hasDuplicateField(popUpPbcAgreementList, PbcAgreementResp.PbcAgreement::getPopButtonName);

        if (hasNoSameTitle || hasNoSamePopUpButtonName) {
            // 取公共配置
            MultiAgreementConfig.PopUpCommonAgreement popUpCommonAgreement = lendSchemeConfigs.getMultiAgreementConfig().getPopUpCommonAgreement();
            pbcAgreementResp.setFinalPopButtonName(popUpCommonAgreement.getPopButtonName());
            pbcAgreementResp.setFinalTitle(popUpCommonAgreement.getTitle());
            return pbcAgreementResp;
        }
        PbcAgreementResp.PbcAgreement pbcAgreement = popUpPbcAgreementList.stream().findFirst().get();
        pbcAgreementResp.setFinalPopButtonName(pbcAgreement.getPopButtonName());
        pbcAgreementResp.setFinalTitle(pbcAgreement.getTitle());
        return pbcAgreementResp;
    }

    /**
     * 构建非异步协议强弹
     *
     * @param popContractBeanList
     * @param popUpAgreementList
     */
    private void getPopAgreementByNoAsync(List<PbcAgreementResp.PbcAgreement> popContractBeanList, List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> popUpAgreementList) {
        // 强弹协议处理
        List<MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement> filterAsyncPopUpAgreementList = popUpAgreementList.stream().filter(item -> !item.getIsAsyncAgreement()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(filterAsyncPopUpAgreementList)) {
            // 追加强弹协议
            for (MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreement item : filterAsyncPopUpAgreementList) {
                popContractBeanList.add(PbcAgreementResp.PbcAgreement.builder()
                        .needCountDown(item.getNeedCountDown())
                        .countDownTimes(item.getCountDownTimes())
                        .agreementName(item.getAgreementName())
                        .protocolUrl(item.getAgreementUrl())
                        .needSlideDown(item.getNeedSlideDown())
                        .title(item.getTitle())
                        .popButtonName(item.getPopButtonName())
                        .build());
            }
        }
    }

    /**
     * 获取缓存中的强弹协议
     *
     * @param loanLifeToken
     * @param lendAmount
     * @param stage
     * @param stage
     * @return PreLendApplyResp
     */
    private PreLendApplyRespBo buildPopUpAgreementByCache(String uid, String loanLifeToken, Integer lendAmount, Integer stage, String assetBank, String title, String lendCardId) {

        String asyncAgreementKey = HbLoandealConstants.ASYNC_REDIS_KEY_PREFIX + loanLifeToken + stage + lendAmount + assetBank;
        String agreementInfo = cacheService.get(asyncAgreementKey);
        log.info("缓存中异步协议为:{}", agreementInfo);
        // 先从缓存中取
        if (StringUtils.isNotBlank(agreementInfo)) {
            PreLendApplyRespBo preLendApplyRespBo = JSON.parseObject(agreementInfo, PreLendApplyRespBo.class);
            if (Objects.nonNull(preLendApplyRespBo)) {
                String paramsInfo = cacheService.get("Params_" + asyncAgreementKey);
                AsyncBuildAgreementParamsBo asyncBuildAgreementParamsBo = JSON.parseObject(paramsInfo, AsyncBuildAgreementParamsBo.class);
                // 缓存与前端卡id一致
                if (StringUtils.isNotBlank(lendCardId)) {
                    if (lendCardId.equals(asyncBuildAgreementParamsBo.getLendCardNo())) {
                        return preLendApplyRespBo;
                    }
                }
            }
        }
        PreLendApplyResp resp = unionLoanService.preLend(UnionLoanReq.builder().uid(uid).loanLifeToken(loanLifeToken).amount(lendAmount).bank(assetBank).stage(stage).lendCardId(lendCardId).build());
        return PreLendApplyRespBo.builder().popupProtocolUrl(resp.getPopupProtocolUrl()).agreementUrl(resp.getUrl()).agreementName(title).build();
    }


    /**
     * 处理需要拼接参数的强弹协议URL
     *
     * @param pbcAgreement  Pbc协议响应对象，包含协议信息
     * @param req           借款请求对象，包含借款相关参数
     * @param loanLifeToken 借款生命周期令牌，用于缓存数据
     * @param assetBank     资产银行代码，用于判断是否需要添加参数
     */
    private void dealNeedParamProtocolUrl(PbcAgreementResp pbcAgreement, PreLendV2Req req, String loanLifeToken,
                                          String assetBank) {
        try {
            // 获取需要参数的银行列表
            List<String> urlNeedParamBankList = upgradeConfigs.getProtocolUrlNeedParamBankList();
            // 检查列表非空且包含当前资产银行
            if (CollectionUtils.isNotEmpty(urlNeedParamBankList) && urlNeedParamBankList.contains(assetBank)) {
                // 遍历协议列表，为每个协议URL添加必要参数
                pbcAgreement.getPopContractBeanList().forEach(x -> {
                    // 取出强弹链接
                    String assetId = lendV2CacheService.getAssetProductId(loanLifeToken);
                    String bizType = lendV2CacheService.getBizType(loanLifeToken);
                    String lendType = lendV2CacheService.getLendType(loanLifeToken);
                    // 构建协议URL参数
                    String protocolParam = faceIdentifyService.buildLendProtocolParam(lendType, x.getProtocolUrl(),
                            assetBank, bizType, req.getLendAmount(), req.getStage(), req.getLendCardId(),
                            req.getRepayCardId(), req.getUid(), loanLifeToken, assetId, AgreementParamType.FORCE);
                    // 更新协议URL
                    x.setProtocolUrl(protocolParam);
                });
            }
        } catch (Exception e) {
            // 记录异常日志
            log.error("借款第三步强制阅读协议链接参数化异常", e);
        }
    }

    // ========== REQ-34839 息费明细弹窗逻辑 ==========

    /**
     * 判断是否启用息费明细弹窗（REQ-34839）
     * <p>
     * 仅依据灰度开关（配置平台 gray 字段）判断是否启用。
     * <p>
     * 极速借款走独立的息费明细配置（{@link #resolveCostDetailConfig}）。
     *
     * @param req 借款请求
     * @return true=走息费明细弹窗新流程
     */
    private boolean isCostDetailEnabled(PreLendV2Req req) {
        CostDetailConfig config = resolveCostDetailConfig(req);
        return config != null && config.isGrayEnabled();
    }

    /**
     * 解析息费明细配置（REQ-34839）
     * <p>
     * 极速借款场景走独立配置 {@code hbloandeal_convenient_cost_detail_config}，
     * 其余场景走通用配置 {@code hbloandeal_cost_detail_config}。
     *
     * @param req 借款请求
     * @return 当前场景适用的息费明细配置，可能为 null
     */
    private CostDetailConfig resolveCostDetailConfig(PreLendV2Req req) {
        boolean convenient = req != null && req.getScene() != null
                && LendSchemeSceneEnum.isConvenientLend(req.getScene().name());
        return convenient ? configs.getConvenientCostDetailConfig() : configs.getCostDetailConfig();
    }

    /**
     * 构建息费明细弹窗协议响应（REQ-34839）
     * <p>
     * 按资方维度从协议平台拉取协议，组装按资方分组的弹窗数据。
     *
     * @param req           借款请求
     * @param loanLifeToken 借款流水号
     * @param assetBank     当前借款资方
     * @return 息费明细弹窗协议，无可用资方时返回 null
     */
    @Nullable
    private PbcAgreementResp buildCostDetailAgreement(PreLendV2Req req, String loanLifeToken, String assetBank) {
        // 1. 读取路由资方缓存（含 assetId + assetBank）
        List<RoutableFundBo> routeAssetList = lendV2CacheService.getCostDetailRouteAssetList(loanLifeToken);
        if (CollectionUtils.isEmpty(routeAssetList)) {
            log.info("REQ-34839 routeAssetList is empty, loanLifeToken={}", loanLifeToken);
            return null;
        }
        String routedAssetStr = toJsonStr(routeAssetList);

        // 2. 基于 lendengine 返回的大列表解析外露资方（按 bank 去重，截取前 N 个）
        //    极速借款走独立配置，与 isCostDetailEnabled 的灰度判断保持同一份配置来源
        CostDetailConfig costDetailConfig = resolveCostDetailConfig(req);
        List<RoutableFundBo> exposedLenders = costDetailLenderResolver.resolveExposedLenders(
                routeAssetList, costDetailConfig.getLenderCount());
        if (CollectionUtils.isEmpty(exposedLenders)) {
            log.info("REQ-34839 exposedLenders is empty, loanLifeToken={}", loanLifeToken);
            lendPrepositionRecordService.storageCostDetailRecord(loanLifeToken, routedAssetStr, "0", "");
            return null;
        }
        String showAssetStr = toJsonStr(exposedLenders);

        // 3. 获取人行强弹协议（如果需要弹，拼到每个资方列表后面）
        List<PbcAgreementResp.PbcAgreementV2> pbcAgreements = buildPbcAgreements(loanLifeToken);

        // 4. 批量拉取资方协议 + 拼接人行协议 → 按资方分组的强弹列表
        List<PbcAgreementResp.LenderAgreementV2> lenderAgreementList = fetchLenderAgreementsBatch(
                req, loanLifeToken, exposedLenders, pbcAgreements);
        if (CollectionUtils.isEmpty(lenderAgreementList)) {
            log.info("REQ-34839 lenderAgreementList is empty, loanLifeToken={}", loanLifeToken);
            lendPrepositionRecordService.storageCostDetailRecord(loanLifeToken, routedAssetStr, "0", showAssetStr);
            return null;
        }

        // 5. 决策展示形态：SEPARATE（本期分区确认）还是 COMBINE（一期融合）
        boolean useSeparate = useSeparateConfirm(assetBank);
        String showType = useSeparate ? COST_DETAIL_SHOW_TYPE_SEPARATE : COST_DETAIL_SHOW_TYPE_COMBINE;
        lendPrepositionRecordService.storageCostDetailRecord(loanLifeToken, routedAssetStr, "1", showAssetStr, showType);

        // 6. 按展示形态各自组装响应：分区确认走 V3 双分区，融合走一期 V2 单弹窗
        return useSeparate
                ? buildSeparateCostDetailResponse(assetBank, lenderAgreementList)
                : buildCostDetailResponse(assetBank, lenderAgreementList);
    }

    /**
     * 判定当前借款走「分区确认(SEPARATE)」还是「融合(COMBINE)」展示。
     * <p>
     * 需同时满足两个条件才走分区确认，任一不满足即回落一期融合，保证存量不受影响：
     * <ol>
     *   <li>本期分区独立灰度命中（{@link #isSeparateEnabled()}，常规+极速共用）；</li>
     *   <li>当前借款资方配置 {@code popStyle=separate}（{@link #isSeparateStyle(String)}）。</li>
     * </ol>
     *
     * @param assetBank 当前借款资方
     * @return true=分区确认(SEPARATE)，false=融合(COMBINE)
     */
    private boolean useSeparateConfirm(String assetBank) {
        return isSeparateEnabled() && isSeparateStyle(assetBank);
    }

    /**
     * RoutableFundBo 列表 → JSON 字符串
     */
    private static String toJsonStr(List<RoutableFundBo> list) {
        return JSON.toJSONString(list);
    }

    /**
     * 批量拉取多资方协议（REQ-34839）
     * <p>
     * 单次调用协议平台批量接口，按资方映射后追加人行协议，过滤空列表资方。
     *
     * @param req             借款请求
     * @param loanLifeToken   借款流水号
     * @param exposedLenders  外露资方列表
     * @param pbcAgreements   人行强弹协议（可为空）
     * @return 按资方分组的强弹协议列表，拉取失败返回 null
     */
    @Nullable
    private List<PbcAgreementResp.LenderAgreementV2> fetchLenderAgreementsBatch(
            PreLendV2Req req, String loanLifeToken, List<RoutableFundBo> exposedLenders,
            List<PbcAgreementResp.PbcAgreementV2> pbcAgreements) {
        AgreementContextParamsBo baseParams = buildAgreementContextParams(req, loanLifeToken);
        ShowStaticContractsReq baseReq = buildBaseAgreementReq(baseParams);
        ShowStaticContractsBatchResp batchResp = agreementAppendService.getStaticContractsBatch(
                baseReq, toBankAssetIds(exposedLenders));
        if (batchResp == null || CollectionUtils.isEmpty(batchResp.getBankAssetContractsList())) {
            return null;
        }

        // 协议平台批量返回的顺序不作为展示顺序依据；前端展示顺序以路由外露资方 exposedLenders 为准。
        Map<String, ShowStaticContractsBatchResp.BankAssetContracts> contractsMap =
                indexBankAssetContracts(batchResp.getBankAssetContractsList());
        return buildLenderAgreementsByExposedOrder(exposedLenders, contractsMap, pbcAgreements, baseParams);
    }

    /**
     * 将协议平台返回结果按 (bank, assetId) 建索引，便于后续按路由外露资方顺序回填。
     * <p>
     * 理论上批量接口会按请求逐项返回；这里仍做索引，是为了避免下游返回顺序变化影响前端展示顺序。
     */
    private Map<String, ShowStaticContractsBatchResp.BankAssetContracts> indexBankAssetContracts(
            List<ShowStaticContractsBatchResp.BankAssetContracts> bankAssetContractsList) {
        return bankAssetContractsList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        contracts -> buildBankAssetKey(contracts.getBank(), contracts.getAssetId()),
                        contracts -> contracts,
                        (existing, replacement) -> existing));
    }

    /**
     * 按路由外露资方顺序组装协议分组。
     * <p>
     * 若某个外露资方在协议批量返回中不存在，说明该资方本次没有可展示协议，直接跳过；
     * 不使用协议返回列表自身顺序，避免协议平台返回顺序与路由推荐顺序不一致。
     */
    private List<PbcAgreementResp.LenderAgreementV2> buildLenderAgreementsByExposedOrder(
            List<RoutableFundBo> exposedLenders,
            Map<String, ShowStaticContractsBatchResp.BankAssetContracts> contractsMap,
            List<PbcAgreementResp.PbcAgreementV2> pbcAgreements,
            AgreementContextParamsBo baseParams) {
        List<PbcAgreementResp.LenderAgreementV2> lenderAgreements = new ArrayList<>();
        for (RoutableFundBo lender : exposedLenders) {
            if (lender == null) {
                continue;
            }
            ShowStaticContractsBatchResp.BankAssetContracts contracts =
                    contractsMap.get(buildBankAssetKey(lender.getBankCode(), lender.getAssetId()));
            if (contracts == null) {
                continue;
            }
            PbcAgreementResp.LenderAgreementV2 lenderAgreement = mapToLenderAgreement(contracts, pbcAgreements, baseParams);
            if (lenderAgreement != null) {
                lenderAgreements.add(lenderAgreement);
            }
        }
        return lenderAgreements;
    }

    /**
     * 构建批量协议查询的公共协议请求
     * <p>
     * 公用条件（场景类型、产品类型、担保模式、权益模式等）对齐 V1 的 {@code getShowStaticContractsResp}，
     * 通过 {@link AgreementAppendService#buildStaticContractReq} 统一构建，随后清除内层
     * condition 中的 banks/assetIds（资方维度由外层批量接口的 bankAssetIds 传递）。
     *
     * @param baseParams 协议上下文参数（由 {@link #buildAgreementContextParams} 统一构建）
     * @return 公共协议请求（不含资方维度）
     */
    private ShowStaticContractsReq buildBaseAgreementReq(AgreementContextParamsBo baseParams) {
        ShowStaticContractsReq baseReq = agreementAppendService.buildStaticContractReq(baseParams);
        // 批量场景：资方维度由外层 bankAssetIds 传递，清除内层 condition 中的 banks/assetIds
        if (baseReq.getCondition() != null) {
            baseReq.getCondition().setBanks(null);
            baseReq.getCondition().setAssetIds(null);
        }
        return baseReq;
    }

    /**
     * 构建协议上下文参数（REQ-34839）
     * <p>
     * 同时用于批量协议查询请求与固定协议链接参数拼接，避免重复组装。
     * lendType 取自缓存，对齐 V1 强弹协议链接参数化逻辑。
     *
     * @param req           借款请求
     * @param loanLifeToken 借款流水号
     * @return 协议上下文参数
     */
    private AgreementContextParamsBo buildAgreementContextParams(PreLendV2Req req, String loanLifeToken) {
        return AgreementContextParamsBo.builder()
                .loanLifeToken(loanLifeToken)
                .assetId(lendV2CacheService.getAssetProductId(loanLifeToken))
                .uid(req.getUid())
                .hasSelectedEquity(req.getHasSelectedEquity())
                .assetBank(lendV2CacheService.getAssetBank(loanLifeToken))
                .lendType(lendV2CacheService.getLendType(loanLifeToken))
                .lendAmount(req.getLendAmount())
                .stage(req.getStage())
                .lendCardId(req.getLendCardId())
                .repayCardId(req.getRepayCardId())
                // 息费明细弹窗场景：固定协议链接需额外拼接 assetBank/assetId
                .appendAssetParam(true)
                .build();
    }

    /**
     * 外露资方列表 → 批量查询维度列表
     *
     * @param exposedLenders 外露资方列表
     * @return 批量协议查询的 (bank, assetId) 组合列表
     */
    private static List<ShowStaticContractsBatchReq.BankAssetId> toBankAssetIds(List<RoutableFundBo> exposedLenders) {
        return exposedLenders.stream()
                .map(bo -> {
                    ShowStaticContractsBatchReq.BankAssetId id = new ShowStaticContractsBatchReq.BankAssetId();
                    id.setBank(bo.getBankCode());
                    id.setAssetId(bo.getAssetId());
                    return id;
                })
                .collect(Collectors.toList());
    }

    private static String buildBankAssetKey(String bank, String assetId) {
        return StringUtils.defaultString(bank) + "#" + StringUtils.defaultString(assetId);
    }

    /**
     * 单个 BankAssetContracts → LenderAgreementV2，仅保留强弹协议
     * <p>
     * 1. 从协议平台响应中筛选 {@code isForceRead()} 的协议，对齐 V1 {@code getAssetAgreementList}
     * 2. 追加入行强弹协议（如有）
     * 3. 最终列表为空时返回 null，该资方不会出现在返回结果中
     * 4. 在已有协议的资方列表末尾追加配置中的固定借款协议（REQ-34839）
     *
     * @param bankAssetContracts 批量响应中单个资方的协议结果
     * @param pbcAgreements      人行强弹协议列表（可为空）
     * @param baseParams         固定协议链接参数拼接所需的上下文
     * @return 资方分组，无强弹协议时返回 null
     */
    @Nullable
    private PbcAgreementResp.LenderAgreementV2 mapToLenderAgreement(
            ShowStaticContractsBatchResp.BankAssetContracts bankAssetContracts,
            List<PbcAgreementResp.PbcAgreementV2> pbcAgreements,
            AgreementContextParamsBo baseParams) {
        // 1. 资方强弹协议：仅保留 isForceRead 的协议，对齐 V1 getAssetAgreementList
        List<PbcAgreementResp.PbcAgreementV2> agreements = extractForceReadAgreements(
                bankAssetContracts.getShowStaticContractsResp());

        // 2. 追加入行强弹协议，对齐 V1 popupManyAgreementResp
        if (CollectionUtils.isNotEmpty(pbcAgreements)) {
            agreements.addAll(pbcAgreements);
        }

        // 3. 该资方无任何强弹协议 → 不出现在返回列表中（固定协议只追加给已有协议的资方）
        if (CollectionUtils.isEmpty(agreements)) {
            return null;
        }

        // 4. 列表末尾追加配置中的固定借款协议，按该资方自己的 bankCode/assetId 取配置并拼接链接参数
        agreements.addAll(buildFixedConfigAgreements(bankAssetContracts.getBank(), bankAssetContracts.getAssetId(), baseParams));

        return PbcAgreementResp.LenderAgreementV2.builder()
                .bankCode(bankAssetContracts.getBank())
                .bankName(resolveBankName(bankAssetContracts.getBank(), bankAssetContracts.getAssetId()))
                .agreementList(agreements)
                .build();
    }

    /**
     * 获取某资方的固定借款协议（REQ-34839），转换为弹窗协议项。
     * <p>
     * 固定协议链接来自 {@code configs.getAgreementConf()}（已拼接业务参数），
     * 由 {@link AgreementAppendService#getFixedConfigAgreements} 按资方取配置并拼接参数。
     *
     * @param bankCode   资方编码
     * @param assetId    资金包编码
     * @param baseParams 协议链接参数拼接上下文
     * @return 固定协议项列表，无配置时返回空列表
     */
    private List<PbcAgreementResp.PbcAgreementV2> buildFixedConfigAgreements(String bankCode, String assetId, AgreementContextParamsBo baseParams) {
        List<PbcAgreementPopBo.AgreementBo> fixedAgreements =
                agreementAppendService.getFixedConfigAgreements(bankCode, assetId, baseParams);
        if (CollectionUtils.isEmpty(fixedAgreements)) {
            return Collections.emptyList();
        }
        return fixedAgreements.stream()
                .map(agreement -> PbcAgreementResp.PbcAgreementV2.builder()
                        .agreementName(agreement.getAgreementName())
                        .protocolUrl(agreement.getAgreementUrl())
                        .fixedLendAgreement(true)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 根据资方编码和资金包编码获取对客展示名，配置缺失时兜底返回资方编码。
     */
    private String resolveBankName(String bank, String assetId) {
        return StringUtils.defaultIfBlank(assetBankConfigService.getDisplayNameToGuest(bank, assetId), bank);
    }

    /**
     * 提取资方强弹协议列表（仅保留 isForceRead 的协议）
     * <p>
     * 对齐 V1 {@code getAssetAgreementList} 的 {@code .filter(Contract::isForceRead)} 逻辑。
     *
     * @param resp 协议平台返回的单资方协议目录
     * @return 该资方的强弹协议列表
     */
    private List<PbcAgreementResp.PbcAgreementV2> extractForceReadAgreements(ShowStaticContractsResp resp) {
        if (resp == null || CollectionUtils.isEmpty(resp.getStaticContracts())) {
            return new ArrayList<>();
        }
        return resp.getStaticContracts().stream()
                .filter(ShowStaticContractsResp.Contract::isForceRead)
                .map(contract -> PbcAgreementResp.PbcAgreementV2.builder()
                        .agreementName(contract.getContractName())
                        .protocolUrl(contract.getContractUrl())
                        .fixedLendAgreement(false)
                        // REQ-35108：保留 contractType 供分区确认弹窗识别息费明示表（内部字段，不下发前端）
                        .contractType(contract.getContractType())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取人行强弹协议列表（REQ-34839）
     * <p>
     * 对齐 V1 {@code popupManyAgreementResp} 中的人行协议处理：调用
     * {@code handlePbcAgreementPop} → 若 {@code needPeopleCredit} 为 true，
     * 将协议列表转为 {@link PbcAgreementResp.PbcAgreementV2}。
     *
     * @param loanLifeToken 借款流水号
     * @return 人行强弹协议列表，无需弹人行协议时返回空列表
     */
    private List<PbcAgreementResp.PbcAgreementV2> buildPbcAgreements(String loanLifeToken) {
        PbcAgreementPopBo licenseAgreement = new PbcAgreementPopBo();
        licenseAgreement.setAgreementList(new ArrayList<>());
        handlePbcAgreementPop(licenseAgreement, loanLifeToken);
        if (BooleanUtils.isNotTrue(licenseAgreement.getNeedPeopleCredit())) {
            return Collections.emptyList();
        }
        return licenseAgreement.getAgreementList().stream()
                .map(bo -> PbcAgreementResp.PbcAgreementV2.builder()
                        .agreementName(bo.getAgreementName())
                        .protocolUrl(bo.getAgreementUrl())
                        .fixedLendAgreement(false)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 组装息费明细弹窗最终响应（REQ-34839）
     * <p>
     * 弹窗级字段（finalTitle、finalPopButtonName、倒计时/滑动配置、agreementStyle）直接从配置读取，
     * 对齐 V1 {@code popupManyAgreementResp} 的取值方式，不重复调用协议系统。
     */
    private PbcAgreementResp buildCostDetailResponse(String assetBank,
                                                      List<PbcAgreementResp.LenderAgreementV2> lenderAgreementList) {
        // 弹窗级配置来源于 configs.getAgreementConf()（非协议系统），参考 V1 popupManyAgreementResp
        PbcAgreementPopBo licenseAgreement = getLicenseAgreementConfig(assetBank);
        String agreementStyle = getAgreementStyle(assetBank);

        return PbcAgreementResp.builder()
                .agreementRenderType(AgreementRenderTypeEnum.COMBINE.name())
                .costDetailSwitch(true)
                .popContractBeanV2List(lenderAgreementList)
                .agreementOptimizeSwitch(true)
                .finalTitle(licenseAgreement.getTitle())
                .finalPopButtonName(licenseAgreement.getPopButtonName())
                .finalNeedSlideDown(licenseAgreement.getNeedSlideDown())
                .finalNeedCountDown(licenseAgreement.getNeedCountDown())
                .finalCountDownTimes(licenseAgreement.getCountDownTimes())
                .agreementStyle(agreementStyle)
                .build();
    }

    // ========== REQ-35108 分区确认弹窗（separate）逻辑 ==========

    /**
     * 本期分区确认独立灰度是否命中（{@code hbloandeal_cost_detail_separate_config.gray}，常规+极速共用）。
     * <p>
     * 与一期息费灰度解耦：未命中固定走一期 combine，不影响存量。
     */
    private boolean isSeparateEnabled() {
        CostDetailSeparateConfig separateConfig = configs.getCostDetailSeparateConfig();
        return separateConfig != null && separateConfig.isGrayEnabled();
    }

    /**
     * 当前借款资方是否配置为分区确认样式（{@code popStyle=separate}）。
     * <p>
     * 配置源与一期一致，取当前借款资方 {@code assetBank}（非第一外露资方）。
     *
     * @param assetBank 当前借款资方
     * @return true=分区确认样式
     */
    private boolean isSeparateStyle(String assetBank) {
        return POP_STYLE_SEPARATE.equalsIgnoreCase(getLicenseAgreementConfig(assetBank).getPopStyle());
    }

    /**
     * 组装分区确认弹窗响应（REQ-35108）
     * <p>
     * 复用一期已按资方分组的 {@code lenderAgreementList}，按 contractType 把每个资方的协议拆到
     * 费用分区（息费明示表）与协议分区（其余），两分区各自控制倒计时/滑动/按钮：
     * 费用分区取本期新增配置 {@code costCountDownTimes}，协议分区取一期强弹配置。
     * <p>
     * 版本兼容兜底：SEPARATE 需前端新版本支持，灰度仅对新版本 cohort 放量；
     * TODO 待前端能力/版本信号接入后，对老版本命中 SEPARATE 灰度时降级为 COMBINE。
     *
     * @param assetBank           当前借款资方
     * @param lenderAgreementList 一期已组装的按资方分组协议列表
     * @return 分区确认弹窗响应
     */
    private PbcAgreementResp buildSeparateCostDetailResponse(String assetBank,
                                                             List<PbcAgreementResp.LenderAgreementV2> lenderAgreementList) {
        PbcAgreementPopBo config = getLicenseAgreementConfig(assetBank);

        // 1. 把一期按资方分组的协议，按 contractType 拆成费用分区 / 协议分区两份
        SeparatePartition partition = splitByPartition(lenderAgreementList);

        // 2. 分别组装两个分区（各自独立的进度条名/按钮/倒计时/滑动配置）
        PbcAgreementResp.PopContractBeanV3 popContractBeanV3 = PbcAgreementResp.PopContractBeanV3.builder()
                .costDetailTab(buildCostDetailTab(config, partition.getCostLenders()))
                .loanAgreementTab(buildLoanAgreementTab(config, partition.getLoanLenders()))
                .build();

        // 3. 封装分区确认响应（agreementRenderType=SEPARATE，仅 popContractBeanV3 生效）
        return PbcAgreementResp.builder()
                .agreementRenderType(AgreementRenderTypeEnum.SEPARATE.name())
                .costDetailSwitch(true)
                .agreementOptimizeSwitch(true)
                .agreementStyle(getAgreementStyle(assetBank))
                .popContractBeanV3(popContractBeanV3)
                .build();
    }

    /**
     * 把「一期按资方分组的协议列表」拆成费用分区与协议分区两份（REQ-35108）。
     * <p>
     * 逐资方遍历，将该资方名下每条协议按是否息费明示表
     * （{@link CostDetailSeparateConfig#isCostDetailContract}，命中配置的 contractType 列表任一）分流：
     * 命中进费用分区、其余进协议分区；仅当某分区在该资方下确有协议时，才为该分区追加一条资方分组，
     * 避免出现协议为空的资方占位。
     *
     * @param lenderAgreementList 一期已按资方分组的协议列表（每个资方含若干协议）
     * @return 费用分区（costLenders）与协议分区（loanLenders）两份按资方分组结果
     */
    private SeparatePartition splitByPartition(List<PbcAgreementResp.LenderAgreementV2> lenderAgreementList) {
        CostDetailSeparateConfig separateConfig = configs.getCostDetailSeparateConfig();
        SeparatePartition partition = new SeparatePartition();
        for (PbcAgreementResp.LenderAgreementV2 lender : lenderAgreementList) {
            if (lender == null || CollectionUtils.isEmpty(lender.getAgreementList())) {
                continue;
            }
            List<PbcAgreementResp.PbcAgreementV3> costList = new ArrayList<>();
            List<PbcAgreementResp.PbcAgreementV3> loanList = new ArrayList<>();
            for (PbcAgreementResp.PbcAgreementV2 agreement : lender.getAgreementList()) {
                PbcAgreementResp.PbcAgreementV3 v3 = toPbcAgreementV3(agreement);
                if (separateConfig.isCostDetailContract(agreement.getContractType())) {
                    costList.add(v3);
                } else {
                    loanList.add(v3);
                }
            }
            if (CollectionUtils.isNotEmpty(costList)) {
                partition.getCostLenders().add(buildLenderAgreementV3(lender, costList));
            }
            if (CollectionUtils.isNotEmpty(loanList)) {
                partition.getLoanLenders().add(buildLenderAgreementV3(lender, loanList));
            }
        }
        return partition;
    }

    /**
     * 构建费用分区（第一步）。费用列表为空时返回 null，前端不展示费用分区与内容进度条。
     */
    private PbcAgreementResp.AgreementTabV3 buildCostDetailTab(PbcAgreementPopBo config,
                                                              List<PbcAgreementResp.LenderAgreementV3> costLenders) {
        if (CollectionUtils.isEmpty(costLenders)) {
            return null;
        }
        // 进度条名/按钮/倒计时全部 by 资方配置（资方未配则取 default 配置项），代码不写死默认值
        Integer costCountDownTimes = config.getCostCountDownTimes();
        return PbcAgreementResp.AgreementTabV3.builder()
                .progressName(config.getCostProgressName())
                .buttonName(config.getCostButtonName())
                .needCountDown(costCountDownTimes != null && costCountDownTimes > 0)
                .countDownTimes(costCountDownTimes)
                .needSlideDown(false)
                .lenderList(costLenders)
                .build();
    }

    /**
     * 构建协议分区（第二步）。倒计时/滑动/按钮取一期强弹配置（原顶层 final* 来源，本期下沉进 tab）。
     */
    private PbcAgreementResp.AgreementTabV3 buildLoanAgreementTab(PbcAgreementPopBo config,
                                                                 List<PbcAgreementResp.LenderAgreementV3> loanLenders) {
        // 进度条名 by 资方配置；倒计时/滑动/按钮取一期强弹配置（原顶层 final* 来源，本期下沉进 tab）
        return PbcAgreementResp.AgreementTabV3.builder()
                .progressName(config.getAgreementProgressName())
                .buttonName(config.getPopButtonName())
                .needCountDown(config.getNeedCountDown())
                .countDownTimes(config.getCountDownTimes())
                .needSlideDown(config.getNeedSlideDown())
                .lenderList(loanLenders)
                .build();
    }

    private PbcAgreementResp.LenderAgreementV3 buildLenderAgreementV3(
            PbcAgreementResp.LenderAgreementV2 lender, List<PbcAgreementResp.PbcAgreementV3> agreementList) {
        return PbcAgreementResp.LenderAgreementV3.builder()
                .bankName(lender.getBankName())
                .bankCode(lender.getBankCode())
                .agreementList(agreementList)
                .build();
    }

    private PbcAgreementResp.PbcAgreementV3 toPbcAgreementV3(PbcAgreementResp.PbcAgreementV2 agreement) {
        return PbcAgreementResp.PbcAgreementV3.builder()
                .agreementName(agreement.getAgreementName())
                .protocolUrl(agreement.getProtocolUrl())
                .fixedLendAgreement(agreement.getFixedLendAgreement())
                .build();
    }

    /**
     * 获取弹窗级协议配置（对齐 V1 {@code getPbcAgreementRespNew} 中配置读取逻辑）
     *
     * @param assetBank 资方编码
     * @return 协议弹窗配置，未匹配到资方时返回 default 配置
     */
    private PbcAgreementPopBo getLicenseAgreementConfig(String assetBank) {
        Map<String, PbcAgreementPopBo> agreementConf = configs.getAgreementConf();
        if (StringUtils.isBlank(assetBank) || Objects.isNull(agreementConf.get(assetBank))) {
            return agreementConf.get(CommonConstants.DEFAULT_CONFIG);
        }
        return agreementConf.get(assetBank);
    }
}
