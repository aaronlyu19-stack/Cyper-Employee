package cn.caijiajia.repayengine.service.route.grayroute;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.common.EarlySettleFeeRuleService;
import cn.caijiajia.repayengine.service.common.FundFeeLimitService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.configuration.bo.PostpositionAssetBo;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.dcp.service.DcpDataArrangeService;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author lujie
 * @desc 灰度规则服务类
 * @time 2020-04-22 15:44:32
 */
@Service("grayRouteService")
@Slf4j
public class GrayRouteServiceImpl implements IGrayRouteService {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private RepayPropertyValidator validator;
    @Autowired
    private Configs configs;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    @Autowired
    private FundFeeLimitService fundFeeLimitService;

    @Autowired
    private DcpDataArrangeService dcpDataArrangeService;

    @Autowired
    private EarlySettleFeeRuleService earlySettleFeeRuleService;

    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private RepayEngineFunctions functions;
    @Autowired
    private ConfigFunctions configFunctions;

    /**
     * 分期制订单是否允许使用V3试算接口，如果不允许则需要使用V2试算接口
     * <p>
     * 依次判断下述四个规则：
     * 1.如果本次还款所涉及的所有订单都在白名单里面，则可以使用V3接口，返回true;
     * 2.如果本次还款所涉及的任意订单在黑名单里面，则不可以使用V3接口，返回false;
     * 3.如果本次还款所涉及的订单既不在白名单，也不在黑名单，则默认使用V2接口，返回false;
     * 4.如果本次还款决策结果是使用V2,但其中包含必须使用V3试算的订单，则抛出异常
     *
     * @param repayTrialReq
     * @return
     */
    public boolean checkGray2RepayTrialV3Supported(RepayTrialReq repayTrialReq) {
        //判断是不是账期制订单，如果是则需要全部使用V3试算(此时的 V3 是分期制的 bill/V3)
        if (isBillRepay(repayTrialReq)) {
            return true;
        }
        // 梳理出所有属于账期制的还款订单，打标为账期制还款试算
        List<String> assetIdList = repayTrialV3Tool.listRepayTrialStageOrderAssetId(repayTrialReq);
        return checkGray2RepayTrialV3Supported(assetIdList);
    }

    /**
     * 还款提交时信息预处理，包括参数补充与灰度规则验证
     * 除非兼容上游需要，否则不要在此方法内部访问数据库
     *
     * @param req
     */
    public void preRepayApply(RepayApplySubmitReq req) {

        //兼容历史传参问题
        if (CollectionUtils.isNotEmpty(req.getStagePlanItemList())) {
            req.getStagePlanItemList().stream().filter(item -> StringUtils.isBlank(item.getStageOrderNo())).forEach(stagePlanItem -> {
                stagePlanItem.setStageOrderNo(stagePlanItem.getOrderNo());
            });
        }
        //线下还款必传参数校验
        if(CollectionUtils.isNotEmpty(req.getOffLineRepayList())){
            req.getOffLineRepayList().forEach(offLineRepayInfo -> {
                validator.validate(offLineRepayInfo);
                offLineRepayInfo.getDeductDetailInfoList().forEach(validator::validate);
                offLineRepayInfo.getRepayOrderInfoList().forEach(validator::validate);
            });
        }
        //选择还款流程
        updateRepayVersion(req);
        if(StringUtils.isNotBlank(req.getSceneCode())){
            req.fetchExtInfoMap().put(Constant.SCENE_CODE,req.getSceneCode());
        }
        if(CollectionUtils.isEmpty(req.getBillNoList()) && StringUtils.isNotBlank(req.getBillCycle())){
            req.setBillNoList(Lists.newArrayList(req.getBillCycle()));
        }
    }

    private void updateRepayVersion(RepayApplySubmitReq req) {


        req.fetchExtInfoMap().put(Constant.ASSET_TYPE, Constant.HEAVY_ASSET);
        //如果分期信息为空，默认为还享花
        if (RepayType.isByAmount(req.getRepayType()) || CollectionUtils.isEmpty(req.getStagePlanItemList())) {
            req.setRepayType(RepayType.BY_AMOUNT);
            req.setGrayTag(BizTypeTag.ENJOY_PAY);
            req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0);
            return;
        }

        List<String> stageOrderNoList = req.getStagePlanItemList().stream().map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(req.getUid(), null, stageOrderNoList, null);
        //分期制和账期制不能同时还款
        dcpDataArrangeService.checkStageOrderList(stageOrderWrapperList);


        Optional<RepayType> repayTypeOpt = dcpDataArrangeService.getStageOrderRepayType(stageOrderWrapperList);
        // DCP还款统一切换
        if (repayTypeOpt.orElse(RepayType.BY_STAGE_PLAN) == RepayType.BY_AMOUNT) {
            req.setRepayType(RepayType.BY_AMOUNT);
            req.setGrayTag(BizTypeTag.ENJOY_PAY);
            req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0);
            return;
        }

        req.setRepayType(RepayType.BY_STAGE_PLAN);

        long orderSize = req.getStagePlanItemList().stream().filter(item -> StringUtils.isNotBlank(item.getStageOrderNo())).map(RepayApplySubmitReq.StagePlanItem::getStageOrderNo).distinct().count();
        if (orderSize > configs.getRepaySubmitOrderNumLimitSize()) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_SUBMIT_ORDER_NUM_OVER_LIMIT_ERROR);
        }
        //轻重资产同时提交还款的校验
        List<String> assetTypeList = getRepayAssetType(stageOrderWrapperList);
        long assetTypeCounter = assetTypeList.stream().distinct().count();
        if (assetTypeCounter != 1) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_SUBMIT_MULTI_BIZ_ASSET_TYPE, JSON.toJSONString(stageOrderNoList));
        }

        //获取资产类型:轻/重资产
        String assetType = assetTypeList.get(0);
        req.fetchExtInfoMap().put(Constant.ASSET_TYPE, assetType);
        if (Constant.HEAVY_ASSET.equals(assetType)) {
            //小贷+担保订单特殊处理逻辑，待核心迁移完成后可直接下线该逻辑
            if(stageOrderWrapperList.stream().anyMatch(item -> configFunctions.focusLoanCore(item.getBank(), item.getAssetId()))){
                refreshFoucsLoanCore(req,stageOrderWrapperList);
                return;
            }

            List<String> productCdList = stageOrderWrapperList.stream().map(StageOrderWrapper::getProductCd).distinct().collect(Collectors.toList());
            //灵活还款订单，不允许多订单还款。
            if(productCdList.stream().anyMatch(item -> functions.checkFreeRepayByProductCd(item))){
                if(orderSize > 1){
                    throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.LLHK_ORDER_PACK_REPAY_ERROR, JSON.toJSONString(stageOrderNoList));
                }
                req.fetchExtInfoMap().put(CommonConst.FREE_REPAY, CommonConst.FLAG_Y);
            }
            req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V4_0_0);
            return;
        }
        if (Constant.LIGHT_ASSET.equals(assetType)) {
            String bank = stageOrderWrapperList.get(0).getBank().name();
            if (shouldUseLightAssetSyncFlow(bank, req.getUid())) {
                req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_2_0);
            } else {
                req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_1_0);
            }
            return;
        }
        throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.ERROR, "未找到还款流程,请联系客服");
    }

    /**
     * 判断是否使用轻资产同步还款流程 Vl3.2.0
     * 根据资方编码和uid前缀匹配fundcore灰度配置
     *
     * @param bank 资方编码
     * @param uid  用户uid
     * @return true-使用Vl3.2.0, false-使用Vl3.1.0
     */
    private boolean shouldUseLightAssetSyncFlow(String bank, String uid) {
        List<PostpositionAssetBo> configList = configs.getPostpositionAssetBoList();
        if (CollectionUtils.isEmpty(configList) || StringUtils.isBlank(bank)) {
            return false;
        }
        return configList.stream()
                .filter(config -> bank.equals(config.getAssetBank()))
                .findFirst()
                .map(config -> isUidPrefixMatch(config, uid))
                .orElse(false);
    }

    /**
     * 根据单个配置项和uid判断当前uid前缀是否匹配
     * <p>
     * 匹配规则：
     * 1. uidPrefix为空或空白 → 不开启，返回false
     * 2. uidPrefix为"ALL" → 全量开启，返回true
     * 3. uidPrefix支持逗号分隔多个前缀，uid以其中任一前缀开头即匹配
     */
    private boolean isUidPrefixMatch(PostpositionAssetBo config, String uid) {
        if (config == null || StringUtils.isBlank(uid)) {
            return false;
        }
        String uidPrefix = config.getUidPrefix();
        if (StringUtils.isBlank(uidPrefix)) {
            return false;
        }
        if (Constant.GRAY_UID_PREFIX_ALL.equals(uidPrefix)) {
            return true;
        }
        return Arrays.stream(uidPrefix.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .anyMatch(uid::startsWith);
    }

    private void refreshFoucsLoanCore(RepayApplySubmitReq req, List<StageOrderWrapper> stageOrderWrapperList) {
        //含有非小贷+担保订单不允许提交
        if(stageOrderWrapperList.stream().anyMatch(item -> !configFunctions.focusLoanCore(item.getBank(), item.getAssetId()))){
            throw REExceptionUtils.newClientException(ErrorCode.BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY);
        }
        req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0);
        req.setRepayType(RepayType.BY_STAGE_PLAN);

        List<String> productCdList = stageOrderWrapperList.stream().map(StageOrderWrapper::getProductCd).distinct().collect(Collectors.toList());
        //灵活还款订单，不允许多订单还款。
        if(productCdList.stream().anyMatch(item -> functions.checkFreeRepayByProductCd(item))){
            if(stageOrderWrapperList.size() > 1){
                throw REExceptionUtils.newClientException(ErrorCode.LLHK_ORDER_PACK_REPAY_ERROR);
            }
            req.fetchExtInfoMap().put(CommonConst.FREE_REPAY, CommonConst.FLAG_Y);
            req.setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_ORDER_V3_0_0);
        }
    }

    /**
     * 检查是否是灵活还款的订单
     * @param uid
     * @param orderNoList
     * @return
     */
    @Override
    public boolean checkFreeRepay(String uid,List<String> orderNoList) {
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(uid, null, orderNoList, Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));
        List<String> productCdList = stageOrderWrapperList.stream().map(StageOrderWrapper::getProductCd).distinct().collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(productCdList) && productCdList.size() == 1){
            return functions.checkFreeRepayByProductCd(productCdList.get(0));
        }
        return false;
    }

    /**
     * 校验是否正常v3试算，重资产全部支持。
     */
    @Override
    public boolean checkRepayTrialV3(RepayTrialReq repayTrialReq) {
        List<String> stageOrderNoList = repayTrialReq.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStageOrderNo).collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(repayTrialReq.getUid(), null, stageOrderNoList, null);
        if(CollectionUtils.isEmpty(stageOrderWrapperList)){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_PLAN_NOT_FOUND);
        }
        String assetType = fundConfig.getAssetType(stageOrderWrapperList.get(0).getBank().name(), stageOrderWrapperList.get(0).getAssetId());
        return Constant.HEAVY_ASSET.equals(assetType);
    }

    /**
     * 分期制订单是否允许使用V3试算接口，如果不允许则需要使用V2试算接口
     * <p>
     * 依次判断下述四个规则：
     * 1.如果本次还款所涉及的所有订单都在白名单里面，则可以使用V3接口，返回true;
     * 2.如果本次还款所涉及的任意订单在黑名单里面，则不可以使用V3接口，返回false;
     * 3.如果本次还款所涉及的订单既不在白名单，也不在黑名单，则默认使用V2接口，返回false;
     * 4.如果本次还款决策结果是使用V2,但其中包含必须使用V3试算的订单，则抛出异常
     *
     * @param assetIdList
     * @return
     */
    public boolean checkGray2RepayTrialV3Supported(List<String> assetIdList) {
        Boolean onlyRepayTrialV3Supported = false;
        boolean whiteListCheckResult = assetIdList.stream().allMatch(assetId -> grayApiConfigs.getRepayTrialV3WhiteAssetIdList().contains(assetId));
        boolean blankListCheckResult = assetIdList.stream().noneMatch(assetId -> grayApiConfigs.getRepayTrialV3BlankAssetIdList().contains(assetId));
        Boolean whiteAndBlankCheckResult = whiteListCheckResult && blankListCheckResult;

        if (!whiteAndBlankCheckResult) {
            onlyRepayTrialV3Supported = assetIdList.stream().anyMatch(assetId -> grayApiConfigs.getRepayTrialV3OnlyAssetIdList().contains(assetId));
        }
        if (onlyRepayTrialV3Supported) {
            throw REExceptionUtils.newClientException(ErrorCode.BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY);
        }
        return whiteAndBlankCheckResult;
    }


    /**
     * 检查是否账期制交易行为
     * * 1.repayCategory = Bill
     * * 2.billRepayTrialList is not empty
     * * 3.stageOrder.businessType=EnjoyPay
     *
     * @param repayTrialReq
     */
    private boolean isBillRepay(RepayTrialReq repayTrialReq) {
        if (ObjectUtils.isEmpty(repayTrialReq)) {
            return false;
        }
        if (RepayCategory.isBill(repayTrialReq.getRepayCategory())) {
            return true;
        }
        if (CollectionUtils.isNotEmpty(repayTrialReq.getBillRepayTrialList())) {
            return true;
        }
        if (CollectionUtils.isNotEmpty(repayTrialReq.getStageRepayTrialList())) {

            List<String> stageOrderNoList = repayTrialReq.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStageOrderNo).distinct().collect(Collectors.toList());
            // 要试算的分期号列表
            //List<String> stagePlanNoList = req.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStagePlanNo).distinct().collect(Collectors.toList());
            //查询需要试算的分期向前

            List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(repayTrialReq.getUid(), null, stageOrderNoList, Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));

            List<StageOrderWrapper> enjoyPayStageOrderWrapperList = stageOrderWrapperList.stream().filter(stageOrderWrapperItem -> BusinessTypeEnum.ENJOY_PAY.equals(stageOrderWrapperItem.getBusinessType()) || BusinessTypeEnum.FUN_PAY.equals(stageOrderWrapperItem.getBusinessType())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(enjoyPayStageOrderWrapperList) && enjoyPayStageOrderWrapperList.size() == stageOrderWrapperList.size()) {
                return true;
            }
        }
        return false;
    }


    private void checkHeavyAndLightAssetRepay(List<String> stageOrderNoList, List<StageOrderWrapper> stageOrderWrapperList) {
        //轻重资产不能一起还款
        List<String> assetTypeList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            assetTypeList.add(fundConfig.getAssetType(stageOrderWrapper.getBank().name(), stageOrderWrapper.getAssetId()));
        });
        long assetTypeCounter = assetTypeList.stream().distinct().count();
        if (assetTypeCounter != 1) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_SUBMIT_MULTI_BIZ_ASSET_TYPE, JSON.toJSONString(stageOrderNoList));
        }
    }

    private List<String> getRepayAssetType(List<StageOrderWrapper> stageOrderWrapperList) {
        //轻重资产不能一起还款
        List<String> assetTypeList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            assetTypeList.add(fundConfig.getAssetType(stageOrderWrapper.getBank().name(), stageOrderWrapper.getAssetId()));
        });
        return assetTypeList;
    }


    /**
     * @param uid
     * @param stageOrderNoList
     * @return
     */
    public Boolean switchForRepayAny(String uid, List<String> stageOrderNoList) {
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailNoActByConditions(uid, null, stageOrderNoList, null);
        List<ProductEnum> productEnumList = stageOrderWrapperList.stream()
                .filter(item -> ProductEnum.ANY_REPAY.equals(item.getProduct()))
                .map(StageOrderWrapper::getProduct)
                .distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(productEnumList)) {
            return configs.getRepayAnySwitch();
        }
        return false;
    }

    /**
     * 通过资金配置中心更新订单的资方配置-根据灰度接口条件
     *
     * @param uid
     * @param stageOrderWrapperList
     */
    public void refreshOrderAssetAttributeByGrayApi(String uid, List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(grayApiConfigs.getGrayApiV3UidPrefix())) {
            // 提前结清相关配置更新为资金配置中心的取值
            refreshOrderAssetFeeRule(stageOrderWrapperList);
            // 资方利率上限配置更新为资金配置中心的取值
            refreshOrderAssetFeeLimit(stageOrderWrapperList);
        }
        for (String uidPrefix : grayApiConfigs.getGrayApiV3UidPrefix()) {
            if (uid.startsWith(uidPrefix)) {
                // 提前结清相关配置更新为资金配置中心的取值
                refreshOrderAssetFeeRule(stageOrderWrapperList);
                // 从资金配置中心取费率挡板信息，后续算费系统用
                refreshOrderAssetFeeLimit(stageOrderWrapperList);
                break;
            }
        }
    }

    @Override
    public boolean switchForGrayRepayTrial(String uid, String orderType) {
        //return false;
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(orderType)) {
            return false;
        }
        List<String> grayTrailUidPrefixList = grayApiConfigs.getTrial4fcGrayMap().get(orderType);
        for (String grayTrailUidPrefix : grayTrailUidPrefixList) {
            if (uid.startsWith(grayTrailUidPrefix)) {
                return true;
            }
        }
        return false;
        //  return loanClient.inProxyGray(uid, orderType);
    }

    /**
     * 提前结清相关配置更新为资金配置中心的取值
     *
     * @param orderWrappers 订单信息列表
     */
    public void refreshOrderAssetFeeRule(List<StageOrderWrapper> orderWrappers) {
        orderWrappers.forEach(item -> {
            if (isLightAsset(item.getBank().name(), item.getAssetId())) {
                item.setAssetsAttribute(Constant.LIGHT_ASSET);
            } else {
                item.setAssetsAttribute(Constant.HEAVY_ASSET);
            }
            earlySettleFeeRuleService.refreshEarlySettleFeeConfig4StageOrder(item);
        });
    }

    //测试使用

    /**
     * 提前结清相关配置更新为资金配置中心的取值
     *
     * @param orderWrappers 订单信息列表
     */
    @Deprecated
    public List<StageOrderWrapper> refreshStageOrderWrapperList(List<StageOrderWrapper> orderWrappers) {
        orderWrappers.forEach(item -> {
            if (isLightAsset(item.getBank().name(), item.getAssetId())) {
                item.setAssetsAttribute(Constant.LIGHT_ASSET);
            } else {
                item.setAssetsAttribute(Constant.HEAVY_ASSET);
            }
            earlySettleFeeRuleService.refreshEarlySettleFeeConfig4StageOrder(item);
        });
        return orderWrappers;
    }

    /**
     * 资方利率上限配置更新为资金配置中心的取值
     *
     * @param orderWrappers 订单信息列表
     */
    public void refreshOrderAssetFeeLimit(List<StageOrderWrapper> orderWrappers) {
        orderWrappers.forEach(item -> {
            fundFeeLimitService.refreshFundFeeLimit4StageOrder(item);
        });
    }

    /**
     * 根据资方信息判断是否是轻资产资方
     *
     * @param assetBank
     * @param assetId
     * @return
     */
    public boolean isLightAsset(String assetBank, String assetId) {
        String key = new StringBuilder(assetBank).append("-").append(assetId).toString();
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
            return Constant.LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
        }

        return false;
    }

    public boolean checkRepayVe330WhiteUid(String uid) {
        for (String uidPrefix : grayApiConfigs.getRepayVe330WhiteUidPrefixList()) {
            if (uid.startsWith(uidPrefix)) {
                return true;
            }
        }
        return false;
    }


    /**
     * 灰度验证内置对象
     */
    static class GrayItem {
        //请求规则
        Object source;
        //配置规则
        Object regex;

        public GrayItem(Object source, Object regex) {
            this.source = source;
            this.regex = regex;
        }
    }

    /**
     * 灰度验证内置对象
     */
    static class GrayUtils {
        static Function<GrayItem, Boolean> inListFunction = grayItem -> {
            List regexList = (List) grayItem.regex;
            //配置项为空，该条件全部通过，不进入灰度规则
            if (CollectionUtils.isEmpty(regexList)) {
                return true;
            }
            if (regexList.contains(grayItem.source)) {
                return true;
            }
            //log.warn("inListFunction gray test return false.regex={},while source={}", JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
            return false;
        };

        static Function<GrayItem, Boolean> allInListFunction = grayItem -> {
            List regexList = (List) grayItem.regex;
            List sourceList = (List) grayItem.source;
            //配置项为空，该条件全部通过，不进入灰度规则
            if (CollectionUtils.isEmpty(regexList)) {
                //log.warn("allInListFunction gray test return false.regex={},while source={}", JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
                return true;
            }
            boolean grayResult = CollectionUtils.containsAll(regexList, sourceList);
            //log.warn("allInListFunction gray test return {}.regex={},while source={}", grayResult, JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
            return grayResult;
        };

        static Function<GrayItem, Boolean> anyInListFunction = grayItem -> {
            List regexList = (List) grayItem.regex;
            List sourceList = (List) grayItem.source;
            //配置项为空，该条件全部通过，不进入灰度规则
            if (CollectionUtils.isEmpty(regexList)) {
                return false;
            }
            boolean grayResult = CollectionUtils.containsAny(regexList, sourceList);
            //log.warn("anyInListFunction gray test return {}.regex={},while source={}", grayResult, JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
            return grayResult;
        };

        static Function<GrayItem, Boolean> anyMatchedListFunction = grayItem -> {
            List<String> regexList = (List<String>) grayItem.regex;
            String source = (String) grayItem.source;
            //配置项为空，该条件全部通过，不进入灰度规则
            if (CollectionUtils.isEmpty(regexList)) {
                return true;
            }
            boolean grayResult = regexList.stream().filter(regex -> source.startsWith(regex)).count() > 0;
            //log.warn("anyMatchedListFunction gray test return {}.regex={},while source={}", grayResult, JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
            return grayResult;
        };

        static Function<GrayItem, Boolean> equalStringFunction = grayItem -> {
            String regex = (String) grayItem.regex;
            String source = (String) grayItem.source;
            //配置项为空，该条件全部通过，不进入灰度规则
            if (StringUtils.isEmpty(regex)) {
                return true;
            }
            if (StringUtils.isEmpty(source)) {
                //log.warn("equalStringFunction gray test return false.regex={},while source={}", JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
                return false;
            }
            boolean grayResult = source.equals(ObjectUtils.defaultIfNull(regex, source));
            //log.warn("equalStringFunction gray test return {}.regex={},while source={}", grayResult, JSON.toJSONString(grayItem.regex), JSON.toJSON(grayItem.source));
            return grayResult;
        };
    }

}
