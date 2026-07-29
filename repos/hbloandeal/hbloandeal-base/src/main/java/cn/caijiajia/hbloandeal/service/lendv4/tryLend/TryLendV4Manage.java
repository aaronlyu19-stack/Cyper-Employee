package cn.caijiajia.hbloandeal.service.lendv4.tryLend;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.common.bo.PreciseRecoveryBo;
import cn.caijiajia.hbloandeal.common.enums.LendMatchSceneEnums;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendfacade.common.bo.RepayTypeBo;
import cn.caijiajia.lendfacade.common.resp.LendRouteResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * 借款4.0 撮合管理
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class TryLendV4Manage {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private LendV2CacheService cacheService;

    @Resource(name = "lendV2Executor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private LendRouteManage lendRouteManage;

    @Autowired
    private TryLendV4Manage proxy;


    /**
     * 借款4.0 处理撮合
     *
     * @param lendType      资方bank
     * @param tryLendV2Req  请求参数
     * @param uid           用户id
     * @param firstEntry    是否首次调用
     * @param loanLifeToken 借款生命周期
     * @param accountType   账户类型
     */
    public void dealLendMatchV2(String lendType, TryLendV2Req tryLendV2Req, String uid, boolean firstEntry, String loanLifeToken, String accountType) {

        // 1. 构建撮合请求并调用
        LendMatchV2Resp lendMatchV2Resp = executeLendMatch(lendType, tryLendV2Req, uid, firstEntry, loanLifeToken);

        // 2. 处理撮合结果
        processLendMatchResult(lendMatchV2Resp, tryLendV2Req, uid);

        // 3. 缓存撮合相关数据
        cacheLendMatchData(lendMatchV2Resp, accountType, uid, loanLifeToken, tryLendV2Req.isContinueLend());

        // 4. 记录轻资产相关信息
        recordLightAssetInfo(accountType, lendMatchV2Resp, loanLifeToken);

    }

    /**
     * 执行借款撮合调用
     *
     * @param lendType      资方bank
     * @param tryLendV2Req  请求参数
     * @param uid           用户id
     * @param firstEntry    是否首次调用
     * @param loanLifeToken 借款生命周期
     * @return 撮合结果
     */
    private LendMatchV2Resp executeLendMatch(String lendType, TryLendV2Req tryLendV2Req, String uid,
                                             boolean firstEntry, String loanLifeToken) {
        long startTime = System.currentTimeMillis();
        LendMatchV2Req lendMatchV2Req = buildLendMatchV2Param(uid, loanLifeToken, lendType, tryLendV2Req);
        LendMatchV2Resp lendMatchV2Resp;
        if (BooleanUtils.isTrue(tryLendV2Req.isContinueLend())) {
            // 如果是连续借款则直接从缓存里面获取关联的第一笔主流程借款的撮合结果,并排除已提交借款的资方
            lendMatchV2Resp = getContinueLendMatchResult(tryLendV2Req);
        } else {
            lendMatchV2Resp = proxy.launchLendMatchV2(uid, firstEntry, lendMatchV2Req);
        }
        log.info("借款4.0撮合结果:{}", JSON.toJSONString(lendMatchV2Resp));
        long endTime = System.currentTimeMillis();
        cacheService.cacheLendMatchTimeConsuming(ParameterThreadLocal.getRequestId(), endTime - startTime);
        return lendMatchV2Resp;
    }

    /**
     * 从缓存获取连续借款lendMatch资方列表
     *
     * @param tryLendV2Req tryLend请求参数
     * @return 连续借款lendMatch资方列表
     */
    private LendMatchV2Resp getContinueLendMatchResult(TryLendV2Req tryLendV2Req) {
        try {
            // 从缓存获取资方列表
            LendMatchV2Resp lendMatchV2Resp = cacheService.queryContinueLendMatchResult(tryLendV2Req.getRelatedLoanLifeToken());
            boolean invalidResult = Objects.isNull(lendMatchV2Resp)
                    || Objects.isNull(lendMatchV2Resp.getLightLendInfo())
                    || CollectionUtils.isEmpty(lendMatchV2Resp.getLightLendInfo().getBanksInfo());

            if (invalidResult) {
                log.warn("连续借款获取缓存的lendMatch结果为空或无效，relatedLoanLifeToken: {}", tryLendV2Req.getRelatedLoanLifeToken());
                return null;
            }

            // 排除资方
            if (CollectionUtils.isNotEmpty(tryLendV2Req.getExcludeAssetBanks())) {
                excludeAssetBanks(lendMatchV2Resp, tryLendV2Req.getExcludeAssetBanks());
            }

            // 重新构建资方列表
            return rebuildLendMatchResp(lendMatchV2Resp);

        } catch (Exception e) {
            log.error("获取连续借款lendMatch结果异常", e);
            return null;
        }
    }

    /**
     * 重新构建借款资方列表
     *
     * @param lendMatchV2Resp 连续借款从缓存获取到的关联的lendMatch结果
     * @return 重新整理后的借款列表信息
     */
    private LendMatchV2Resp rebuildLendMatchResp(LendMatchV2Resp lendMatchV2Resp) {

        // 获取可用的资方列表，如果没有则返回null
        List<BankInfoBo> availableBanks = lendMatchV2Resp.getLightLendInfo().getBanksInfo()
                .stream()
                .filter(BankInfoBo::isEnable)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(availableBanks)) {
            return null;
        }
        // 取资方列表中第一家可借资方作为当前连续借款的默认资方
        BankInfoBo defaultBank = availableBanks.get(0);
        lendMatchV2Resp.getLightLendInfo().setAssetBank(defaultBank.getBank());
        lendMatchV2Resp.getLightLendInfo().setAssetProductId(defaultBank.getAssetId());
        return lendMatchV2Resp;
    }

    /**
     * 排除指定资方
     *
     * @param lendMatchV2Resp   撮合返回结果
     * @param excludeAssetBanks 需要排除的资方列表
     */
    private void excludeAssetBanks(LendMatchV2Resp lendMatchV2Resp, List<String> excludeAssetBanks) {

        // 过滤掉需要排除的资方，保留不在排除列表中的资方
        List<cn.caijiajia.lendengine.common.bo.BankInfoBo> filteredBanksInfo = lendMatchV2Resp.getLightLendInfo()
                .getBanksInfo()
                .stream()
                .filter(bankInfo -> !excludeAssetBanks.contains(bankInfo.getBank()))
                .collect(Collectors.toList());

        // 更新资方列表
        lendMatchV2Resp.getLightLendInfo().setBanksInfo(filteredBanksInfo);
    }

    /**
     * 处理撮合结果
     *
     * @param lendMatchV2Resp 撮合返回结果
     * @param tryLendV2Req    请求参数
     * @param uid             用户id
     */
    private void processLendMatchResult(LendMatchV2Resp lendMatchV2Resp, TryLendV2Req tryLendV2Req, String uid) {

        // 灵活还款兜底判断
        eliminateFreeRepayForLendV4Match(lendMatchV2Resp);

        // 极速借款处理
        dealRecoveryStageList(lendMatchV2Resp, tryLendV2Req.getScene(), uid, tryLendV2Req.getConvenientBizSceneEnum());
    }

    /**
     * 缓存撮合相关数据
     *
     * @param lendMatchV2Resp 撮合返回结果
     * @param accountType     账户类型
     * @param uid             用户id
     * @param loanLifeToken   借款生命周期
     */
    private void cacheLendMatchData(LendMatchV2Resp lendMatchV2Resp, String accountType, String uid, String loanLifeToken, Boolean continueLend) {

        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            // 在首页只有根据uid进行缓存，目的是为CMS提供准确的轻资产列表：CmsSupportController.getLightListInfo
            cacheService.cacheLightLendMatch(uid, lendMatchV2Resp);

            // 连续借款缓存lendmatch结果，供后续连续借款时取用
            if (switchConfigService.lightContinueLendSwitch() && BooleanUtils.isNotTrue(continueLend)) {
                cacheService.cacheContinueLendLendMatch(loanLifeToken, lendMatchV2Resp);
            }
        }

        // 缓存撮合结果
        cacheService.cacheLendMatchV2(loanLifeToken, lendMatchV2Resp);

        // 缓存productCd
        if (null != lendMatchV2Resp) {
            cacheService.cacheLendMatchProductCd(loanLifeToken, lendMatchV2Resp.getRepayTypeList());
        }

        // 轻资产预借款开户缓存
        cacheService.cacheLightPreLoanHasOpen(lendMatchV2Resp, loanLifeToken);
    }

    /**
     * 记录轻资产相关信息
     *
     * @param accountType     账户类型
     * @param lendMatchV2Resp 撮合返回结果
     * @param loanLifeToken   借款生命周期
     */
    private void recordLightAssetInfo(String accountType, LendMatchV2Resp lendMatchV2Resp, String loanLifeToken) {
        // 轻资产重构相关信息记录
        lendPrepositionRecordService.storageLightLendRecordForTryLendV2(accountType, lendMatchV2Resp, loanLifeToken);
    }


    /**
     * 借款4.0 构建借款撮合参数
     *
     * @param uid           用户id
     * @param loanLifeToken 借款生命周期
     * @param lendType      资方bank
     * @return LendMatchV2Req
     */
    public LendMatchV2Req buildLendMatchV2Param(String uid, String loanLifeToken, String lendType, TryLendV2Req tryLendV2Req) {
        LendMatchV2Req req = new LendMatchV2Req();
        req.setUid(uid);
        req.setBizType(tryLendV2Req.getBizType());
        req.setLendSource(buildLendSource());
        req.setProductCd(tryLendV2Req.getProductCd());
        req.setAssetType(lendMatchManage.dealAssetType(tryLendV2Req.getAccountType()));
        req.setBizSerial(loanLifeToken);
        req.setLendType(lendType);
        req.setBank(tryLendV2Req.getAssetBank());
        req.setAssetId(tryLendV2Req.getAssetProductId());
        //极荣资方绑卡需要
        try {
            Map<String, Object> extInputField = Maps.newHashMap();
            extInputField.put("appVersion", ParameterThreadLocal.getIv());
            extInputField.put("borrowVersion", ParameterThreadLocal.getBorrowVersion());
            extInputField.put("channel", ParameterThreadLocal.getRequestChannel());
            extInputField.put("entrySource", LendMatchSceneEnums.LEND.name());
            req.setExtInputField(extInputField);
        } catch (Exception e) {
            log.info("借款撮合传递基础参数异常");
        }
        //电销在线借款标识
        if (BooleanUtils.isTrue(cacheService.queryOnLineLendFlag(loanLifeToken))) {
            req.setBizTypeTag(BizTypeTagCode.CALLBOX.name());
        }

        //极速借款
        String convenientTag = lendRouteManage.buildBizTypeTag(tryLendV2Req.getScene(), tryLendV2Req.getConvenientBizSceneEnum());
        if (StringUtil.isNotEmpty(convenientTag)) {
            req.setBizTypeTag(convenientTag);
        }
        // 对客额度
        req.setCustomerLimitSupport(0 != configs.getCustomerLimitGray());
        // 生成借款耗时撮合父流水
        Map<String, Object> extendInfo = Maps.newHashMap();
        // hbLoanDeal内部使用
        extendInfo.put("tryLendCostTimeBizId", tryLendV2Req.getCostTrackBizId());
        // lendEngine使用
        extendInfo.put("costTimeBizId", UUID.randomUUID().toString());
        req.setExtendInfo(extendInfo);
        return req;
    }

    /**
     * 借款4.0 调用借款撮合
     *
     * @param uid        用户id
     * @param firstEntry 是否首次调用
     * @param req        撮合参数
     * @return LendMatchV2Resp
     */
    @CostTimeAopSlice
    public LendMatchV2Resp launchLendMatchV2(String uid, boolean firstEntry, LendMatchV2Req req) {
        // 支持mock测试；
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<LendMatchV2Resp> lendRouteTask = () -> {
            commonReqParams.applyToCurrentThread();
            return lendEngineRouteFeignClient.lendMatchV2(req);

        };
        // 解决借款第一步慢问题：当第一次调用路由接口时，超过给定时间，返回空数据，其他情况正常调用；
        LendMatchV2Resp lendMatchResponse = null;
        try {
            if (!firstEntry) {
                lendMatchResponse = lendRouteTask.call();
            } else {
                Future<LendMatchV2Resp> lendMatchFuture = taskExecutor.submit(lendRouteTask);
                lendMatchResponse = lendMatchFuture.get(configs.getLendRouteTimeout(), TimeUnit.MILLISECONDS);
            }
        } catch (TimeoutException e) {
            log.warn(String.format("uid{%s},lend/v2/match接口调用超时", uid), e);
        } catch (Exception e) {
            log.warn(String.format("uid{%s},lend/v2/match接口异常", uid), e);
            throw new CjjClientException();
        }
        return lendMatchResponse;
    }

    /**
     * 获取借款4.0灰度-集中管理
     *
     * @param loanLifeToken 借款生命周期
     * @param accountType   轻重类型
     * @return boolean true 击中4.0灰度
     */
    public boolean hitLendV4Gray(String loanLifeToken, String accountType, LendSchemeSceneEnum scene) {
        // 缓存过期，直接对客，不走后续逻辑
        if (StringUtil.isNullOrEmpty(accountType)) {
            accountType = cacheService.getAccountType(loanLifeToken);
        }
        try {
            //极速借款走4.0
            if (null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name())) {
                return true;
            }
            //小程序也走4.0
            if (appletSupportService.isHitGray()) {
                return true;
            }
            if (1 == configs.getLendV4FirstStepRiskGray() && AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
                return true;
            }
            if (1 == configs.getLightLendV4FirstStepRiskGray() && AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            log.info("获取借款4.0灰度异常");
        }
        return false;
    }


    /**
     * 灵活还款-兜底
     * <p>
     * 1渠道=小程序 且 版本号小于
     * 2渠道是hb，hb_cash,hb_pay 且 离线包版本号小于
     * 3 渠道是小店邦
     * 三者或的关系，满足且le返回了灵活还款，剔除灵活还款
     */
    private void eliminateFreeRepayForLendV4Match(LendMatchV2Resp lendMatchV2Resp) {
        try {
            //灰度判断，未击中灰度需要往下走。判断le是否返回了灵活还款
            if (1 == configs.getLendFreeRepayGray()) {
                return;
            }
            log.info("借款第一步判断灵活还款剔除处理");
            if (null == lendMatchV2Resp) {
                return;
            }
            if (!CollectionUtils.isNotEmpty(lendMatchV2Resp.getRepayTypeList())) {
                return;
            }
            List<RepayTypeBoV3> resultList = Lists.newArrayList();
            lendMatchV2Resp.getRepayTypeList().forEach(x -> {
                if (BooleanUtils.isFalse(RepaymentWay.isFreeRepay(x.getRepayTypCode()))) {
                    resultList.add(x);
                }
            });
            /**
             * 剔除后，check 剩余还款方式列表里是否存在可用且默认的还款方式
             * 如果没有默认还款方式，那取存在可用的还款方式，设置为默认还款方式
             */
            if (CollectionUtils.isNotEmpty(resultList)) {
                //如果剔除后全部都是不可用的还款方式则告警
                boolean allNotEnable = resultList.stream().anyMatch(x -> BooleanUtils.isFalse(x.isEnable()));
                if (allNotEnable) {
                    log.info("借款4.0撮合，剔除灵活还款后全部还款方式均不可用:渠道-{},离线包版本-{}", ParameterThreadLocal.getRequestChannel(), ParameterThreadLocal.getBorrowVersion());
                    logMonitorService.noEnableRepayWayException();
                }
                boolean isEnableAndDefault = resultList.stream().anyMatch(x -> BooleanUtils.isTrue(x.isEnable() && x.isDefaultRepay()));
                if (BooleanUtils.isFalse(isEnableAndDefault)) {
                    resultList.forEach(x -> {
                        if (BooleanUtils.isTrue(x.isEnable())) {
                            x.setDefaultRepay(true);
                        }
                    });
                }
            }
            lendMatchV2Resp.setRepayTypeList(resultList);
        } catch (Exception e) {
            log.info("借款4.0 处理撮合,灵活还款-兜底异常");
        }
    }

    /**
     * 灵活还款-兜底
     * <p>
     * 1渠道=小程序 且 版本号小于
     * 2渠道是hb，hb_cash,hb_pay 且 离线包版本号小于
     * 3 渠道是小店邦
     * 三者或的关系，满足且le返回了灵活还款，剔除灵活还款
     */
    public void eliminateFreeRepayForLendV3Route(LendRouteResponse lendRouteResponse) {
        try {
            //灰度判断，未击中灰度需要往下走。判断le是否返回了灵活还款
            if (1 == configs.getLendFreeRepayGray()) {
                return;
            }
            if (null == lendRouteResponse) {
                return;
            }
            if (!CollectionUtils.isNotEmpty(lendRouteResponse.getRepayTypeList())) {
                return;
            }
            List<RepayTypeBo> resultList = Lists.newArrayList();
            lendRouteResponse.getRepayTypeList().forEach(x -> {
                if (BooleanUtils.isFalse(RepaymentWay.isFreeRepay(x.getRepayTypCode()))) {
                    resultList.add(x);
                }
            });
            /**
             * 剔除后，check 剩余还款方式列表里是否存在可用且默认的还款方式
             * 如果没有默认还款方式，那取存在可用的还款方式，设置为默认还款方式
             */
            if (CollectionUtils.isNotEmpty(resultList)) {
                //如果剔除后全部都是不可用的还款方式则告警
                boolean allNotEnable = resultList.stream().anyMatch(x -> BooleanUtils.isFalse(x.isEnable()));
                if (allNotEnable) {
                    log.info("借款3.0路由，剔除灵活还款后全部还款方式均不可用:渠道-{},离线包版本-{}", ParameterThreadLocal.getRequestChannel(), ParameterThreadLocal.getBorrowVersion());
                    logMonitorService.noEnableRepayWayException();
                }
                boolean isEnableAndDefault = resultList.stream().anyMatch(x -> BooleanUtils.isTrue(x.isEnable() && x.isDefaultRepay()));
                if (BooleanUtils.isFalse(isEnableAndDefault)) {
                    resultList.forEach(x -> {
                        if (BooleanUtils.isTrue(x.isEnable())) {
                            x.setDefaultRepay(true);
                        }
                    });
                }
            }
            lendRouteResponse.setRepayTypeList(resultList);
        } catch (Exception e) {
            log.info("借款3.0 处理路由,灵活还款-兜底异常");
        }
    }

    /**
     * 灵活还款-兜底
     * <p>
     * 1渠道=小程序 且 版本号小于
     * 2渠道是hb，hb_cash,hb_pay 且 离线包版本号小于
     * 3 渠道是小店邦
     * 三者或的关系，满足且le返回了灵活还款，剔除灵活还款
     */
    public void eliminateFreeRepayForLendV4Route(LendRouteV3Resp lendRouteResp) {
        try {
            //灰度判断，未击中灰度需要往下走。判断le是否返回了灵活还款
            if (1 == configs.getLendFreeRepayGray()) {
                return;
            }
            if (null == lendRouteResp) {
                return;
            }
            if (CollectionUtils.isEmpty(lendRouteResp.getRepayTypList())) {
                return;
            }
            List<RepayTypeBoV3> resultList = Lists.newArrayList();
            lendRouteResp.getRepayTypList().forEach(x -> {
                if (BooleanUtils.isFalse(RepaymentWay.isFreeRepay(x.getRepayTypCode()))) {
                    resultList.add(x);
                }
            });
            /**
             * 剔除后，check 剩余还款方式列表里是否存在可用且默认的还款方式
             * 如果没有默认还款方式，那取存在可用的还款方式，设置为默认还款方式
             */
            if (CollectionUtils.isNotEmpty(resultList)) {
                //如果剔除后全部都是不可用的还款方式则告警
                boolean allNotEnable = resultList.stream().anyMatch(x -> BooleanUtils.isFalse(x.isEnable()));
                if (allNotEnable) {
                    log.info("借款4.0路由，剔除灵活还款后全部还款方式均不可用:渠道-{},离线包版本-{}", ParameterThreadLocal.getRequestChannel(), ParameterThreadLocal.getBorrowVersion());
                    logMonitorService.noEnableRepayWayException();
                }
                boolean isEnableAndDefault = resultList.stream().anyMatch(x -> BooleanUtils.isTrue(x.isEnable() && x.isDefaultRepay()));
                if (BooleanUtils.isFalse(isEnableAndDefault)) {
                    resultList.forEach(x -> {
                        if (BooleanUtils.isTrue(x.isEnable())) {
                            x.setDefaultRepay(true);
                        }
                    });
                }
            }
            lendRouteResp.setRepayTypList(resultList);
        } catch (Exception e) {
            log.info("借款4.0 处理路由,灵活还款-兜底异常");
        }
    }

    //构建借款渠道
    public String buildLendSource() {
        String lendSource = HbloandealCommonConstant.CHANNEL_NAME_APP;
        if (StringUtil.isNotEmpty(ParameterThreadLocal.getRequestChannel())) {
            lendSource = ParameterThreadLocal.getRequestChannel().toUpperCase();
        }
        return lendSource;
    }

    /**
     * 处理风险分期列表和撮合分期
     *
     * @param lendMatchV2Resp 撮合返回
     */
    public void dealRecoveryStageList(LendMatchV2Resp lendMatchV2Resp, LendSchemeSceneEnum scene, String uid, ConvenientBizSceneEnum convenientBizSceneEnum) {
        try {
            if (null == lendMatchV2Resp) {
                return;
            }
            List<RepayTypeBoV3> repayTypeList = buildRecoveryStageList(lendMatchV2Resp.getRepayTypeList(), scene, uid, convenientBizSceneEnum);
            lendMatchV2Resp.setRepayTypeList(repayTypeList);
        } catch (Exception e) {
            log.warn("处理风险分期列表和撮合分期异常", e);
        }
    }

    /**
     * 处理风险分期列表和路由分期
     *
     * @param lendRouteV3Resp 路由返回
     */
    public void dealRecoveryStageListForRoute(LendRouteV3Resp lendRouteV3Resp, LendSchemeSceneEnum scene, String uid, ConvenientBizSceneEnum convenientBizSceneEnum) {
        try {
            if (null == lendRouteV3Resp) {
                return;
            }
            List<RepayTypeBoV3> repayTypeList = buildRecoveryStageList(lendRouteV3Resp.getRepayTypList(), scene, uid, convenientBizSceneEnum);
            lendRouteV3Resp.setRepayTypList(repayTypeList);
        } catch (Exception e) {
            log.warn("处理风险分期列表和路由分期异常", e);
        }
    }

    private List<RepayTypeBoV3> buildRecoveryStageList(List<RepayTypeBoV3> repayTypeList, LendSchemeSceneEnum scene, String uid, ConvenientBizSceneEnum convenientBizSceneEnum) {
        if (0 == configs.getConvenientV2StageGrayConfig()) {
            return repayTypeList;
        }
        if (CollectionUtils.isEmpty(repayTypeList)) {
            return repayTypeList;
        }
        if (null == scene || BooleanUtils.isNotTrue(LendSchemeSceneEnum.isConvenientLend(scene.name()))) {
            return repayTypeList;
        }
        if (null == convenientBizSceneEnum || BooleanUtils.isNotTrue(ConvenientBizSceneEnum.isPreciseRecovery(convenientBizSceneEnum.name()))) {
            return repayTypeList;
        }
        //从缓存获取风险消息
        PreciseRecoveryBo preciseRecoveryBo = cacheService.queryPreciseRecoveryResult(uid);
        if (null == preciseRecoveryBo) {
            return repayTypeList;
        }
        List<String> recommendStageList = preciseRecoveryBo.getRecommendStageList();
        if (CollectionUtils.isEmpty(recommendStageList)) {
            return repayTypeList;
        }
        for (RepayTypeBoV3 repayTypeBoV3 : repayTypeList) {
            if (repayTypeBoV3.isEnable()) {
                List<StageBoV3> stageBoV3List = repayTypeBoV3.getStageBoV3List();
                if (CollectionUtils.isEmpty(stageBoV3List)) {
                    continue;
                }
                //取交集
                stageBoV3List = stageBoV3List.stream().filter(x -> x.isEnable() && recommendStageList.contains(StringUtil.isNotEmptyToString(x.getStage()))).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stageBoV3List)) {
                    repayTypeBoV3.setStageBoV3List(stageBoV3List);
                }
            }
        }
        return repayTypeList;
    }

    /**
     * 判断权益资格
     *
     * @param lendRouteResp 借款路由返回
     * @param loanLifeToken 借款流水号
     */
    public void judgeEquityQualification(LendRouteV3Resp lendRouteResp, String loanLifeToken) {
        // 缓存获取当前流程是否支持权益
        boolean supportP24 = cacheService.querySupportEquity(loanLifeToken);
        if (BooleanUtils.isFalse(supportP24)) {
            return;
        }
        // 结合路由返回结果判断当前是否支持P24
        boolean canUseEquity = supportP24 && BooleanUtils.isTrue(lendRouteResp.getCanUseEquity());

        // 缓存当前借款流程是否最终可展示权益
        cacheService.cacheHeavyCanUseEquity(loanLifeToken, canUseEquity);
    }
}
