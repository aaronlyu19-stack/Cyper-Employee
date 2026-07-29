package cn.caijiajia.hbloandeal.service.impl;

import cn.caijiajia.bankgateway.common.constant.StatusEnum;
import cn.caijiajia.bankgateway.common.req.ListContractUrlReq;
import cn.caijiajia.bankgateway.common.resp.ListContractUrlResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.contract.common.constant.ResponseCodeEnum;
import cn.caijiajia.contract.common.constant.SceneTypeEnum;
import cn.caijiajia.contract.common.constant.StaticContractShowEnum;
import cn.caijiajia.contract.common.req.show.ShowStaticContractsBatchReq;
import cn.caijiajia.contract.common.req.show.ShowStaticContractsReq;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsBatchResp;
import cn.caijiajia.contract.common.resp.BaseResponse;
import cn.caijiajia.contract.common.resp.StaticContractCatalogResp;
import cn.caijiajia.contract.common.resp.show.ShowStaticContractsResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.esign.common.enums.EquityModelEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.aspect.AgreementParamType;
import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import cn.caijiajia.hbloandeal.bo.agreement.AgreementContextParamsBo;
import cn.caijiajia.hbloandeal.bo.agreement.PreLendApplyRespBo;
import cn.caijiajia.hbloandeal.bo.agreement.StaticContractResp;
import cn.caijiajia.hbloandeal.bo.card.AppendAgreementByHLConfig;
import cn.caijiajia.hbloandeal.bo.configs.MultiAgreementConfig;
import cn.caijiajia.hbloandeal.bo.configs.RebuildPbcAgreementPopConfigs;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.common.bo.AsyncBuildAgreementParamsBo;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.constants.AgreementEnum;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.lend.resp.AssetLoanAgreementResp;
import cn.caijiajia.hbloandeal.lend.resp.StaticAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.BuildStaticAgreementReq;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.UnionLoanService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.LendV2ObtainDataProcessor;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.hbloandeal.service.FundConfigService;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import cn.caijiajia.mvc.utils.LocationUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.DEFAULT_CONFIG;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.LAND_BANK_RATE_CASH_LENDRATEIRR;

/**
 * @author chenyeting
 * @date 2023/6/15
 * 协议拼接service
 */

@Service
@Slf4j
public class AgreementAppendService {

    @Autowired
    private Configs configs;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private UnionLoanService unionLoanService;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private FaceIdentifyService faceIdentifyService;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ContractFeignClient contractFeignClient;

    @Autowired
    private LendSchemeUtils lendSchemeUtils;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private LendV2ObtainDataProcessor lendV2ObtainDataProcessor;

    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;

    @Autowired
    private LogMonitorService logMonitorService;

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);

    /**
     * N合1协议组装
     *
     * @param assetBank
     * @return 协议组件返回
     */
    public AssetLoanAgreementResp syncAndAsyncBuildAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                                             String bizType, Integer lendAmount, Integer stage,
                                                             String lendCardNo, String repayCardNo, String assetId) {
        String[] assetBankList = StringUtil.isNullOrEmpty(assetBank) ? new String[0] : assetBank.split(HbLoandealConstants.FEN_GE_CHAR);
        List<String> asyncAgreementListKey = Lists.newArrayList();
        // 是否展示的标识  有需要展示的就要展示
        List<Boolean> needShowAgreement = Lists.newArrayList();
        for (String bank : assetBankList) {
            if (switchConfigService.asyncBuildAgreementSwitch(bank)) {
                MultiAgreementConfig.PbcAgreementPopBoV2 pbcAgreementPopBoV2 = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement().get(assetBank);
                if (Objects.isNull(pbcAgreementPopBoV2)) {
                    log.error("该资方:{}的多协议配置为空", bank);
                    continue;
                }

                // 协议异步获取redisKey
                String asyncAgreementKey = HbLoandealConstants.ASYNC_REDIS_KEY_PREFIX + loanLifeToken + stage + lendAmount + assetBank;

                // 缓存基础参数，防止后续从缓存拿不到协议需要实时获取
                faceIdentifyService.cacheAsyncBuildAgreementParams(AsyncBuildAgreementParamsBo.builder()
                        .assetBank(assetBank).assetId(assetId).bizType(bizType)
                        .lendAmount(lendAmount).lendCardNo(lendCardNo)
                        .loanLifeToken(loanLifeToken).repayCardNo(repayCardNo)
                        .stage(stage).uid(uid).lendType(lendType).build(), asyncAgreementKey);

                // 静态协议是否展示
                MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreement = pbcAgreementPopBoV2.getStaticAgreement();
                if (Objects.isNull(staticAgreement)) {
                    log.error("该资方:{}的静态协议未配置", bank);
                    continue;
                }

                // 是否展示静态协议
                Boolean showAgreement = showStatic(loanLifeToken, bank, lendV2CacheService.getAccountType(loanLifeToken));

                // 构建静态和强弹协议缓存  默认先取静态协议名称,如果是强弹协议则会覆盖静态协议的名称
                getAsyncStaticAgreementByCache(loanLifeToken, uid, assetBank, stage, lendAmount, lendType, bank, staticAgreement, asyncAgreementKey, lendCardNo);

                // 放入集合中
                asyncAgreementListKey.add(asyncAgreementKey);
                needShowAgreement.add(showAgreement);
            }
        }

        // 新协议拼接H5地址
        AssetLoanAgreementResp assetLoanAgreementResp = lendMatchManage.buildAssetLoanAgreementByAgreementV2(assetBank, loanLifeToken, lendType);
        // 返回开关
        assetLoanAgreementResp.setAgreementOptimizeSwitch(true);
        // 返回异步获取标识 有一个资方需要展示则都展示
        if (CollectionUtils.isNotEmpty(asyncAgreementListKey)) {
            if (needShowAgreement.contains(true)) {
                assetLoanAgreementResp.setShowAgreement(true);
            }
            assetLoanAgreementResp.setAsyncAgreementListKey(asyncAgreementListKey);
        }
        return assetLoanAgreementResp;
    }


    /**
     * 获取联合贷的协议
     *
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param lendAmount
     * @param stage
     * @param asyncAgreementKey
     */
    private void startBuildAsyncAgreement(String lendType, String uid, String loanLifeToken, String assetBank, Integer lendAmount, Integer stage, String asyncAgreementKey, String title, String lendCardNo) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        executorService.execute(() -> {
            log.info("开启异步线程缓存协议信息:{},{},{},{}", uid, loanLifeToken, assetBank, asyncAgreementKey);
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            getAsyncAgreementByBank(lendType, uid, loanLifeToken, assetBank, lendAmount, stage, asyncAgreementKey, title, lendCardNo);
        });
    }


    /**
     * 根据借款参数获取异步资方协议
     *
     * @param lendType
     * @param uid
     * @param loanLifeToken
     * @param assetBank
     * @param lendAmount
     * @param stage
     * @param asyncAgreementKey
     * @param title
     */
    public PreLendApplyResp getAsyncAgreementByBank(String lendType, String uid, String loanLifeToken, String assetBank, Integer lendAmount, Integer stage, String asyncAgreementKey, String title, String lendCardNo) {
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
        // 放入缓存
        cacheService.set(asyncAgreementKey, JSON.toJSONString(PreLendApplyRespBo.builder().agreementName(title).agreementUrl(preLendApplyResp.getUrl()).popupProtocolUrl(preLendApplyResp.getPopupProtocolUrl()).build()), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        return preLendApplyResp;
    }


    /**
     * 获取静态协议列表
     *
     * @param buildStaticAgreementReq
     * @return 静态协议列表
     */
    public StaticAgreementResp getStaticAgreementList(BuildStaticAgreementReq buildStaticAgreementReq, Map<String, String> commonRequestParams) {

        // 息费明细弹窗场景（REQ-34839）：协议链接回传了 assetBank/assetId，按该资方实时查询协议，不读试算缓存
        if (StringUtils.isNotBlank(buildStaticAgreementReq.getAssetBank())
                && StringUtils.isNotBlank(buildStaticAgreementReq.getAssetId())) {
            return getStaticAgreementByAsset(buildStaticAgreementReq);
        }

        String assetBank = lendV2CacheService.getAssetBankWithoutException(buildStaticAgreementReq.getLoanLifeToken());
        if (switchConfigService.getAgreementConfBetterSwitch(assetBank) && !LendTypeEnum.PRELOAN.name().equals(buildStaticAgreementReq.getLendType())) {
            return getStaticAgreementNew(buildStaticAgreementReq);
        } else {
            return getStaticAgreementOld(buildStaticAgreementReq, commonRequestParams);
        }
    }

    /**
     * 息费明细弹窗场景按资方实时查询静态协议列表（REQ-34839）。
     * <p>
     * 多资方弹窗下每个资方的协议各不相同，且试算缓存仅保存主借款资方上下文，
     * 因此此场景不读缓存，直接用链接回传的 assetBank/assetId 实时请求协议系统。
     *
     * @param req 静态协议请求（含 assetBank/assetId）
     * @return 该资方静态协议列表
     */
    private StaticAgreementResp getStaticAgreementByAsset(BuildStaticAgreementReq req) {
        AgreementContextParamsBo paramsBo = AgreementContextParamsBo.builder()
                .loanLifeToken(req.getLoanLifeToken())
                .uid(req.getUid())
                .assetBank(req.getAssetBank())
                .assetId(req.getAssetId())
                .lendType(req.getLendType())
                .lendAmount(req.getLendAmount())
                .stage(req.getStage())
                .lendCardId(req.getLendCardId())
                .repayCardId(req.getRepayCardId())
                .hasSelectedEquity(req.getHasSelectedEquity())
                // 按该资方从路由缓存取担保模式/费率
                .useRouteAssetCostInfo(true)
                .build();
        return buildStaticAgreementResp(getStaticContractsResp(paramsBo));
    }

    /**
     * 获取静态协议列表(新)
     *
     * @param req 获取静态协议参数
     * @return 静态协议列表
     */
    private StaticAgreementResp getStaticAgreementNew(BuildStaticAgreementReq req) {

        // 获取协议缓存信息
        String assetId = lendV2CacheService.getAssetProductId(req.getLoanLifeToken());
        String cacheKey = getAgreementCacheKey(req.getLoanLifeToken(), assetId, req.getLendAmount(), req.getStage(), req.getLendCardId(), BooleanUtils.isTrue(req.getHasSelectedEquity()));
        String cacheValue = cacheService.get(cacheKey);
        AgreementContextParamsBo paramsBo;
        if (StringUtils.isNotBlank(cacheValue)) {
            paramsBo = JSON.parseObject(cacheValue, AgreementContextParamsBo.class);
        } else {
            paramsBo = AgreementContextParamsBo.builder()
                    .loanLifeToken(req.getLoanLifeToken())
                    .assetId(assetId)
                    .uid(req.getUid())
                    .hasSelectedEquity(req.getHasSelectedEquity())
                    .assetBank(lendV2CacheService.getAssetBank(req.getLoanLifeToken()))
                    .build();
        }

        ShowStaticContractsResp staticContractResp = paramsBo.getShowStaticContractsResp();
        // 如果缓存为空实时从接口获取
        if (Objects.isNull(staticContractResp)) {
            // 调用协议系统获取协议信息
            staticContractResp = getStaticContractsResp(paramsBo);
        }
        return buildStaticAgreementResp(staticContractResp);
    }

    /**
     * 协议系统响应 → 静态协议列表响应
     *
     * @param staticContractResp 协议系统返回的静态协议目录
     * @return 静态协议列表响应，入参为空时返回空响应
     */
    private StaticAgreementResp buildStaticAgreementResp(ShowStaticContractsResp staticContractResp) {
        if (Objects.isNull(staticContractResp)) {
            return new StaticAgreementResp();
        }

        // 获取静态协议列表(剔除强弹的)
        List<StaticAgreementResp.StaticAgreement> staticAgreementList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(staticContractResp.getStaticContracts())) {
            staticContractResp.getStaticContracts().forEach(contract -> {
                staticAgreementList.add(StaticAgreementResp.StaticAgreement.builder()
                        .agreementName(contract.getContractName())
                        .agreementUrl(contract.getContractUrl())
                        .build());
            });
        }
        return StaticAgreementResp.builder()
                .staticAgreementList(staticAgreementList)
                .hint(staticContractResp.getHint())
                .title(staticContractResp.getTitle())
                .build();
    }

    /**
     * 获取静态协议列表(旧)，当前只有鸿蒙系统在走，等前端改造完，删除本代码
     *
     * @param buildStaticAgreementReq 静态协议列表组装参数
     * @param commonRequestParams     公共请求参数信息
     * @return
     */
    @NotNull
    private StaticAgreementResp getStaticAgreementOld(BuildStaticAgreementReq buildStaticAgreementReq, Map<String, String> commonRequestParams) {
        String lendType = buildStaticAgreementReq.getLendType();
        String loanLifeToken = buildStaticAgreementReq.getLoanLifeToken();
        String uid = StringUtils.isNotBlank(buildStaticAgreementReq.getUid()) ? buildStaticAgreementReq.getUid() : ParameterThreadLocal.getUid();
        String bizType;
        String assetBank = StringUtils.EMPTY;
        String assetProductId = StringUtils.EMPTY;
        Integer stage = buildStaticAgreementReq.getStage();
        Integer lendAmount = buildStaticAgreementReq.getLendAmount();
        String lendCardId = buildStaticAgreementReq.getLendCardId();
        String repayCardId = buildStaticAgreementReq.getRepayCardId();
        List<String> asyncAgreementListKey = buildStaticAgreementReq.getAsyncAgreementListKey();

        // 最终返回的数据
        StaticAgreementResp staticAgreementResp = new StaticAgreementResp();
        List<StaticAgreementResp.StaticAgreement> respList = Lists.newArrayList();

        // 先将所有静态协议放入临时List
        List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> allStaticAgreementList = Lists.newArrayList();
        if (LendTypeEnum.isHeavyPreLoan(lendType)) {
            bizType = lendV2CacheService.queryPreBizType(loanLifeToken);
            staticForPreLoan(loanLifeToken, allStaticAgreementList, null, lendType, uid, bizType, null, stage, lendAmount, lendCardId, repayCardId, null, respList);
        } else {
            bizType = lendV2CacheService.getBizType(loanLifeToken);
            assetBank = lendV2CacheService.getAssetBank(loanLifeToken);
            assetProductId = lendV2CacheService.getAssetProductId(loanLifeToken);
            staticForLoan(loanLifeToken, allStaticAgreementList, assetBank, lendType, uid, bizType, assetProductId, stage, lendAmount, lendCardId, repayCardId, asyncAgreementListKey, respList);
        }

        // by 配置的url链接去重
        if (CollectionUtils.isNotEmpty(allStaticAgreementList)) {
            List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> distinctAgreementUrlList = allStaticAgreementList.stream().filter(lendSchemeUtils.distinctByKey(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo::getAgreementUrl)).collect(Collectors.toList());
            // 根据配置url规则 去 contarct/esign or fundcore 获取最终协议url
            getStaticAgreementByConfigUrl(lendType, loanLifeToken, uid, bizType, assetBank, assetProductId, stage,
                    lendAmount, lendCardId, repayCardId, respList, distinctAgreementUrlList, commonRequestParams, staticAgreementResp);
        }

        staticAgreementResp.setStaticAgreementList(respList);
        staticAgreementResp.setTitle(lendSchemeConfigs.getMultiAgreementConfig().getPopUpCommonAgreement().getStaticAgreementTitle());
        return staticAgreementResp;
    }


    /**
     * 根据配置构建静态列表
     *
     * @param asyncAgreementListKey
     * @param respList
     * @param allStaticAgreementList
     * @param bank
     */
    private void dealStaticAgreementByConfPlus(List<String> asyncAgreementListKey, List<StaticAgreementResp.StaticAgreement> respList,
                                               List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> allStaticAgreementList,
                                               String bank, String lendType, String loanLifeToken, String uid, String bizType, String assetBank, String assetProductId, Integer stage,
                                               Integer lendAmount, String lendCardId, String repayCardId) {
        MultiAgreementConfig.PbcAgreementPopBoV2 pbcAgreementPopBoV2 = getNewPbcAgreementConfig(bank, lendType);
        // 取出配置协议
        MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreement = pbcAgreementPopBoV2.getStaticAgreement();
        List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> agreementList = staticAgreement.getAgreementList();

        // 获取所有非 H5链接 的静态协议url
        List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> filterH5AgreementList = agreementList.stream().filter(item -> StringUtils.isNotBlank(item.getAgreementUrl())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(filterH5AgreementList)) {
            allStaticAgreementList.addAll(filterH5AgreementList);
        }
        // 获取缓存中所有的协议列表 如果没有则不展示
        if (CollectionUtils.isEmpty(asyncAgreementListKey)) {
            return;
        }

        String asyncCacheKey = asyncAgreementListKey.stream().filter(item -> item.contains(HbLoandealConstants.ASYNC_REDIS_KEY_PREFIX) && item.contains(bank)).findFirst().orElse(null);
        if (StringUtils.isBlank(asyncCacheKey)) {
            return;
        }

        String preLendApplyRespJson = cacheService.get(asyncCacheKey);
        if (StringUtils.isBlank(preLendApplyRespJson)) {
            // 缓存没有的话直接请求资方
            getAsyncBankEsignByFund(respList, allStaticAgreementList, bank, lendType, loanLifeToken, uid, bizType, assetBank, stage, lendAmount, lendCardId, staticAgreement, asyncCacheKey);
            return;
        }

        PreLendApplyRespBo resp = JSON.parseObject(preLendApplyRespJson, PreLendApplyRespBo.class);
        String paramsInfo = cacheService.get("Params_" + asyncCacheKey);
        AsyncBuildAgreementParamsBo asyncBuildAgreementParamsBo = JSON.parseObject(paramsInfo, AsyncBuildAgreementParamsBo.class);
        // 缓存中存的是卡id 不是卡号
        String lendCardIdCache = asyncBuildAgreementParamsBo.getLendCardNo();
        if (StringUtils.isBlank(lendCardId)) {
            respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(resp.getAgreementName()).agreementUrl(resp.getAgreementUrl()).build());
            return;
        }

        // 缓存中的lendCardNo与请求的是否一致  确保切换卡不试算功能正常 缓存与前端传入的卡是否一致
        if (lendCardId.equals(lendCardIdCache)) {
            // 如果为空证明报错了
            if (StringUtils.isBlank(resp.getAgreementUrl())) {
                // 取兜底静态协议
                allStaticAgreementList.add(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo.builder()
                        .agreementUrl(staticAgreement.getDefaultStaticAgreementUrl())
                        .build());
            } else {
                respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(resp.getAgreementName()).agreementUrl(resp.getAgreementUrl()).build());
            }
        } else {
            // 否则直接请求资方
            getAsyncBankEsignByFund(respList, allStaticAgreementList, bank, lendType, loanLifeToken, uid, bizType, assetBank, stage, lendAmount, lendCardId, staticAgreement, asyncCacheKey);
        }
    }

    /**
     * 请求资方获取异步协议
     *
     * @param respList
     * @param allStaticAgreementList
     * @param bank
     * @param lendType
     * @param loanLifeToken
     * @param uid
     * @param bizType
     * @param assetBank
     * @param stage
     * @param lendAmount
     * @param lendCardId
     * @param staticAgreement
     * @param asyncCacheKey
     */
    private void getAsyncBankEsignByFund(List<StaticAgreementResp.StaticAgreement> respList, List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> allStaticAgreementList, String bank, String lendType, String loanLifeToken, String uid, String bizType, String assetBank, Integer stage, Integer lendAmount, String lendCardId, MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreement, String asyncCacheKey) {
        PreLendApplyResp preLendApplyResp = unionLoanService.preLend(UnionLoanReq.builder()
                .uid(uid).loanLifeToken(loanLifeToken).amount(lendAmount).bank(bank)
                .stage(stage)
                .lendType(lendType)
                .lendCardId(lendCardId)
                .build());
        if (Objects.isNull(preLendApplyResp) || StringUtils.isBlank(preLendApplyResp.getUrl())) {
            // 取兜底协议
            allStaticAgreementList.add(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo.builder()
                    .agreementUrl(staticAgreement.getDefaultStaticAgreementUrl())
                    .build());
        } else {
            MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo agreementBo = staticAgreement.getAgreementList().stream().filter(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo::getIsAsyncAgreement).findFirst().orElse(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo.builder().build());
            // 缓存基础参数，防止后续从缓存拿不到协议需要实时获取
            faceIdentifyService.cacheAsyncBuildAgreementParams(AsyncBuildAgreementParamsBo.builder()
                    .assetBank(assetBank).assetId(assetBank).bizType(bizType)
                    .lendAmount(lendAmount).lendCardNo(lendCardId)
                    .loanLifeToken(loanLifeToken)
                    .stage(stage).uid(uid).lendType(lendType).build(), asyncCacheKey);
            cacheService.set(asyncCacheKey, JSON.toJSONString(PreLendApplyRespBo.builder().agreementName(agreementBo.getAgreementName()).agreementUrl(preLendApplyResp.getUrl()).popupProtocolUrl(preLendApplyResp.getPopupProtocolUrl()).build()), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
            respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(agreementBo.getAgreementName()).agreementUrl(preLendApplyResp.getUrl()).build());
        }
    }

    /**
     * @param loanLifeToken
     * @param uid
     * @param assetBank
     * @param stage
     * @param lendAmount
     * @param lendType
     * @param bank
     * @param staticAgreement
     * @param asyncCacheKey
     */
    public void getAsyncStaticAgreementByCache(String loanLifeToken, String uid, String assetBank, Integer stage, Integer lendAmount, String lendType, String bank, MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreement, String asyncCacheKey, String lendCardNo) {
        MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo agreementBo = staticAgreement.getAgreementList().stream().filter(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo::getIsAsyncAgreement).findFirst().orElse(null);
        if (Objects.isNull(agreementBo)) {
            log.error("该资方:{}的异步缓存协议标识未配置", bank);
            return;
        }
        // 组装协议信息，异步处理
        startBuildAsyncAgreement(lendType, uid, loanLifeToken, assetBank, lendAmount, stage, asyncCacheKey, agreementBo.getAgreementName(), lendCardNo);
    }

    /**
     * 中禾信相关协议
     *
     * @param loanLifeToken
     * @param agreementEnum
     * @return
     */
    public List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> buildZHX(String loanLifeToken, AgreementEnum agreementEnum, LendTypeEnum lendTypeEnum) {
        List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = Lists.newArrayList();
        // 预借款强制阅读逻辑
        if (null != lendTypeEnum && LendTypeEnum.isHeavyPreLoan(lendTypeEnum.name()) && AgreementEnum.POPUP == agreementEnum) {
            appendZhxAndPeopleCredit(loanLifeToken, allAppendAgreementList, agreementEnum);
            return allAppendAgreementList;
        }
        String accountTypes = lendV2CacheService.getAccountType(loanLifeToken);
        if (StringUtils.isNotBlank(accountTypes)) {
            String[] splitAccountTypeList = accountTypes.split(HbLoandealConstants.FEN_GE_CHAR);
            List<String> accountTypeList = Arrays.stream(splitAccountTypeList).distinct().collect(Collectors.toList());
            for (String accountType : accountTypeList) {
                // 判断中禾信禾和重庆小贷的逻辑
                appendZHXAgreement(loanLifeToken, allAppendAgreementList, accountType, agreementEnum);
            }
        }
        return allAppendAgreementList;
    }

    /**
     * by轻重无脑加静态/强弹
     *
     * @param loanLifeToken
     * @param agreementEnum
     * @return
     */
    public List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> buildAgreementByAccountType(String loanLifeToken, AgreementEnum agreementEnum) {
        String accountTypes = lendV2CacheService.getAccountType(loanLifeToken);
        List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = Lists.newArrayList();
        if (StringUtils.isBlank(accountTypes)) {
            return allAppendAgreementList;
        }

        // 多资方判断
        String[] splitAccountTypeList = accountTypes.split(HbLoandealConstants.FEN_GE_CHAR);
        List<String> accountTypeList = Arrays.stream(splitAccountTypeList).distinct().collect(Collectors.toList());
        for (String accountType : accountTypeList) {
            AppendAgreementByHLConfig appendAgreementByAccountType = lendSchemeConfigs.getAppendAgreementByAccountType();
            if (Objects.isNull(appendAgreementByAccountType) || Objects.isNull(appendAgreementByAccountType.getPbcAgreement())) {
                continue;
            }

            Map<String, AppendAgreementByHLConfig.AppendAgreementBo> pbcAgreement = appendAgreementByAccountType.getPbcAgreement();
            AppendAgreementByHLConfig.AppendAgreementBo appendAgreementBo = pbcAgreement.get(accountType);
            if (Objects.isNull(appendAgreementBo)) {
                continue;
            }

            List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> appendAgreementBoList;
            if (agreementEnum.name().equals(AgreementEnum.STATIC.name())) {
                appendAgreementBoList = appendAgreementBo.getStaticAgreement().getAgreementList();
            } else {
                appendAgreementBoList = appendAgreementBo.getPopUpAgreement().getAgreementList();
            }
            if (CollectionUtils.isNotEmpty(appendAgreementBoList)) {
                allAppendAgreementList.addAll(appendAgreementBoList);
            }
        }
        return allAppendAgreementList;
    }


    /**
     * 构建中禾信和重庆人行(预借款和主营)
     *
     * @param zhxAppendAgreementList
     * @param accountType
     */
    public void appendZHXAgreement(String loanLiftToken, List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> zhxAppendAgreementList, String accountType, AgreementEnum agreementEnum) {
        // 主营判断逻辑
        if (switchConfigService.judgeLendPbcAgreementPopupSwitch() && HbloandealConstants.HEAVY.equals(accountType)) {
            appendZhxAndPeopleCredit(loanLiftToken, zhxAppendAgreementList, agreementEnum);
        }
    }

    /**
     * 构建中禾信和重庆人行逻辑
     *
     * @param loanLiftToken
     * @param zhxAppendAgreementList
     * @param agreementEnum
     */
    public void appendZhxAndPeopleCredit(String loanLiftToken, List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> zhxAppendAgreementList, AgreementEnum agreementEnum) {
        RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = configs.getRebuildPbcAgreementPopConfigs();
        // 重庆小贷人行征信逻辑判断（从缓存中取）
        boolean needSignPeopleCredit = faceIdentifyService.queryNeedPeopleCreditByTrialScheme(loanLiftToken, rebuildPbcAgreementPopConfigs);

        // 中禾信人行征信逻辑判断
        boolean needZhx = rebuildPbcAgreementPopConfigs.getNeedZhx();

        // 中禾信
        PbcAgreementPopBo.AgreementBo zhxAgreementBo = rebuildPbcAgreementPopConfigs.getZhxAgreementBo();

        // 重庆人行
        PbcAgreementPopBo.AgreementBo peopleCreditAgreementBo = rebuildPbcAgreementPopConfigs.getPeopleCreditAgreementBo();

        // 重庆人行和中合信二合一协议
        PbcAgreementPopBo.AgreementBo peopleCreditAndZhxAgreementBo = rebuildPbcAgreementPopConfigs.getPeopleCreditAndZhxAgreementBo();

        // 二合一
        if (needSignPeopleCredit && needZhx) {
            if (AgreementEnum.STATIC.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(peopleCreditAndZhxAgreementBo.getAgreementName())
                        .agreementUrl(peopleCreditAndZhxAgreementBo.getAgreementUrl())
                        .build());
            }

            if (AgreementEnum.POPUP.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(peopleCreditAndZhxAgreementBo.getAgreementName())
                        .agreementUrl(peopleCreditAndZhxAgreementBo.getAgreementUrl())
                        .countDownTimes(rebuildPbcAgreementPopConfigs.getCountDownTimes())
                        .needCountDown(rebuildPbcAgreementPopConfigs.getNeedCountDown())
                        .needSlideDown(rebuildPbcAgreementPopConfigs.getNeedSlideDown())
                        .slideDownDesc(rebuildPbcAgreementPopConfigs.getSlideDownDesc())
                        .popButtonName(rebuildPbcAgreementPopConfigs.getPopButtonName())
                        .title(rebuildPbcAgreementPopConfigs.getTitle())
                        .build());
            }
            return;
        }

        // 只要重庆人行
        if (needSignPeopleCredit) {
            if (AgreementEnum.STATIC.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(peopleCreditAgreementBo.getAgreementName())
                        .agreementUrl(peopleCreditAgreementBo.getAgreementUrl())
                        .build());
            }

            if (AgreementEnum.POPUP.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(peopleCreditAgreementBo.getAgreementName())
                        .agreementUrl(peopleCreditAgreementBo.getAgreementUrl())
                        .countDownTimes(rebuildPbcAgreementPopConfigs.getCountDownTimes())
                        .needCountDown(rebuildPbcAgreementPopConfigs.getNeedCountDown())
                        .needSlideDown(rebuildPbcAgreementPopConfigs.getNeedSlideDown())
                        .slideDownDesc(rebuildPbcAgreementPopConfigs.getSlideDownDesc())
                        .popButtonName(rebuildPbcAgreementPopConfigs.getPopButtonName())
                        .title(rebuildPbcAgreementPopConfigs.getTitle())
                        .build());
            }
            return;
        }

        // 只要中禾信
        if (needZhx) {
            if (AgreementEnum.STATIC.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(zhxAgreementBo.getAgreementName())
                        .agreementUrl(zhxAgreementBo.getAgreementUrl())
                        .build());
            }

            if (AgreementEnum.POPUP.name().equals(agreementEnum.name())) {
                zhxAppendAgreementList.add(AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo.builder()
                        .agreementName(zhxAgreementBo.getAgreementName())
                        .agreementUrl(zhxAgreementBo.getAgreementUrl())
                        .countDownTimes(rebuildPbcAgreementPopConfigs.getCountDownTimes())
                        .needCountDown(rebuildPbcAgreementPopConfigs.getNeedCountDown())
                        .needSlideDown(rebuildPbcAgreementPopConfigs.getNeedSlideDown())
                        .slideDownDesc(rebuildPbcAgreementPopConfigs.getSlideDownDesc())
                        .popButtonName(rebuildPbcAgreementPopConfigs.getPopButtonName())
                        .title(rebuildPbcAgreementPopConfigs.getTitle())
                        .build());
            }
        }
    }

    /**
     * 中禾信和重庆人行强弹逻辑判断
     *
     * @param loanLiftToken
     */
    public boolean zhxAndPeopleCreditShow(String loanLiftToken) {
        RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs = configs.getRebuildPbcAgreementPopConfigs();
        // 重庆小贷人行征信逻辑判断（从缓存中取）
        boolean needSignPeopleCredit = faceIdentifyService.queryNeedPeopleCreditByTrialScheme(loanLiftToken, rebuildPbcAgreementPopConfigs);

        // 中禾信人行征信逻辑判断
        boolean needZhx = rebuildPbcAgreementPopConfigs.getNeedZhx();

        if (!needSignPeopleCredit && !needZhx) {
            return false;
        }
        return true;
    }

    /**
     * 根据新协议流程获取配置
     *
     * @param bank     资方
     * @param lendType 借款类型
     * @return 配置返回
     */
    public MultiAgreementConfig.PbcAgreementPopBoV2 getNewPbcAgreementConfig(String bank, String lendType) {
        Map<String, MultiAgreementConfig.PbcAgreementPopBoV2> pbcAgreement = lendSchemeConfigs.getMultiAgreementConfig().getPbcAgreement();
        MultiAgreementConfig.PbcAgreementPopBoV2 pbcAgreementPopBoV2;
        if (LendTypeEnum.isHeavyPreLoan(lendType)) {
            pbcAgreementPopBoV2 = pbcAgreement.get(LendTypeEnum.PRELOAN.name());
        } else {
            pbcAgreementPopBoV2 = pbcAgreement.get(bank);
        }
        if (Objects.isNull(pbcAgreementPopBoV2)) {
            pbcAgreementPopBoV2 = pbcAgreement.get(DEFAULT_CONFIG);
        }
        return pbcAgreementPopBoV2;
    }

    /**
     * 根据配置中url规则获取静态协议列表
     *
     * @param loanLifeToken
     * @param uid
     * @param bizType
     * @param assetBank
     * @param assetProductId
     * @param stage
     * @param lendAmount
     * @param lendCardId
     * @param repayCardId
     * @param respList
     */
    private void getStaticAgreementByConfigUrl(String lendType, String loanLifeToken, String uid, String bizType, String assetBank, String assetProductId, Integer stage,
                                               Integer lendAmount, String lendCardId, String repayCardId, List<StaticAgreementResp.StaticAgreement> respList,
                                               List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> finalAgreementUrlList, Map<String, String> commonRequestParams, StaticAgreementResp staticAgreementResp) {
        for (MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo agreementBo : finalAgreementUrlList) {
            String agreementUrl = agreementBo.getAgreementUrl();

            // 本地协议直接拼接到list里面
            if (agreementUrl.contains(HbLoandealConstants.STATIC_CONTRACT)) {
                respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(agreementBo.getAgreementName()).agreementUrl(agreementUrl).build());
            }

            // 从协议系统获取 protocolTrigger
            if (agreementUrl.startsWith(HbLoandealConstants.HUANBEI_URL)) {
                if (agreementUrl.contains(HbLoandealConstants.PROTOCOL_TRIGGER)) {
                    String protocolTrigger = getUrlParams(agreementUrl).get(HbLoandealConstants.PROTOCOL_TRIGGER);
                    if (StringUtils.isBlank(protocolTrigger)) {
                        continue;
                    }
                    Map<String, String> hashMap = Maps.newHashMap();
                    hashMap.put(HbLoandealConstants.PROTOCOL_TRIGGER, protocolTrigger);
                    hashMap.putAll(commonRequestParams);
                    // 构建协议系统参数
                    buildContractParams(lendType, loanLifeToken, uid, bizType, assetBank, assetProductId, stage, lendAmount, lendCardId, repayCardId, agreementBo, hashMap);
                    // 获取静态协议列表
                    StaticContractCatalogResp staticContractCatalogsV3Resp = contractFeignClient.getStaticContractCatalogsV3(protocolTrigger, hashMap);
                    if (Objects.nonNull(staticContractCatalogsV3Resp) && CollectionUtils.isNotEmpty(staticContractCatalogsV3Resp.getProtocols())) {
                        // 借款5.0 设置协议列表提示语
                        staticAgreementResp.setHint(staticContractCatalogsV3Resp.getHint());
                        List<StaticContractResp> staticContractRespList = JSON.parseArray(JSON.toJSONString(staticContractCatalogsV3Resp.getProtocols()), StaticContractResp.class);
                        staticContractRespList.forEach(item -> respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(item.getLabel()).agreementUrl(item.getJumpUrl()).build()));
                    }
                }
            }

            // 从资方获取
            if (agreementUrl.contains(HbLoandealConstants.CONTRACT_TYPE)) {
                String contractType = getUrlParams(agreementUrl).get(HbLoandealConstants.CONTRACT_TYPE);
                String bankEnum = getUrlParams(agreementUrl).get(HbLoandealConstants.BANK_ENUM);
                if (StringUtils.isBlank(contractType) || StringUtils.isBlank(bankEnum)) {
                    continue;
                }
                // 构建fundcore请求参数
                ListContractUrlReq listContractUrlReq = buildFundCoreReq(loanLifeToken, uid, assetBank, stage, lendAmount, contractType, bankEnum);
                ListContractUrlResp listContractUrlResp = bankGatewayProxyService.buildMultiContractUrl(listContractUrlReq);
                if (Objects.nonNull(listContractUrlResp) && Objects.nonNull(listContractUrlResp.getStatus()) && StatusEnum.SUCCESS.name().equals(listContractUrlResp.getStatus().name())) {
                    if (CollectionUtils.isNotEmpty(listContractUrlResp.getContractList())) {
                        for (ListContractUrlResp.Contract contract : listContractUrlResp.getContractList()) {
                            respList.add(StaticAgreementResp.StaticAgreement.builder().agreementName(contract.getContractName()).agreementUrl(contract.getUrl()).build());
                        }
                    }
                }
            }
        }
    }


    /**
     * 构建fundcore参数列表
     *
     * @param loanLifeToken
     * @param uid
     * @param assetBank
     * @param stage
     * @param lendAmount
     * @param contractType
     * @param bankEnum
     * @return
     */
    private ListContractUrlReq buildFundCoreReq(String loanLifeToken, String uid, String assetBank, Integer
            stage, Integer lendAmount, String contractType, String bankEnum) {
        ListContractUrlReq listContractUrlReq = new ListContractUrlReq();
        //众安保险需要
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        if (CollectionUtils.isNotEmpty(specialBanks) && specialBanks.contains(assetBank)) {
            Map<String, BigDecimal> landBankRateMap = lendV2CacheService.queryLandBankCacheRate(uid);
            if (org.apache.commons.collections4.MapUtils.isNotEmpty(landBankRateMap)) {
                BigDecimal discountRate = landBankRateMap.get(LAND_BANK_RATE_CASH_LENDRATEIRR);
                if (discountRate != null) {
                    listContractUrlReq.setDiscountRate(String.valueOf(discountRate));
                }
            }
            listContractUrlReq.setAmount(lendAmount);
            listContractUrlReq.setLendToken(loanLifeToken);
        }
        listContractUrlReq.setUid(uid);
        listContractUrlReq.setContractType(contractType);
        listContractUrlReq.setStage(stage);
        listContractUrlReq.setBankEnum(bankEnum);
        return listContractUrlReq;
    }


    /**
     * 构建contract接口公参
     *
     * @param loanLifeToken
     * @param uid
     * @param bizType
     * @param assetBank
     * @param assetProductId
     * @param stage
     * @param lendAmount
     * @param lendCardId
     * @param repayCardId
     * @param agreementBo
     * @param hashMap
     */
    private void buildContractParams(String lendType, String loanLifeToken, String uid, String bizType, String
            assetBank, String
                                             assetProductId, Integer stage, Integer lendAmount, String lendCardId, String
                                             repayCardId, MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo
                                             agreementBo, Map<String, String> hashMap) {
        // 协议系统参数增加特殊参数 会替换域名给静态协议url
        hashMap.put("consulServer", getAppUrl());
        // 获取公参列表commonRequestParams和构建协议其他参数
        hashMap.put("bank", assetBank);
        hashMap.put("useStep", "LOAN_STEP");
        hashMap.put("businessType", bizType);
        hashMap.put("lendType", lendType);
        if (1 == configs.getLendAgreementAddGray()) {
            if (StringUtil.isNotEmpty(assetProductId)) {
                hashMap.put("assetId", assetProductId);
            }
            //增加productCd字段(灵活还款需求后-优先判断le路由返回的)
            String productCd = lendV2CacheService.queryFreeRepayProductCd(loanLifeToken);
            if (StringUtil.isNotEmpty(productCd)) {
                hashMap.put("productCd", productCd);
            }
        }
        String lendAmountStr = String.valueOf(lendAmount);
        hashMap.put("principle", lendAmountStr);
        hashMap.put("stage", String.valueOf(stage));

        if (!agreementBo.getAgreementUrl().contains("protocolTrigger")) {
            if (BusinessTypeEnum.CASH.name().equals(bizType)) {
                hashMap.put("protocolTrigger", "LOAN_CASH_STEP");
            } else if (BusinessTypeEnum.HUGE_LOAN.name().equals(bizType)) {
                hashMap.put("protocolTrigger", "HUGE_LOAN");
            } else if (BusinessTypeEnum.BUSINESS_LOAN.name().equals(bizType)) {
                hashMap.put("protocolTrigger", "BUSINESS_LOAN");
            } else {
                hashMap.put("protocolTrigger", "");
            }
        }

        if (StringUtils.isNotBlank(lendCardId)) {
            CardBo lendCard = cardDelegator.getCardsByCardId(lendCardId);
            if (Objects.nonNull(lendCard)) {
                hashMap.put("lendCardNo", lendCard.getCardNo());
                List<String> agreementBankNameList = configs.getAgreementBankNameListConfig();
                if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.get(0).equals("ALL")) {
                    hashMap.put("lendCardName", lendCard.getBankName());
                } else if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.contains(assetBank)) {
                    hashMap.put("lendCardName", lendCard.getBankName());
                } else {
                    hashMap.put("lendCardName", lendCard.getCardName());
                }
            }
        }

        if (StringUtils.isNotBlank(repayCardId)) {
            CardBo repayCard = cardDelegator.getCardsByCardId(repayCardId);
            if (Objects.nonNull(repayCard)) {
                hashMap.put("repayCardNo", repayCard.getCardNo());
                List<String> agreementBankNameList = configs.getAgreementBankNameListConfig();
                if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.get(0).equals("ALL")) {
                    hashMap.put("repayCardName", repayCard.getBankName());
                } else if (CollectionUtils.isNotEmpty(agreementBankNameList) && agreementBankNameList.contains(assetBank)) {
                    hashMap.put("repayCardName", repayCard.getBankName());
                } else {
                    hashMap.put("repayCardName", repayCard.getCardName());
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
                    hashMap.put("discountRate", discountRate.toString());
                }

            }
            hashMap.put("amount", String.valueOf(lendAmount));
            hashMap.put("lendToken", loanLifeToken);
        }
        //轻资产需要展示多资方协议but不从资金获取的资方
        List<String> moreAgreementLightBanks = configs.getMoreAgreementLightBanks();
        if (CollectionUtils.isNotEmpty(moreAgreementLightBanks) && moreAgreementLightBanks.contains(assetBank)) {
            hashMap.put("amount", String.valueOf(lendAmount));
        }
        //断直连模式
        String businessModel = lendV2CacheService.queryBusinessModel(loanLifeToken);
        if (StringUtil.isNotEmpty(businessModel)) {
            hashMap.put("businessModel", businessModel);
        }
        //资金担保模式
        String fundGuaranteeMode = lendV2CacheService.queryFundGuaranteeMode(loanLifeToken);
        if (StringUtil.isNotEmpty(fundGuaranteeMode)) {
            hashMap.put("fundGuaranteeMode", fundGuaranteeMode);
        }
        // 借款用途
        String choosePurpose = lendV2CacheService.queryChoosePurpose(loanLifeToken);
        if (StringUtil.isNotEmpty(choosePurpose)) {
            hashMap.put("loanUsage", choosePurpose);
        }
        // 资金成本
        String irrPreposition = lendV2CacheService.queryCapitalIRRPreposition(loanLifeToken);
        if (StringUtil.isNotEmpty(irrPreposition)) {
            hashMap.put("feeRate", irrPreposition);
        }
    }


    /**
     * 获取配置url中问号后所有的参数值
     *
     * @param urlString url
     * @return map
     */
    private static Map<String, String> getUrlParams(String urlString) {
        String query = urlString.replaceAll("\\s+", "").substring(urlString.indexOf("?") + 1);
        Map<String, String> params = new HashMap<>();
        try {
            String decodedQuery = URLDecoder.decode(query, "UTF-8");
            for (String param : decodedQuery.split("&")) {
                String[] keyValue = param.split("=");
                String key = keyValue[0];
                String value = keyValue.length > 1 ? keyValue[1] : "";
                params.put(key, value);
            }
        } catch (Exception e) {
            log.warn("配置中url报错", e);
        }
        return params;
    }

    /**
     * 处理静态协议是否展示的组合逻辑
     *
     * @return true 展示 false 不展示
     */
    public Boolean showStatic(String loanLifeToken, String assetBank, String accountType) {
        // 异步获取协议的 MSXF需要强弹
        if (configs.getShowAgreementBankList().contains(assetBank)) {
            return false;
        }

        // 判断中禾信禾和重庆小贷的逻辑
        if (Boolean.TRUE.equals(switchConfigService.judgeLendPbcAgreementPopupSwitch()) && HbloandealConstants.HEAVY.equals(accountType) && zhxAndPeopleCreditShow(loanLifeToken)) {
            return false;
        }

        // 根据新协议配置获取标识
        MultiAgreementConfig multiAgreementConfig = lendSchemeConfigs.getMultiAgreementConfig();
        if (Objects.nonNull(multiAgreementConfig)) {
            MultiAgreementConfig.PbcAgreementPopBoV2 pbcAgreementPopBoV2 = multiAgreementConfig.getPbcAgreement().get(assetBank);
            if (Objects.isNull(pbcAgreementPopBoV2)) {
                return true;
            }

            MultiAgreementConfig.PbcAgreementPopBoV2.StaticAgreementBo staticAgreement = pbcAgreementPopBoV2.getStaticAgreement();
            MultiAgreementConfig.PbcAgreementPopBoV2.PopUpAgreementBo popUpAgreement = pbcAgreementPopBoV2.getPopUpAgreement();

            // 先判断大配置中是否配置了强弹协议
            if (Objects.nonNull(popUpAgreement) && CollectionUtils.isNotEmpty(popUpAgreement.getAgreementList())
                    && popUpAgreement.getAgreementList().stream().anyMatch(item -> StringUtils.isNotBlank(item.getAgreementUrl()))) {
                return false;
            } else {
                // by轻重配置如果配置了强弹
                AppendAgreementByHLConfig appendAgreementByAccountType = lendSchemeConfigs.getAppendAgreementByAccountType();
                if (Objects.nonNull(appendAgreementByAccountType) && StringUtils.isNotBlank(accountType)) {
                    AppendAgreementByHLConfig.AppendAgreementBo appendAgreementBo = appendAgreementByAccountType.getPbcAgreement().get(accountType);
                    if (Objects.nonNull(appendAgreementBo)) {
                        AppendAgreementByHLConfig.AppendAgreementBo.PopUpAgreementBo popUpAgreementByAccountType = appendAgreementBo.getPopUpAgreement();
                        if (Objects.nonNull(popUpAgreementByAccountType) && CollectionUtils.isNotEmpty(popUpAgreementByAccountType.getAgreementList())
                                && popUpAgreementByAccountType.getAgreementList().stream().anyMatch(item -> StringUtils.isNotBlank(item.getAgreementUrl()))) {
                            return false;
                        }
                    }
                }

                if (Objects.isNull(staticAgreement)) {
                    return false;
                }
                // 返回静态协议配置的值
                return staticAgreement.getShowAgreement();
            }
        }
        return false;
    }


    /**
     * 代理计算并获取资产贷款协议
     * <p>
     * 此方法作为代理方法，用于统计执行耗时等切面信息
     * 它使用了CostTimeAopSlice注解来统计方法执行时间，以便于性能监控和优化
     *
     * @param req            贷款方案请求对象，版本2
     * @param lendType       贷款类型，标识贷款的种类
     * @param uid            用户ID，唯一标识用户
     * @param loanLifeToken  贷款生活周期令牌，用于标识贷款过程中的一个特定阶段
     * @param assetBank      资产银行，标识与贷款相关的银行
     * @param bizType        业务类型，标识贷款所涉及的具体业务种类
     * @param lendAmount     贷款金额，单位为元
     * @param stage          贷款期数，标识贷款分期的期数
     * @param lendCardNo     贷款卡号，用于标识用户贷款时使用的银行卡
     * @param repayCardNo    还款卡号，用于标识用户还款时使用的银行卡
     * @param assetId        资产ID，用于标识特定的贷款资产
     * @param agreementPopup 协议是否强弹
     * @return 返回资产贷款协议响应对象，包含计算和获取协议的相关信息
     */
    @CostTimeAopSlice
    public AssetLoanAgreementResp proxyCostAgreement(TrialSchemeV2Req req, String lendType, String uid, String loanLifeToken,
                                                     String assetBank, String bizType, Integer lendAmount, Integer stage,
                                                     String lendCardNo, String repayCardNo, String assetId, Boolean agreementPopup) {
        return obtainAssetLoanAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId, req, agreementPopup);
    }


    /**
     * 协议新流程 只支持组件化
     *
     * @return
     */
    public AssetLoanAgreementResp obtainAssetLoanAgreement(String lendType, String uid, String loanLifeToken, String assetBank,
                                                           String bizType, Integer lendAmount, Integer stage,
                                                           String lendCardNo, String repayCardNo, String assetId, TrialSchemeV2Req req, Boolean agreementPopup) {

        if (BooleanUtils.isTrue(switchConfigService.getAgreementConfBetterSwitch(assetBank))) {
            return getAssetLoanAgreementNew(AgreementContextParamsBo.builder()
                    .lendType(lendType)
                    .uid(uid)
                    .loanLifeToken(loanLifeToken)
                    .assetBank(assetBank)
                    .bizType(bizType)
                    .lendAmount(lendAmount)
                    .stage(stage)
                    .lendCardId(lendCardNo)
                    .repayCardId(repayCardNo)
                    .assetId(assetId)
                    .hasSelectedEquity(req.getHasSelectedEquity())
                    .agreementPopup(agreementPopup)
                    // 试算主链路入口：协议预缓存的费率口径取借款级缓存试算，不在异步链路里再次同步试算（REQ-35008）
                    .fromTrialScheme(true)
                    .build());
        } else {
            return getAssetLoanAgreementOld(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId);
        }

    }

    /**
     * 获取协议信息新流程 REQ-30180
     *
     * @param params 组装借款协议链接相关的业务参数信息
     * @return 协议信息
     */
    public AssetLoanAgreementResp getAssetLoanAgreementNew(AgreementContextParamsBo params) {

        PbcAgreementPopBo licenseAgreement;
        // 获取当前要展示协议的基本配置信息
        Map<String, PbcAgreementPopBo> licenseAgreementMap = configs.getAgreementConf();
        if (StringUtils.isBlank(params.getAssetBank()) || Objects.isNull(licenseAgreementMap.get(params.getAssetBank()))) {
            licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        } else {
            licenseAgreement = licenseAgreementMap.get(params.getAssetBank());
        }

        // 配置协议处理
        licenseAgreementHandle(licenseAgreement, params);

        // 调用协议系统判断当前协议是否需强弹
        judgeAgreementShowAgreement(params, licenseAgreement);

        // 人行协议强制阅读处理
        handlePbcAgreementPop(licenseAgreement, params.getLoanLifeToken());

        // 轻资产还享借协议处理
        handleLightAssetAgreement(licenseAgreement, licenseAgreementMap, params);

        // 缓存协议信息
        cacheAgreement(params, licenseAgreement);

        // 组装协议返回信息
        return lendMatchManage.buildAssetLoanAgreementLendV3(licenseAgreement);
    }

    /**
     * 处理人行协议强制阅读处理
     *
     * @param licenseAgreement 协议信息
     * @param loanLifeToken    借款流水号
     */
    private void handlePbcAgreementPop(PbcAgreementPopBo licenseAgreement, String loanLifeToken) {

        faceIdentifyService.rebuildPbcAgreementPopBo(licenseAgreement, loanLifeToken, false);
        // 判断当前人行协议是否需要强弹，如果需要则取default的协议弹出配置
        if (BooleanUtils.isTrue(licenseAgreement.getNeedPeopleCredit())) {
            PbcAgreementPopBo pbcAgreementConf = configs.getAgreementConf().get(CommonConstants.DEFAULT_CONFIG);
            licenseAgreement.setNeedCountDown(pbcAgreementConf.getNeedCountDown());
            licenseAgreement.setCountDownTimes(pbcAgreementConf.getCountDownTimes());
            licenseAgreement.setCheckPopDesc(pbcAgreementConf.getCheckPopDesc());
            licenseAgreement.setPopButtonName(pbcAgreementConf.getPopButtonName());
        }

    }

    /**
     * 协议配置处理 链接后需要拼接接口请求参数信息
     *
     * @param licenseAgreement 配置获取到的协议信息
     * @param params           借款相关部分参数
     */
    private void licenseAgreementHandle(PbcAgreementPopBo licenseAgreement, AgreementContextParamsBo params) {

        if (Objects.isNull(licenseAgreement) || CollectionUtils.isEmpty(licenseAgreement.getAgreementList())) {
            return;
        }
        for (PbcAgreementPopBo.AgreementBo agreement : licenseAgreement.getAgreementList()) {
            agreement.setAgreementUrl(handleAgreementUrlParams(agreement.getAgreementUrl(), params));
        }

    }

    /**
     * 处理协议链接参数
     *
     * @param agreementUrl 协议链接
     * @param params       借款相关参数
     */
    private String handleAgreementUrlParams(String agreementUrl, AgreementContextParamsBo params) {

        if (StringUtils.isBlank(agreementUrl)) {
            return agreementUrl;
        }
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "loanLifeToken", params.getLoanLifeToken());
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "uid", params.getUid());
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "repayCardId", params.getRepayCardId());
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendCardId", params.getLendCardId());
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "stage", String.valueOf(params.getStage()));
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendAmount", String.valueOf(params.getLendAmount()));
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "lendType", params.getLendType());
        agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "hasSelectedEquity", String.valueOf(BooleanUtils.isTrue(params.getHasSelectedEquity())));
        // 息费明细弹窗场景（REQ-34839）才在协议链接上额外拼接资方维度参数
        if (BooleanUtils.isTrue(params.getAppendAssetParam())) {
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "assetBank", params.getAssetBank());
            agreementUrl = StringUtil.addParamsForUrl(agreementUrl, "assetId", params.getAssetId());
        }
        return agreementUrl;
    }

    /**
     * 获取配置中的固定借款协议列表（已拼接业务参数），供息费明细弹窗按资方追加到协议列表末尾（REQ-34839）。
     * <p>
     * 取值方式对齐 {@link #getAssetLoanAgreementNew}：按 assetBank 取配置，缺失回退 default。
     * 与 V1 不同的是，这里构建新的 {@link PbcAgreementPopBo.AgreementBo} 返回，不修改共享配置对象，
     * 避免多次调用对同一配置链接重复拼接参数。
     *
     * @param assetBank 资方编码（取各资方自己的 bankCode）
     * @param assetId   资金包编码（取各资方自己的 assetId，用于协议链接拼接）
     * @param params    协议链接拼接所需的业务参数
     * @return 已拼接参数的固定协议列表，无配置时返回空列表
     */
    public List<PbcAgreementPopBo.AgreementBo> getFixedConfigAgreements(String assetBank, String assetId, AgreementContextParamsBo params) {
        Map<String, PbcAgreementPopBo> licenseAgreementMap = configs.getAgreementConf();
        PbcAgreementPopBo licenseAgreement;
        if (StringUtils.isBlank(assetBank) || Objects.isNull(licenseAgreementMap.get(assetBank))) {
            licenseAgreement = licenseAgreementMap.get(CommonConstants.DEFAULT_CONFIG);
        } else {
            licenseAgreement = licenseAgreementMap.get(assetBank);
        }
        if (Objects.isNull(licenseAgreement) || CollectionUtils.isEmpty(licenseAgreement.getAgreementList())) {
            return Collections.emptyList();
        }
        // 按该资方派生参数：链接拼接 assetBank/assetId 用当前资方自己的值
        AgreementContextParamsBo lenderParams = params.toBuilder()
                .assetBank(assetBank)
                .assetId(assetId)
                .build();
        return licenseAgreement.getAgreementList().stream()
                .map(agreement -> PbcAgreementPopBo.AgreementBo.builder()
                        .agreementName(agreement.getAgreementName())
                        .agreementUrl(handleAgreementUrlParams(agreement.getAgreementUrl(), lenderParams))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 1.缓存试算获取到的协议内容
     * 2.缓存从协议系统获取的要展示的静态协议信息
     *
     * @param params 协议参数
     */
    private void cacheAgreement(AgreementContextParamsBo params, PbcAgreementPopBo licenseAgreement) {

        // 缓存试算获取到的协议内容
        lendV2CacheService.cacheAgreementData(params.getLoanLifeToken(), licenseAgreement);

        // 异步调用协议系统获取协议列表给后续用户点击查看静态协议/强弹协议使用
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        // 缓存获取协议的基本参数,返回缓存key
        String agreementParamsKey = cacheAgreementData(params);

        // 开启异步线程获取协议
        executorService.execute(() -> {
            // 设置公参
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);

            cacheAgreementInfo(params, agreementParamsKey);
        });
    }

    /**
     * @param params             协议参数信息
     * @param agreementParamsKey 缓存协议的信息的key
     */
    private void cacheAgreementInfo(AgreementContextParamsBo params, String agreementParamsKey) {

        // 调用协议系统获取协议信息
        ShowStaticContractsResp resp = getStaticContractsResp(params);

        // 协议不为空，存入缓存
        if (Objects.nonNull(resp)) {
            params.setShowStaticContractsResp(resp);
            cacheService.set(agreementParamsKey, JSON.toJSONString(params), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);
        }
    }

    /**
     * 调用协议系统获取协议信息
     *
     * @param params 协议获取上下文参数
     * @return 协议信息
     */
    public ShowStaticContractsResp getStaticContractsResp(AgreementContextParamsBo params) {
        try {
            // 请求协议系统获取协议信息
            ShowStaticContractsReq req = buildStaticContractReq(params);
            BaseResponse<ShowStaticContractsResp> resp = contractFeignClient.showStaticCatalogsV5(req);
            boolean success = (ResponseCodeEnum.SUCCESS.getCode().equals(resp.getCode()) || ResponseCodeEnum.PART_SUCCESS.getCode().equals(resp.getCode()))
                    && Objects.nonNull(resp.getData())
                    && CollectionUtils.isNotEmpty(resp.getData().getStaticContracts());
            if (success) {
                return resp.getData();
            } else {
                logMonitorService.sendContractRespErr(params);
                return null;
            }
        } catch (Exception e) {
            log.error("获取协议信息系统异常,{}", JSON.toJSONString(params), e);
            return null;
        }
    }

    /**
     * 批量获取多资方协议（REQ-34839 息费明细改造）
     * <p>
     * 单次批量调用协议平台 showStaticCatalogsV5Batch，一次传入所有外露资方。
     * 调用方需先通过 {@link #buildStaticContractReq} 构建基础请求，并清除 condition 中的 banks/assetIds。
     *
     * @param baseReq      基础协议请求（condition 中 banks/assetIds 已置空）
     * @param bankAssetIds 外露资方列表（含 assetBank + assetId）
     * @return 批量响应，失败返回 null
     */
    public ShowStaticContractsBatchResp getStaticContractsBatch(ShowStaticContractsReq baseReq,
                                                                List<ShowStaticContractsBatchReq.BankAssetId> bankAssetIds) {
        try {
            ShowStaticContractsBatchReq batchReq = new ShowStaticContractsBatchReq();
            batchReq.setShowStaticContractsReq(baseReq);
            batchReq.setBankAssetIds(bankAssetIds);

            BaseResponse<ShowStaticContractsBatchResp> resp = contractFeignClient.showStaticCatalogsV5Batch(batchReq);
            boolean success = (ResponseCodeEnum.SUCCESS.getCode().equals(resp.getCode()) || ResponseCodeEnum.PART_SUCCESS.getCode().equals(resp.getCode()))
                    && Objects.nonNull(resp.getData())
                    && CollectionUtils.isNotEmpty(resp.getData().getBankAssetContractsList());
            if (success) {
                return resp.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("REQ-34839 批量获取协议异常, bankAssetIds={}", JSON.toJSONString(bankAssetIds), e);
            return null;
        }
    }

    /**
     * 组装获取协议请求参数（REQ-34839 改为 public，供批量调用复用）
     *
     * @param params 协议获取上下文参数信息
     * @return 协议请求参数
     */
    @NotNull
    public ShowStaticContractsReq buildStaticContractReq(AgreementContextParamsBo params) {

        ShowStaticContractsReq req = new ShowStaticContractsReq();
        String loanLifeToken = params.getLoanLifeToken();
        // 基本参数
        req.setUid(params.getUid());
        req.setSceneType(SceneTypeEnum.LOAN_STEP.name());
        req.setStaticShowStrategy(StaticContractShowEnum.CONTENT.name());

        // 担保模式：息费明细点击查看协议场景按该资方从路由缓存取，否则取借款级缓存
        // 资金成本(feeRate)不再取缓存，统一在 buildContractParam 中按资方取资金平台配置的资方利率(rate)
        String guaranteeModel = lendV2CacheService.queryFundGuaranteeMode(loanLifeToken);
        if (BooleanUtils.isTrue(params.getUseRouteAssetCostInfo())) {
            RoutableFundBo routeAsset = matchRouteAsset(loanLifeToken, params.getAssetBank(), params.getAssetId());
            if (Objects.nonNull(routeAsset)) {
                guaranteeModel = routeAsset.getFundGuaranteeMode();
            }
        }

        // 匹配条件
        ShowStaticContractsReq.Condition condition = new ShowStaticContractsReq.Condition();
        condition.setBanks(Collections.singletonList(params.getAssetBank()));
        condition.setAssetIds(Collections.singletonList(params.getAssetId()));
        condition.setBusinessModel(lendV2CacheService.queryBusinessModel(loanLifeToken));
        condition.setGuaranteeModel(guaranteeModel);
        condition.setProductType(lendV2CacheService.queryFreeRepayProductCd(loanLifeToken));
        if (BooleanUtils.isTrue(params.getHasSelectedEquity())) {
            condition.setEquityModel(EquityModelEnum.HAS_EQUITY.name());
        } else {
            condition.setEquityModel(EquityModelEnum.NO_EQUITY.name());
        }
        req.setCondition(condition);

        // 协议参数
        req.setParam(buildContractParam(params));
        return req;
    }

    /**
     * 组装协议请求的业务参数（金额、费率、对客IRR、担保费率、借还卡等）。
     * 从 {@link #buildStaticContractReq} 抽取，单一职责仅负责 Param 的构建。
     *
     * @param params 协议获取上下文参数信息
     * @return 协议请求业务参数
     */
    @NotNull
    private ShowStaticContractsReq.Param buildContractParam(AgreementContextParamsBo params) {
        String loanLifeToken = params.getLoanLifeToken();

        ShowStaticContractsReq.Param param = new ShowStaticContractsReq.Param();
        param.setPrinciple(params.getLendAmount());
        param.setAmount(params.getLendAmount());
        param.setLendType(params.getLendType());
        param.setStage(params.getStage());
        // 资方利率(rate)与对客利率上限(customerRateCap)同源，按资方一次取数避免重复调用配置中心
        FundBasicConfigModule fundBasicConfig = queryFundBasicConfig(params.getAssetBank(), params.getAssetId());
        // 资金成本(feeRate)取资金平台配置的资方利率(rate，百分数口径)，无配置则不传协议
        String feeRate = (Objects.nonNull(fundBasicConfig) && Objects.nonNull(fundBasicConfig.getRate()))
                ? fundBasicConfig.getRate().stripTrailingZeros().toPlainString() : null;
        if (StringUtils.isNotBlank(feeRate)) {
            param.setFeeRate(feeRate);
        }
        // 试算结果来源（REQ-34839 + REQ-35008 统一口径，避免同协议内 feeRate/IRR/customerRateCap 口径打架）：
        // 勾选权益+多资方展示开关打开时走权益口径同步试算（绕过功能一对缓存试算的风险口径抑制），否则取借款级缓存试算结果。
        boolean costDetailEquityScene = isCostDetailEquityScene(params);
        // 对客IRR年化利率(irrFeeRate)与担保费率(guaranteeRate)：与 fundcore 协议参数口径对齐
        // 对客利率取试算结果 券后利率(小数)，×100 转百分数与 feeRate 对齐；
        // 担保费率 = 对客利率 - 资金成本(feeRate)，逐资方资金成本不同则担保费率不同
        // 权益口径同步试算复用本次真实试算缓存参数（仅改勾选权益），失败/缺失按空处理，不阻断协议流程
        LendSchemeTrailResp latestSchemeResp = costDetailEquityScene
                ? lendV2ObtainDataProcessor.obtainEquitySchemeForCostDetail(loanLifeToken)
                : lendV2CacheService.getLatestSchemeResp(loanLifeToken);
        if (Objects.nonNull(latestSchemeResp) && Objects.nonNull(latestSchemeResp.getActualAnnualFeeRate())) {
            BigDecimal actualAnnualFeeRate = latestSchemeResp.getActualAnnualFeeRate();
            BigDecimal irrFeeRate = actualAnnualFeeRate.multiply(new BigDecimal("100")).stripTrailingZeros();
            param.setIrrFeeRate(irrFeeRate.toPlainString());
            if (StringUtils.isNotBlank(feeRate)) {
                param.setGuaranteeRate(irrFeeRate.subtract(new BigDecimal(feeRate))
                        .stripTrailingZeros().toPlainString());
            }
            // 对客折后IRR(Cap内)：对客优惠后利率超过资金配置中心对客利率上限(customerRateCap)则取上限
            // customerRateCap 为百分数口径(如 23.99)，与已 ×100 的 irrFeeRate 同口径，直接在百分数口径取小值
            BigDecimal customerRateCap = Objects.nonNull(fundBasicConfig) ? fundBasicConfig.getCustomerRateCap() : null;
            BigDecimal irrFeeRateCap = (Objects.nonNull(customerRateCap) && irrFeeRate.compareTo(customerRateCap) > 0)
                    ? customerRateCap.stripTrailingZeros() : irrFeeRate;
            param.setIrrFeeRateCap(irrFeeRateCap.toPlainString());
            if (StringUtils.isNotBlank(feeRate)) {
                // 担保费率(Cap内) = 对客折后IRR(Cap内) - 资金成本(feeRate)
                param.setGuaranteeRateCap(irrFeeRateCap.subtract(new BigDecimal(feeRate))
                        .stripTrailingZeros().toPlainString());
            }
        }
        param.setLendToken(loanLifeToken);
        param.setLoanUsage(lendV2CacheService.queryChoosePurpose(loanLifeToken));
        if (StringUtils.isNotBlank(params.getLendCardId())) {
            CardVo cardInfo = getCardInfo(params.getLendCardId());
            if (Objects.nonNull(cardInfo)) {
                param.setLendCardNo(cardInfo.getCardNo());
                param.setLendCardName(cardInfo.getBankName());
            }
        }
        if (StringUtils.isNotBlank(params.getRepayCardId())) {
            CardVo cardInfo = getCardInfo(params.getRepayCardId());
            if (Objects.nonNull(cardInfo)) {
                param.setRepayCardNo(cardInfo.getCardNo());
                param.setRepayCardName(cardInfo.getBankName());
            }
        }
        param.setBusinessType(params.getBizType());
        // 息费明细点击查看协议场景（getStaticAgreementByAsset）：协议链接回传了 assetBank/assetId，
        // 按该资方实时查询协议，需将资方/资金包透传到协议参数，供协议系统按指定资方渲染
        if (BooleanUtils.isTrue(params.getUseRouteAssetCostInfo())) {
            param.setBank(params.getAssetBank());
            param.setAssetId(params.getAssetId());
        }
        return param;
    }

    /**
     * 是否为息费明示权益口径披露场景：用户勾选权益且多资方展示开关打开(=1)。
     * <p>
     * 该场景下借款级缓存试算已被功能一抑制为风险定价口径，协议参数需改用权益口径同步试算结果按勾选口径披露。
     *
     * @param params 协议上下文参数
     * @return true 表示走权益口径同步试算；false 表示走缓存试算
     */
    private boolean isCostDetailEquityScene(AgreementContextParamsBo params) {
        // 试算主链路触发的协议预缓存：借款级缓存试算已是本次最新口径，不再同步试算获取费率（REQ-35008）
        if (BooleanUtils.isTrue(params.getFromTrialScheme())) {
            return false;
        }
        if (!BooleanUtils.isTrue(params.getHasSelectedEquity())) {
            return false;
        }
        Integer multiAssetShowConfig = lendSchemeConfigs.getFeeDetailMultiAssetShowConfig();
        return multiAssetShowConfig != null && multiAssetShowConfig == 1;
    }

    /**
     * 从资金配置中心获取资方基础配置（含资方利率 rate、对客利率上限 customerRateCap，均为百分数口径）。
     * 协议参数中的资金成本(feeRate)与对客折后IRR(Cap内)同源于此配置，故一次取数供两者复用。
     * 配置缺失或取数异常时返回 null（feeRate 不传、对客IRR 不封顶，降级为对客优惠后利率本身）。
     *
     * @param assetBank 资方编码
     * @param assetId   资金包编码
     * @return 资方基础配置，无配置或异常时返回 null
     */
    private FundBasicConfigModule queryFundBasicConfig(String assetBank, String assetId) {
        try {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetId);
            if (Objects.nonNull(lendConfig)) {
                return lendConfig.getFundBasicConfigModule();
            }
        } catch (Exception e) {
            log.warn("buildStaticContractReq:获取资方基础配置异常,assetBank={},assetId={}", assetBank, assetId, e);
        }
        return null;
    }

    /**
     * 从息费明细路由资方缓存中按 assetBank + assetId 匹配资方（REQ-34839）。
     *
     * @param loanLifeToken 借款流水号
     * @param assetBank     资方编码
     * @param assetId       资金包编码
     * @return 匹配到的路由资方，未命中返回 null
     */
    private RoutableFundBo matchRouteAsset(String loanLifeToken, String assetBank, String assetId) {
        List<RoutableFundBo> routeAssetList = lendV2CacheService.getCostDetailRouteAssetList(loanLifeToken);
        if (CollectionUtils.isEmpty(routeAssetList)) {
            return null;
        }
        return routeAssetList.stream()
                .filter(Objects::nonNull)
                .filter(bo -> StringUtils.equals(bo.getBankCode(), assetBank)
                        && StringUtils.equals(bo.getAssetId(), assetId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据cardId获取卡信息
     *
     * @param cardId 卡id
     * @return 卡信息
     */
    public CardVo getCardInfo(String cardId) {
        ResponseData<CardWrapperResp> responseData = customerCardFeignClient.getCardByCardId(cardId);
        boolean invalidData = responseData.isFail()
                || Objects.isNull(responseData.getData())
                || Objects.isNull(responseData.getData().getCardVo());
        if (invalidData) {
            return null;
        }

        return responseData.getData().getCardVo();
    }


    /**
     * 缓存获取协议的基本参数
     *
     * @param params 协议参数
     */
    private String cacheAgreementData(AgreementContextParamsBo params) {

        // 修改金额，期数，借款卡会重新试算，故此用这几个业务参数拼接后md5（防止key太长）作为key
        String agreementParamsKey = getAgreementCacheKey(params.getLoanLifeToken(), params.getAssetId(), params.getLendAmount(), params.getStage(), params.getLendCardId(), BooleanUtils.isTrue(params.getHasSelectedEquity()));

        // 缓存获取协议的基本参数，用以在后面缓存获取不到协议时实时获取使用
        cacheService.set(agreementParamsKey, JSON.toJSONString(params), configs.getLendV2CacheTimeout(), TimeUnit.SECONDS);

        return agreementParamsKey;
    }

    /**
     * 组装缓存的key
     *
     * @param loanLifeToken     借款流水号
     * @param lendAmount        借款金额
     * @param stage             借款期数
     * @param lendCardId        借款卡id
     * @param hasSelectedEquity 是否勾选权益
     * @return 缓存的key
     */
    @NotNull
    public String getAgreementCacheKey(String loanLifeToken, String assetId, Integer lendAmount, Integer stage, String lendCardId, boolean hasSelectedEquity) {
        String paramsKeyMd5 = Md5Utils.getMD5Str(loanLifeToken + "-" + assetId + "-" + lendAmount + "-" + stage + "-" + lendCardId + "-" + hasSelectedEquity);
        return HbLoandealConstants.STATIC_CONTRACT_NEW + paramsKeyMd5;
    }

    /**
     * 调用协议系统判断当前协议信息是否强弹,填充到协议返回
     *
     * @param params           组装借款协议链接相关的业务参数信息
     * @param licenseAgreement 协议信息
     */
    private void judgeAgreementShowAgreement(AgreementContextParamsBo params, PbcAgreementPopBo licenseAgreement) {
        try {
            // 调用协议系统获取当前借款流程协议是否强弹
            Boolean showAgreement;
            if (Objects.isNull(params.getAgreementPopup())) {
                log.info("未从上下文（异步）获取到强弹信息");
                showAgreement = getShowAgreement(params.getUid(), params.getAssetBank(), params.getHasSelectedEquity(), params.getAssetId());
            } else {
                showAgreement = params.getAgreementPopup();
            }

            licenseAgreement.setShowAgreement(showAgreement);
            licenseAgreement.setNeedCheckBox(!licenseAgreement.getShowAgreement());
        } catch (Exception e) {
            licenseAgreement.setShowAgreement(false);
            licenseAgreement.setNeedCheckBox(true);
            log.error("调用协议系统判断当前协议信息是否强弹异常,params:{}", JSON.toJSONString(params), e);
        }
    }

    /**
     * 调用协议系统判断当前协议信息是否强弹
     *
     * @param uid               用户id
     * @param assetBank         资方
     * @param assetId           资金包
     * @param hasSelectedEquity 是否勾选权益
     * @return 是否强弹
     */
    @NotNull
    public Boolean getShowAgreement(String uid, String assetBank, Boolean hasSelectedEquity, String assetId) {
        ShowStaticContractsReq req = new ShowStaticContractsReq();
        // 基本参数
        req.setUid(uid);
        req.setSceneType(SceneTypeEnum.LOAN_STEP.name());
        req.setStaticShowStrategy(StaticContractShowEnum.FORCE_READ.name());

        // 匹配条件
        ShowStaticContractsReq.Condition condition = new ShowStaticContractsReq.Condition();
        condition.setBanks(Collections.singletonList(assetBank));
        condition.setAssetIds(Collections.singletonList(assetId));
        if (BooleanUtils.isTrue(hasSelectedEquity)) {
            condition.setEquityModel(EquityModelEnum.HAS_EQUITY.name());
        } else {
            condition.setEquityModel(EquityModelEnum.NO_EQUITY.name());
        }
        req.setCondition(condition);
        BaseResponse<ShowStaticContractsResp> resp = contractFeignClient.showStaticCatalogsV5(req);

        // 结果解析
        return judgeShowAgreement(resp);
    }

    /**
     * 判断从协议系统获取的协议是否需要强弹
     *
     * @param resp 协议系统获取到的协议
     * @return 是否需要强弹
     */
    private Boolean judgeShowAgreement(BaseResponse<ShowStaticContractsResp> resp) {
        Boolean failResp = !ResponseCodeEnum.SUCCESS.getCode().equals(resp.getCode())
                || Objects.isNull(resp.getData())
                || CollectionUtils.isEmpty(resp.getData().getStaticContracts());
        if (BooleanUtils.isTrue(failResp)) {
            return false;
        }
        return resp.getData().getStaticContracts().stream().anyMatch(ShowStaticContractsResp.Contract::isForceRead);
    }

    /**
     * 处理轻资产资方展示协议信息
     *
     * @param licenseAgreement    协议信息
     * @param licenseAgreementMap 协议配置信息
     * @param params              组装借款协议链接相关的业务参数信息
     */
    private void handleLightAssetAgreement(PbcAgreementPopBo licenseAgreement, Map<String, PbcAgreementPopBo> licenseAgreementMap, AgreementContextParamsBo params) {

        // 判断当前资方是否是轻资产资方
        boolean lightAsset = assetBankConfigService.isLightAssetBank(params.getAssetBank());
        if (BooleanUtils.isFalse(lightAsset)) {
            return;
        }

        // 获取轻资产资方协议配置信息
        PbcAgreementPopBo lightAgreement = licenseAgreementMap.get(HbloandealConstants.LIGHT_ASSET);
        if (Objects.isNull(lightAgreement) || CollectionUtils.isEmpty(lightAgreement.getAgreementList())) {
            return;
        }
        // 拼接协议参数
        lightAgreement.getAgreementList().forEach(agreementInfo -> {
            String agreementUrl = agreementInfo.getAgreementUrl();
            if (StringUtils.isNotBlank(agreementUrl)) {
                agreementUrl = faceIdentifyService.buildLendProtocolParam(params.getLendType(), agreementUrl, params.getAssetBank(), params.getBizType(),
                        params.getLendAmount(), params.getStage(), params.getLendCardNo(), params.getRepayCardNo(), params.getUid(), params.getLoanLifeToken(), params.getAssetId(), AgreementParamType.STATIC);
                agreementInfo.setAgreementUrl(agreementUrl);
            } else {
                log.info("agreementUrl为空,uid:{},AgreementInfo:{}", ParameterThreadLocal.getUid(), JSON.toJSONString(agreementInfo));
            }
        });

        // 协议返回填充轻资产协议信息
        licenseAgreement.getAgreementList().addAll(lightAgreement.getAgreementList());
    }

    /**
     * 获取协议信息老流程 REQ-30180后走新流程，全量后本代码可删
     *
     * @param lendType      借款类型
     * @param uid           用户id
     * @param loanLifeToken 借款流水号
     * @param assetBank     资方
     * @param bizType       业务类型
     * @param lendAmount    借款金额
     * @param stage         分期
     * @param lendCardNo    借款卡号
     * @param repayCardNo   还款卡号
     * @param assetId       资金包
     * @return 协议信息
     */
    private AssetLoanAgreementResp getAssetLoanAgreementOld(String lendType, String uid, String loanLifeToken, String assetBank, String bizType, Integer lendAmount, Integer stage, String lendCardNo, String repayCardNo, String assetId) {
        // 协议老流程
        if (switchConfigService.asyncBuildAgreementSwitch(assetBank)) {
            // 异步获取协议信息
            return faceIdentifyService.asyncBuildAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId);
        } else {
            // 同步获取协议信息
            return faceIdentifyService.syncBuildAgreement(lendType, uid, loanLifeToken, assetBank, bizType, lendAmount, stage, lendCardNo, repayCardNo, assetId);
        }
    }

    /**
     * cn.caijiajia.mvc.utils.LocationUtils#getAppUrl(java.lang.String)
     *
     * @return
     */
    public static String getAppUrl() {
        HttpServletRequest request = RequestThreadLocal.getRequestWrapper();
        String port = LocationUtils.getPort(request);
        return StrSubstitutor.replace("${protocol}//${host}${port}${context}", ImmutableMap.of("protocol", getProtocol(request), "host", LocationUtils.getHost(request), "port", port, "context", "/contract"));
    }

    /**
     * cn.caijiajia.mvc.utils.LocationUtils#getProtocol(javax.servlet.http.HttpServletRequest)
     *
     * @param request
     * @return
     */
    private static String getProtocol(HttpServletRequest request) {
        String proto = request.getHeader("X-F-Proto");
        if (StringUtils.isBlank(proto)) {
            proto = request.getHeader("X-Forwarded-Proto");
        }

        if (StringUtils.isBlank(proto)) {
            proto = request.getScheme();
        }

        return proto + ":";
    }


    private void staticForLoan(String loanLifeToken, List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> allStaticAgreementList,
                               String assetBank, String lendType, String uid, String bizType, String assetProductId, Integer stage, Integer lendAmount,
                               String lendCardId, String repayCardId, List<String> asyncAgreementListKey, List<StaticAgreementResp.StaticAgreement> respList) {
        // 中禾信静态协议(刘莹需求去掉)
        // List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = buildZHX(loanLifeToken, AgreementEnum.STATIC, LendTypeEnum.LOAN);
        List<AppendAgreementByHLConfig.AppendAgreementBo.AgreementBo> allAppendAgreementList = Lists.newArrayList();
        // by轻重特殊处理
        allAppendAgreementList.addAll(buildAgreementByAccountType(loanLifeToken, AgreementEnum.STATIC));
        if (CollectionUtils.isNotEmpty(allAppendAgreementList)) {
            // 过滤静态协议
            allAppendAgreementList.forEach(item -> allStaticAgreementList.add(MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo.builder()
                    .agreementName(item.getAgreementName())
                    .agreementUrl(item.getAgreementUrl())
                    .build()));
        }

        // 多资方分割
        String[] assetBankList = assetBank.split(HbLoandealConstants.FEN_GE_CHAR);
        for (String bank : assetBankList) {
            // 根据配置拼接静态列表
            dealStaticAgreementByConfPlus(asyncAgreementListKey, respList, allStaticAgreementList, bank, lendType, loanLifeToken, uid, bizType, assetBank, assetProductId, stage, lendAmount, lendCardId, repayCardId);
        }
    }

    private void staticForPreLoan(String loanLifeToken, List<MultiAgreementConfig.PbcAgreementPopBoV2.AgreementBo> allStaticAgreementList,
                                  String assetBank, String lendType, String uid, String bizType, String assetProductId, Integer stage, Integer lendAmount,
                                  String lendCardId, String repayCardId, List<String> asyncAgreementListKey, List<StaticAgreementResp.StaticAgreement> respList) {
        dealStaticAgreementByConfPlus(asyncAgreementListKey, respList, allStaticAgreementList, null, lendType, loanLifeToken, uid, bizType, assetBank, assetProductId, stage, lendAmount, lendCardId, repayCardId);
    }
}
