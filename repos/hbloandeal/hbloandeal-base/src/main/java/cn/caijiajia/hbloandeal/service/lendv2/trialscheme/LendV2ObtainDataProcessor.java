package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.AssetBo;
import cn.caijiajia.hbloandeal.bo.lendv2.ObtainDataInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.LendV2ObtainDataType;
import cn.caijiajia.hbloandeal.common.enums.TrialTypeEnums;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.InsureFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.trialScheme.LightTrialSchemeService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.Md5Utils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.lendengine.common.bo.LendTrailBo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.lendv2.trialscheme
 * @date:2020/3/15
 **/
@Slf4j
@Service
public class LendV2ObtainDataProcessor {

    @Autowired
    private InsureFeignClient insureFeignClient;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private Configs configs;

    @Autowired
    private cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs schemeConfigs;

    @Autowired
    private LightTrialSchemeService lightTrialSchemeService;

    @Autowired
    private LendPrepositionRecordService recordService;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LoanProductCdService loanProductCdService;

    @Autowired
    private LendRouteManage lendRouteManage;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private ModelMapper modelMapper;


    public ObtainDataInfo obtainDataProcess(TrialSchemeV2Req req) {
        ObtainDataInfo obtainDataInfo = ObtainDataInfo.builder().build();
        List<ObtainDataWorker> obtainDataWorkerList = Lists.newArrayList(
                new ObtainDataWorker(LendV2ObtainDataType.OBTAIN_SCHEME, req),
                new ObtainDataWorker(LendV2ObtainDataType.OBTAIN_CARDS, req)
        );

        Map<String, Future<ObtainDataInfo>> obtainResultMap = Maps.newHashMap();
        for (ObtainDataWorker obtainDataWorker : obtainDataWorkerList) {
            obtainResultMap.put(obtainDataWorker.lendV2ObtainDataType.name(), taskExecutor.submit(obtainDataWorker));
        }
        for (Map.Entry<String, Future<ObtainDataInfo>> obtainDataInfoFuture : obtainResultMap.entrySet()) {
            switch (LendV2ObtainDataType.valueOf(obtainDataInfoFuture.getKey())) {
                case OBTAIN_INSURE:
                    try {
                        obtainDataInfo.setInsureQueryResp(obtainDataInfoFuture.getValue().get().getInsureQueryResp());
                    } catch (Exception e) {
                        log.warn("获取保险异常，试算入参：{}", JSON.toJSONString(req));
                    }
                    break;
                case OBTAIN_SCHEME:
                    try {
                        obtainDataInfo.setLendSchemeTrailResp(obtainDataInfoFuture.getValue().get().getLendSchemeTrailResp());
                    } catch (Exception e) {
                        throw new CjjClientException(((CjjException) ExceptionUtils.getNormalizeException(e)).getCode(), ExceptionUtils.getNormalizeException(e).getMessage());
                    }
                    break;
                case OBTAIN_CARDS:
                    try {
                        obtainDataInfo.setLendAndRepayCardDto(obtainDataInfoFuture.getValue().get().getLendAndRepayCardDto());
                    } catch (Exception e) {
                        throw new CjjClientException(((CjjException) ExceptionUtils.getNormalizeException(e)).getCode(), ExceptionUtils.getNormalizeException(e).getMessage());
                    }
                    break;
                default:
                    break;
            }
        }
        return obtainDataInfo;
    }

    public ObtainDataInfo obtainInsureInfo(TrialSchemeV2Req req) {
        try {
            //记录调用耗时
            long start = System.currentTimeMillis();
            InsureQueryResp resp = launchInsure(req);
            long end = System.currentTimeMillis();
            cacheService.cacheLendSchemeInsureTimeConsuming(ParameterThreadLocal.getRequestId(), end - start);
            return ObtainDataInfo.builder()
                    .insureQueryResp(resp)
                    .build();
        } catch (Exception e) {
            log.warn("借款时获取保险信息异常，借款信息：{}", JSON.toJSONString(req), e);
        }
        return null;
    }

    /**
     * 获取试算结果
     *
     * @param req   试算请求参数
     * @param scene 请求处理场景
     * @return 试算结果信息
     */
    public ObtainDataInfo obtainLendSchemeInfo(TrialSchemeV2Req req, String scene) {
        String loanLifeToken = req.getLoanLifeToken();
        String uid = req.getUid();
        String couponId = req.getCouponId();
        Integer lendAmount = req.getLendAmount();
        Integer stage = req.getStage();
        String lendCardId = req.getLendCardId();
        String repayCardId = req.getRepayCardId();
        String cachedBizType = cacheService.getBizType(loanLifeToken);

        // 获取资金包信息
        AssetBo assetBo = getAsset(req);

        // 组装调用试算接口参数信息
        boolean canUsedEquity = cacheService.queryCanUseEquity(loanLifeToken);
        LendSchemeTrailReq lendSchemeTrailReq = buildLendSchemeTrailReq(req, loanLifeToken, uid, couponId, lendAmount, stage, lendCardId, repayCardId, cachedBizType, assetBo, canUsedEquity);

        // REQ-35008 功能二：缓存本次真实试算请求参数，供借款第三步息费明示权益口径同步试算复用（仅改勾选权益属性）
        cacheService.cacheLatestSchemeReq(loanLifeToken, lendSchemeTrailReq);

        // 调用中台试算接口；
        long start = System.currentTimeMillis();
        LendSchemeTrailResp resp = trailLendScheme(lendSchemeTrailReq, req, assetBo, scene);

        // 缓存部分借款信息，后续有用
        cacheLendInfo(loanLifeToken, uid, couponId, start, resp);

        //记录流水-试算后的信息
        recordService.storageLendSchemeRecord(resp, loanLifeToken, assetBo, req);

        String currentTrialType = BooleanUtils.isTrue(req.getHasSelectedEquity()) && canUsedEquity ? TrialTypeEnums.EQUITY.name() : TrialTypeEnums.NORMAL.name();
        return ObtainDataInfo.builder()
                .lendSchemeTrailResp(resp)
                .currentTrialType(currentTrialType)
                .build();

    }

    /**
     * REQ-35008 功能二：借款第三步息费明示·权益口径同步试算（强制权益、纯查询、无副作用）。
     * <p>
     * 试算页/缓存里是被功能一抑制后的风险定价口径；但息费明示页需按用户最终勾选权益口径披露，
     * 故借款第三步获取协议列表时，对勾选权益的用户强制 {@code hasUsedEquity=true} 再同步试算一次，
     * 仅用于取权益券后真实放款利率（对客折后 customerIRR、资金 capitalIRR）。
     * <p>
     * 与 {@link #obtainLendSchemeInfo} 的区别：<b>不记流水、不覆盖借款级试算缓存</b>，避免污染试算页口径。
     * <p>
     * 参数一致性：直接复用本次真实试算缓存的请求参数，<b>仅改 {@code hasUsedEquity=true}</b> 这一项，
     * 保证除权益外其余参数与本次试算完全一致，不自行重新组装。
     * <p>
     * 缓存缺失或调用异常时返回 {@code null}（按空处理，不阻断协议流程）。
     *
     * @param loanLifeToken 借款流水号
     * @return lendengine 权益口径试算结果；权益不可用、缓存缺失或调用异常返回 {@code null}
     */
    public LendSchemeTrailResp obtainEquitySchemeForCostDetail(String loanLifeToken) {
        if (!cacheService.queryCanUseEquity(loanLifeToken)) {
            log.info("REQ-35008 功能二同步试算跳过：当前借款不可用权益, loanLifeToken={}", loanLifeToken);
            return null;
        }
        // 直接复用本次真实试算缓存的请求参数，仅改勾选权益属性；缓存缺失则按空处理，不自行组装
        LendSchemeTrailReq trailReq = cacheService.getLatestSchemeReq(loanLifeToken);
        if (trailReq == null) {
            log.warn("REQ-35008 功能二未取到缓存试算请求参数，按空处理, loanLifeToken={}", loanLifeToken);
            return null;
        }
        try {
            // 仅改勾选权益属性：强制权益口径，绕过功能一对 scheme 试算的抑制
            trailReq.setHasUsedEquity(true);
            return lendEngineFeignClient.trailLendScheme(trailReq);
        } catch (Exception e) {
            log.error("REQ-35008 功能二权益口径同步试算异常，按空处理, loanLifeToken={}", loanLifeToken, e);
            return null;
        }
    }

    /**
     * 调用le获取试算结果
     * 1.重资产试算只会返回一套还款计划，直接调用le获取返回
     * 2.轻资产无权益返回一套还款计划，有权益才可能会返回两套还款计划
     * 3.支持权益返回两套还款计划时：需要将权益的这套还款计划以及本次试算的还款计划缓存起来，
     * 在切换权益触发试算的时候从缓存获取le试算的结果，无需再次调用试算
     *
     * @param lendSchemeTrailReq 试算请求le参数
     * @param trialSchemeV2Req   loandeal试算请求参数
     * @param scene              当前请求试算的场景
     * @param assetBo            资方信息
     * @return 试算结果信息
     */
    private LendSchemeTrailResp trailLendScheme(LendSchemeTrailReq lendSchemeTrailReq, TrialSchemeV2Req trialSchemeV2Req, AssetBo assetBo, String scene) {


        if (HbloandealConstants.OBTAIN_SCHEME_LIGHT.equals(scene)) {
            // 轻资产试算处理
            return lightTrialLendScheme(lendSchemeTrailReq, trialSchemeV2Req, assetBo);
        } else {
            // 其他试算场景
            return lendEngineFeignClient.trailLendScheme(lendSchemeTrailReq);
        }

    }

    /**
     * 轻资产试算处理
     *
     * @param lendSchemeTrailReq le试算请求参数
     * @param trialSchemeV2Req   loandeal试算请求参数
     * @param assetBo            资方信息
     * @return 试算返回结果
     */
    private LendSchemeTrailResp lightTrialLendScheme(LendSchemeTrailReq lendSchemeTrailReq, TrialSchemeV2Req trialSchemeV2Req, AssetBo assetBo) {

        // 当前如果是切换权益触发试算，从缓存获取试算结果
        if (BooleanUtils.isTrue(trialSchemeV2Req.getEquitySwitch())) {
            LendTrailBo trialResult = cacheGetTrailResult(trialSchemeV2Req, assetBo);
            if (Objects.nonNull(trialResult)) {
                return modelMapper.map(trialResult, LendSchemeTrailResp.class);
            }
        }

        // 调用le进行试算
        LendSchemeTrailResp lendSchemeTrailResp = null;
        try {
            lendSchemeTrailResp = lendEngineFeignClient.trailLendScheme(lendSchemeTrailReq);
        } catch (Exception e) {
            //轻资产异常分流灰度外正常抛出异常
            if (configs.getLightTrialErrorGrayConf() == 0) {
                throw new CjjClientException(1008, "试算失败");
            }
            throw new CjjClientException(ErrorResponseConstants.LIGHT_TRIAL_ERROR_CODE, ErrorResponseConstants.LIGHT_TRIAL_ERROR_MSG, e);
        }

        // 缓存当前资方试算信息
        cacheTrailResult(trialSchemeV2Req, lendSchemeTrailResp, assetBo);

        // 返回当前次试算结果
        return getLendSchemeTrailResp(trialSchemeV2Req, lendSchemeTrailResp);
    }

    /**
     * 试算结果处理
     *
     * @param trialSchemeV2Req    借款试算请求参数
     * @param lendSchemeTrailResp le试算返回结果
     * @return 试算结果
     */
    private LendSchemeTrailResp getLendSchemeTrailResp(TrialSchemeV2Req trialSchemeV2Req, LendSchemeTrailResp lendSchemeTrailResp) {

        // 不支持权益，直接返回原始对象
        if (!BooleanUtils.isTrue(lendSchemeTrailResp.getCanUseEquity()) || Objects.isNull(lendSchemeTrailResp.getEquityLendTrailBo())) {
            return lendSchemeTrailResp;
        }
        // 支持权益，且用户选择权益，返回权益试算结果
        LendSchemeTrailResp resp;
        if (BooleanUtils.isTrue(trialSchemeV2Req.getHasSelectedEquity())) {
            resp = modelMapper.map(lendSchemeTrailResp.getEquityLendTrailBo(), LendSchemeTrailResp.class);
        } else {
            resp = modelMapper.map(lendSchemeTrailResp.getLendTrailBo(), LendSchemeTrailResp.class);
        }
        resp.setLoanFundMode(lendSchemeTrailResp.getLoanFundMode());
        return resp;
    }

    /**
     * 如果当前试算支持权益，且存在权益试算结果，则缓存 权益试算/普通试算 结果
     *
     * @param trialSchemeV2Req    试算请求参数
     * @param lendSchemeTrailResp 调用试算接口返回
     * @param assetBo             资方信息
     */
    private void cacheTrailResult(TrialSchemeV2Req trialSchemeV2Req, LendSchemeTrailResp lendSchemeTrailResp, AssetBo assetBo) {

        // 缓存当前资方支持权益
        cacheService.cacheLightCanUseEquity(trialSchemeV2Req.getLoanLifeToken(), assetBo.getAssetBank(), BooleanUtils.isTrue(lendSchemeTrailResp.getCanUseEquity()));

        // 不支持权益无需缓存
        if (!BooleanUtils.isTrue(lendSchemeTrailResp.getCanUseEquity()) || Objects.isNull(lendSchemeTrailResp.getEquityLendTrailBo())) {
            return;
        }

        String cacheParamKey = appendCacheParamKey(assetBo.getAssetBank(), trialSchemeV2Req);
        // 缓存权益试算结果
        cacheService.cacheLightSchemeResult(cacheParamKey, lendSchemeTrailResp.getEquityLendTrailBo(), LendV2CacheService.LIGHT_EQUITY_SCHEME_RESULT);

        // 缓存普通试算结果
        cacheService.cacheLightSchemeResult(cacheParamKey, lendSchemeTrailResp.getLendTrailBo(), LendV2CacheService.LIGHT_NORMAL_SCHEME_RESULT);
    }

    /**
     * 组装缓存参数key
     *
     * @param assetBank        资方bank
     * @param trialSchemeV2Req 试算请求参数
     * @return 缓存参数key
     */
    public String appendCacheParamKey(String assetBank, TrialSchemeV2Req trialSchemeV2Req) {

        return Md5Utils.getMD5Str(trialSchemeV2Req.getLoanLifeToken() +
                "-" + assetBank +
                "-" + trialSchemeV2Req.getLendAmount() +
                "-" + trialSchemeV2Req.getStage() +
                "-" + trialSchemeV2Req.getRepaymentWayType());
    }

    /**
     * 从缓存获取试算结果
     *
     * @param trialSchemeV2Req 借款试算hbloandeal请求参数
     * @return 缓存获取试算结果
     */
    private LendTrailBo cacheGetTrailResult(TrialSchemeV2Req trialSchemeV2Req, AssetBo assetBo) {
        String assetBank = assetBo.getAssetBank();
        LendTrailBo trialResult;
        String cacheParamKey = appendCacheParamKey(assetBank, trialSchemeV2Req);
        if (BooleanUtils.isTrue(trialSchemeV2Req.getHasSelectedEquity())) {
            // 获取权益试算结果
            trialResult = cacheService.getLightSchemeResult(cacheParamKey, LendV2CacheService.LIGHT_EQUITY_SCHEME_RESULT);
        } else {
            // 获取非权益试算结果
            trialResult = cacheService.getLightSchemeResult(cacheParamKey, LendV2CacheService.LIGHT_NORMAL_SCHEME_RESULT);
        }
        return trialResult;
    }

    /**
     * 获取资金包信息
     *
     * @param req 借款试算请求参数
     */
    public AssetBo getAsset(TrialSchemeV2Req req) {
        AssetBo assetBo = new AssetBo();
        String loanLifeToken = req.getLoanLifeToken();
        Map<String, String> bankMap = cacheService.queryAssetIdAndBank(loanLifeToken);
        if (MapUtils.isNotEmpty(bankMap)) {
            assetBo.setAssetBank(bankMap.get("bank"));
            assetBo.setAssetId(bankMap.get("assetId"));
        } else {
            assetBo.setAssetBank(cacheService.getAssetBank(loanLifeToken));
            assetBo.setAssetId(cacheService.getAssetProductId(loanLifeToken));
        }
        String lightOfBankAndAssetId = req.getLightOfBankAndAssetId();
        //轻资产重构需求
        if (StringUtil.isNotEmpty(lightOfBankAndAssetId)) {
            assetBo.setAssetBank(lightTrialSchemeService.getAssetBank(lightOfBankAndAssetId));
            assetBo.setAssetId(lightTrialSchemeService.getAssetId(lightOfBankAndAssetId));
        }
        return assetBo;
    }

    /**
     * 缓存部分借款信息
     *
     * @param loanLifeToken 借款流水号
     * @param uid           用户id
     * @param couponId      优惠券id
     * @param start         借款试算起始时间
     * @param resp          借款试算返回
     */
    private void cacheLendInfo(String loanLifeToken, String uid, String couponId, long start, LendSchemeTrailResp resp) {

        long end = System.currentTimeMillis();
        // 缓存试算耗时
        cacheService.cacheLendSchemeSchemeTimeConsuming(ParameterThreadLocal.getRequestId(), end - start);
        if (null != resp) {
            //大地保险需要将利率放入缓存,2022-0105 add 众安保险
            cacheService.landBankCacheRate(uid, resp.getOriginFeeRate(), resp.getLendRateIRR());
            //居住地策略化
            cacheService.cacheCouponRate(loanLifeToken, resp.getLendRateIRRPreposition());
            // 缓存资方利率(保费切线)
            cacheService.cacheCapitalIRRPreposition(loanLifeToken, resp.getCapitalIRRPreposition());
            // 缓存用户最近一次试算还款试算信息，配合权益改造不展示36提前结清规则用
            cacheService.cacheLatestSchemeResp(loanLifeToken, resp);
        }
        // 缓存优惠券id
        cacheService.cacheCouponId(loanLifeToken, couponId);
    }

    /**
     * cachedAssetProductId
     *
     * @param req           借款试算参数
     * @param loanLifeToken 借款流水号
     * @param uid           用户id
     * @param couponId      优惠券id
     * @param lendAmount    借款金额
     * @param stage         期数
     * @param lendCardId    借款卡id
     * @param repayCardId   还款卡id
     * @param cachedBizType 业务类型
     * @return 借款试算参数
     */
    /**
     * 试算 scheme 请求 hasUsedEquity 取值判定（REQ-35008 功能一）。
     * 仅作用于 scheme 试算定价口径，路由请求不走此逻辑。
     * <ul>
     *   <li>未勾选权益 / 权益不可用 → false（现状，风险定价）</li>
     *   <li>勾选权益 + 息费明细多资方展示开关打开(=1) → false（抑制权益，试算页统一按风险定价展示）</li>
     *   <li>勾选权益 + 开关关闭 → true（现状，权益定价）</li>
     * </ul>
     *
     * @param req           试算请求
     * @param canUsedEquity 当前试算流程是否可用权益
     * @return 传给 lendengine scheme 试算的 hasUsedEquity
     */
    private boolean resolveSchemeUsedEquity(TrialSchemeV2Req req, boolean canUsedEquity) {
        if (!BooleanUtils.isTrue(req.getHasSelectedEquity()) || !canUsedEquity) {
            return false;
        }
        Integer multiAssetShowConfig = schemeConfigs.getFeeDetailMultiAssetShowConfig();
        if (multiAssetShowConfig != null && multiAssetShowConfig == 1) {
            return false;
        }
        return true;
    }

    @NotNull
    private LendSchemeTrailReq buildLendSchemeTrailReq(TrialSchemeV2Req req, String loanLifeToken, String uid, String couponId, Integer lendAmount, Integer stage, String lendCardId, String repayCardId, String cachedBizType, AssetBo assetBo, boolean canUsedEquity) {
        String cachedAssetBank = assetBo.getAssetBank();
        String cachedAssetProductId = assetBo.getAssetId();
        // 获取中台试算接口请求参数；
        LendSchemeTrailReq lendSchemeTrailReq = new LendSchemeTrailReq();
        lendSchemeTrailReq.setUid(uid);
        lendSchemeTrailReq.setBizType(cachedBizType);
        lendSchemeTrailReq.setLendSource(tryLendV4Manage.buildLendSource());
        lendSchemeTrailReq.setCouponId(couponId);
        lendSchemeTrailReq.setAssetBank(cachedAssetBank);
        lendSchemeTrailReq.setAssetProductId(cachedAssetProductId);
        lendSchemeTrailReq.setLendAmount(lendAmount);
        lendSchemeTrailReq.setStage(stage);
        lendSchemeTrailReq.setLendCardId(lendCardId);
        lendSchemeTrailReq.setRepayCardId(repayCardId);
        lendSchemeTrailReq.setBizSerial(req.getLoanLifeToken());
        lendSchemeTrailReq.setHasUsedEquity(resolveSchemeUsedEquity(req, canUsedEquity));
        lendSchemeTrailReq.setCanUseEquity(canUsedEquity);
        boolean supportEquity = cacheService.querySupportEquity(loanLifeToken);
        lendSchemeTrailReq.setSupportEquity(supportEquity);
        //轻资产预借款LE试算会用到LendTypeCode、RepayPlanWay、FeeRate
        String lendType = cacheService.getLendType(loanLifeToken);
        lightHbParam(lendType, loanLifeToken, cachedAssetBank, lendSchemeTrailReq, cachedAssetProductId);

        //增加productCd字段(灵活还款需求后-优先判断le路由返回的)
        String productCd = loanProductCdService.buildProductCd(loanLifeToken);
        if (StringUtil.isNotEmpty(productCd)) {
            lendSchemeTrailReq.setProductCd(productCd);
        }
        TryLendV2Req tryLendV2Req = cacheService.getTryLendV2Req(loanLifeToken);
        if (StringUtils.isNotEmpty(tryLendV2Req.getProduct())) {
            lendSchemeTrailReq.setProduct(tryLendV2Req.getProduct());
        }
        //电销在线借款标识
        if (BooleanUtils.isTrue(cacheService.queryOnLineLendFlag(loanLifeToken))) {
            lendSchemeTrailReq.setBizTypeTag(BizTypeTagCode.CALLBOX.name());
        }
        //极速借款优化
        String convenientBizTypeTag = lendRouteManage.buildBizTypeTag(req.getScene(), req.getConvenientBizSceneEnum());
        if (StringUtil.isNotEmpty(convenientBizTypeTag)) {
            lendSchemeTrailReq.setBizTypeTag(convenientBizTypeTag + "," + req.getRepaymentWayType());
        }
        //传productCd
        Map<String, String> productCdMap = cacheService.queryLendMatchProductCd(loanLifeToken);
        if (MapUtils.isNotEmpty(productCdMap)) {
            lendSchemeTrailReq.setProductCd(productCdMap.get(req.getRepaymentWayType()));
        }
        return lendSchemeTrailReq;
    }

    @CostTimeAopSlice
    public ObtainDataInfo obtainUserCards(TrialSchemeV2Req req) {
        try {
            String cachedBizType = cacheService.getBizType(req.getLoanLifeToken());
            String cachedAssetBank = cacheService.getAssetBank(req.getLoanLifeToken());
            String cachedAssetProductId = cacheService.getAssetProductId(req.getLoanLifeToken());
            LendV2CardService.LendAndRepayCardDto lendAndRepayCardDto = lendV2CardService.obtainCardInfoResp(req.getUid(), cachedAssetBank, cachedAssetProductId, cachedBizType, req.getLendCardId(), req.getRepayCardId(), req.getScene(), req.getLendAmount(), req.getLoanLifeToken(), req.getTrialSchemeSubScene());
            //前置表记录可用卡数量
            lendV2CardService.schemeSupportCardTotalRecord(req.getLoanLifeToken(), lendAndRepayCardDto);
            return ObtainDataInfo.builder()
                    .lendAndRepayCardDto(lendAndRepayCardDto)
                    .build();
        } catch (Exception e) {
            log.error("借款时获取卡信息异常，借款信息：{}", JSON.toJSONString(req), e);
            throw new CjjClientException(ErrorResponseConstants.LEND_QUERY_CARD_ERROR_CODE, ErrorResponseConstants.LEND_QUERY_CARD_ERROR_MSG);
        }
    }

    /**
     * 处理还款结果状态工作线程
     */
    public class ObtainDataWorker implements Callable<ObtainDataInfo> {

        private LendV2ObtainDataType lendV2ObtainDataType;

        private TrialSchemeV2Req req;

        private CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();

        ObtainDataWorker(LendV2ObtainDataType lendV2ObtainDataType, TrialSchemeV2Req req) {
            this.lendV2ObtainDataType = lendV2ObtainDataType;
            this.req = req;
        }

        @Override
        public ObtainDataInfo call() {
            commonReqParams.applyToCurrentThread();

            switch (lendV2ObtainDataType) {
                case OBTAIN_INSURE:
                    return obtainInsureInfo(req);
                case OBTAIN_SCHEME:
                    return obtainLendSchemeInfo(req, HbloandealConstants.OBTAIN_SCHEME_OLD);
                case OBTAIN_CARDS:
                    return obtainUserCards(req);
                default:
                    return null;
            }
        }
    }

    /**
     * 发起保险搭售
     *
     * @param req 试算入参
     * @return InsureQueryResp 保险搭售结果
     */
    public InsureQueryResp launchInsure(TrialSchemeV2Req req) {
        // 支持mock测试；
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<InsureQueryResp> insureTask = () -> {
            commonReqParams.applyToCurrentThread();

            return insureFeignClient.queryInsureChannels(req.getUid(),
                    Optional.ofNullable(req.getLendAmount()).map(Object::toString).orElse(null),
                    Optional.ofNullable(req.getStage()).map(Object::toString).orElse(null),
                    cacheService.getAssetBank(req.getLoanLifeToken()), null);

        };
        // 当熔断阈值为0时，可认为不需要设置熔断
        Integer lendV4InsureFuseTime = configs.getLendV4InsureFuseTime();
        InsureQueryResp insureQueryResp = null;
        try {
            if (0 == lendV4InsureFuseTime) {
                insureQueryResp = insureTask.call();
            } else {
                Future<InsureQueryResp> insureQueryRespFuture = taskExecutor.submit(insureTask);
                insureQueryResp = insureQueryRespFuture.get(lendV4InsureFuseTime, TimeUnit.MILLISECONDS);
            }
        } catch (TimeoutException e) {
            log.info("/insure/insureChannels接口调用超时:{}", req.getUid(), e);
        } catch (Exception e) {
            log.info("/insure/insureChannels接口异常:{}", req.getUid(), e);
            throw new CjjClientException();
        }
        return insureQueryResp;
    }

    /**
     * 根据借款类型和产品ID设置特定的参数处理逻辑
     *
     * @param lendType             借款类型，用于判断是否为预借款
     * @param loanLifeToken        贷款生活周期令牌，用于参数构建
     * @param cachedAssetBank      缓存的资产银行信息，用于参数构建
     * @param lendSchemeTrailReq   借款方案追踪请求对象，用于参数构建
     * @param cachedAssetProductId 缓存的资产产品ID，用于判断是否为特定资方
     */
    private void lightHbParam(String lendType, String loanLifeToken, String cachedAssetBank,
                              LendSchemeTrailReq lendSchemeTrailReq, String cachedAssetProductId) {
        // 轻资产预借款
        if (LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
            buildLightHbParam(loanLifeToken, cachedAssetBank, lendSchemeTrailReq);
            return;
        }
        // 轻资产非预借款且策略指定资方
        List<String> lightHbSchemeAssetIds = lendUpgradeConfigs.getLightHbSchemeAssetIdConfig();
        if (CollectionUtils.isNotEmpty(lightHbSchemeAssetIds) && lightHbSchemeAssetIds.contains(cachedAssetProductId)) {
            buildLightHbParam(loanLifeToken, cachedAssetBank, lendSchemeTrailReq);
        }
    }

    /**
     * 构建轻资产还呗试算参数
     * 参数设置包括借贷类型代码、还款计划方式和费率
     *
     * @param loanLifeToken      贷款生命周期令牌，用于识别贷款过程中的不同阶段
     * @param cachedAssetBank    缓存的资产银行信息，用于筛选合适的银行信息
     * @param lendSchemeTrailReq 借贷方案试算请求对象，其参数将会被设置
     */
    private void buildLightHbParam(String loanLifeToken, String cachedAssetBank, LendSchemeTrailReq lendSchemeTrailReq) {
        // 通过贷款生命周期令牌获取借贷V2信息，并从中提取银行借贷信息
        BankLightBorrowInfo bankBorrowInfo = cacheService.getTryLendV2Info(loanLifeToken).getBankBorrowInfo();

        // 从银行借贷信息列表中，查找与缓存的资产银行信息相匹配的银行信息
        Optional<BankLightBorrowInfo.BankInfo> first = bankBorrowInfo.getBanksInfo().stream()
                .filter(bankInfo -> cachedAssetBank.equals(bankInfo.getBank())).findFirst();

        // 如果找到了匹配的银行信息
        if (first.isPresent()) {
            // 设置借贷类型代码
            lendSchemeTrailReq.setLendTypeCode(cacheService.getTryLendV2Info(loanLifeToken).getLendType());

            // 设置还款计划方式
            lendSchemeTrailReq.setRepayPlanWay(first.get().getRepayPlanWay());

            // 设置费率
            lendSchemeTrailReq.setFeeRate(first.get().getAnnualFeeRate());
        }
    }


}
