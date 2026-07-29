package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.assemble.element.domainobj.channelcore.RepayConfigElementObject;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.channelcoreconfig.client.confplus.ChannelConfigClient;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.client.ChannelCoreConfigClient;
import cn.caijiajia.repayfront.client.LoanCoreClient;
import cn.caijiajia.repayfront.client.delegate.TradeOrderFeignDelegator;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.constant.SmartFunSwitchCode;
import cn.caijiajia.repayfront.common.constant.StagePlanStatusEnum;
import cn.caijiajia.repayfront.common.req.*;
import cn.caijiajia.repayfront.common.resp.*;
import cn.caijiajia.repayfront.common.vo.*;
import cn.caijiajia.repayfront.configuration.ConfigSmartFunctions;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.domain.bo.LoanTermBo;
import cn.caijiajia.repayfront.domain.bo.RefuseRepayInfoBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.service.IGrayCheckModeService;
import cn.caijiajia.repayfront.service.IRepayBizFlowService;
import cn.caijiajia.repayfront.service.IRepayOrderService;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.predicates.RepayCheckValidate;
import cn.caijiajia.repayfront.service.predicates.RepayConfigValidate;
import cn.caijiajia.repayfront.service.predicates.RepayGrayValidate;
import cn.caijiajia.repayfront.service.predicates.check.CheckMultiPackRepayPredicate;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 还款订单服务实现类
 * <p>
 * 该类是还款校验的核心服务实现，提供了完整的还款前置校验功能，包括：
 * <ul>
 *   <li>还款规则配置查询与校验</li>
 *   <li>还款置灰规则校验（控制还款按钮是否可用）</li>
 *   <li>还款前置校验（提交还款前的最终校验）</li>
 *   <li>账期制还款校验</li>
 *   <li>多订单/多分期还款校验</li>
 *   <li>线上/线下还款场景的差异化校验</li>
 * </ul>
 * </p>
 *
 * @author zengxiaojie
 * @date 2019/7/2
 */
@Service
@Slf4j
public class RepayOrderServiceImpl implements IRepayOrderService {

    private static final Logger logger = Logger.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LoanCoreClient loanCoreClient;

    @Autowired
    private RepayGrayValidate repayGrayValidate;

    @Autowired
    private RepayConfigValidate repayConfigValidate;

    @Autowired
    private RepayCheckValidate repayCheckValidate;

    @Autowired
    private RepayCommonService repayCommonService;

    @Autowired
    private IRepayBizFlowService repayBizFlowService;

    @Autowired
    private TradeOrderFeignDelegator tradeOrderFeignDelegator;

    @Autowired
    private CheckMultiPackRepayPredicate checkMultiPackRepayPredicate;

    @Autowired
    private IBizMapRepository bizMapRepository;
    @Autowired
    private ChannelCoreConfigClient channelCoreConfigClient;
    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private ConfigsFunction configsFunction;
    @Autowired
    @Qualifier("grayCheckModeServiceMap")
    private Map<String, IGrayCheckModeService> grayCheckModeServiceMap;
    @Autowired
    private ChannelConfigClient channelConfigClient;
    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;
    @Autowired
    private ConfigSmartFunctions configSmartFunctions;

    @Autowired
    private RepayRuleConfigGray repayRuleConfigGray;


    /**
     * 资金配置中心还款公共规则检查
     * <p>
     * 遍历还款订单列表，对每个订单执行bizFlow流程进行还款灰度校验。
     * 收集校验失败的分期计划并返回拒绝列表。
     * </p>
     *
     * @param repayOrderBoList 还款订单业务对象列表
     * @return 还款规则检测后的拒绝分期列表
     */
    @Override
    public List<RefusedRepayPlanVo> commonRepayCheck(List<RepayOrderBo> repayOrderBoList) {
        List<RefusedRepayPlanVo> refusedRepayPlanVoList = Lists.newArrayList();
        repayOrderBoList.forEach(repayOrderBo -> {
            RepayOrderBo orderBo = repayBizFlowService.repayGrayBizFlowHandler(repayOrderBo);
            if (orderBo != null && CollectionUtils.isNotEmpty(orderBo.getRefusedRepayPlanList())) {
                refusedRepayPlanVoList.addAll(ConvertUtils.convertByMapper(orderBo.getRefusedRepayPlanList(), RefusedRepayPlanVo.class, modelMapper));
            }
        });
        return refusedRepayPlanVoList;
    }

    /**
     * 还款规则配置查询
     * <p>
     * 目前仅适用于账期制还款场景。
     * 根据账单号列表查询分期信息，获取还款规则配置，并判断是否支持部分还款。
     * </p>
     *
     * @param repayOrderConfReq 还款订单配置请求对象
     * @return 还款订单配置响应对象，包含是否支持部分还款标识
     */
    @Override
    public RepayOrderConfResp repayConfig(RepayOrderConfReq repayOrderConfReq) {
        boolean repayCategory = repayOrderConfReq.getRepayCategory() != null && RepayCategory.BILL.equals(repayOrderConfReq.getRepayCategory());
        if (BooleanUtils.isNotTrue(repayCategory) || CollectionUtils.isEmpty(repayOrderConfReq.getBillNoList())) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }

        List<LoanTermBo> loanTermBoList = loanCoreClient.getStageOrderByStmtNos(repayOrderConfReq.getUid(), repayOrderConfReq.getBillNoList());
        List<RepayOrderBo> repayOrderBoList = Lists.newArrayList();
        loanTermBoList.stream().forEach(loanTermBo -> {
                    RepayOrderBo repayOrderBo = convert2RepayOrderBo(loanTermBo);
                    repayOrderBo.setAssetsAttribute(repayCommonService.getAssetsAttributeByAssetKey(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId()));
                    repayOrderBo.setChannelGroup(StringUtils.defaultIfBlank(channelConfigClient.queryChannelGroup(repayOrderBo.getChannel(), repayOrderBo.getChannelGroup()), Constants.CHANNEL_DEFAULT_DIMENSION_VAL));
                    repayOrderBo.setUid(repayOrderConfReq.getUid());
                    refreshRepayRuleBo(repayOrderBo, repayOrderConfReq.getRepayWay(), loanTermBo.getAssetBank(), loanTermBo.getAssetId());
                    repayOrderBoList.add(repayOrderBo);
                }
        );

        try {
            repayConfigValidate.validate(repayOrderBoList);
        } catch (CjjClientException | CjjServerException | HttpClientException e) {

        }
        return RepayOrderConfResp.builder()
                .result(true)
                .showAppPartRepayTag(repayOrderBoList.stream().map(RepayOrderBo::isShowAppPartRepayTag).allMatch(BooleanUtils::isTrue))
                .build();
    }

    /**
     * 刷新并赋值资金配置中心还款校验规则
     */
    private void refreshRepayRuleBo(RepayOrderBo repayOrderBo, RepayWay repayWay, String assetBank, String assetId) {
        repayOrderBo.setRepayWay(repayWay);
        repayOrderBo.setRepayRule(repayCommonService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, repayOrderBo.getProductType(), repayOrderBo.getChannelGroup(), repayOrderBo.getAssetsAttribute(), repayOrderBo.getUid()));
    }

    /**
     * 通过核心的分期信息构建组装 repayfront 的校验对象
     */
    private RepayOrderBo convert2RepayOrderBo(LoanTermBo loanTermBo) {
        RepayOrderBo repayOrderBo = RepayOrderBo.builder()
                .assetBank(loanTermBo.assetBank)
                .assetId(loanTermBo.assetId)
                .assetKey(loanTermBo.assetKey)
                .channel(loanTermBo.getChannel())
                .build();
        StagePlanBo stagePlanBo = StagePlanBo.builder()
                .stagePlanNo(loanTermBo.getTermId())
                .assetBank(loanTermBo.assetBank)
                .assetId(loanTermBo.assetId)
                .assetKey(loanTermBo.assetKey)
                .status(loanTermBo.getTermStatus().name())
                .build();
        List<StagePlanBo> repayPlanBoList = Lists.newArrayList(stagePlanBo);
        repayOrderBo.setRepayPlanBoList(repayPlanBoList);
        return repayOrderBo;
    }


    /**
     * 还款置灰规则校验
     * <p>
     * 用于控制还款按钮是否可用（置灰）。执行以下校验：
     * <ol>
     *   <li>检查用户是否在白名单，白名单用户不做校验</li>
     *   <li>构建还款订单及规则对象</li>
     *   <li>执行公共规则检查</li>
     *   <li>执行差异化规则校验</li>
     * </ol>
     * 返回不允许还款的分期列表。
     * </p>
     *
     * @param repayOrderGrayReq 还款订单置灰请求对象
     * @return 还款订单置灰响应对象，包含被拒绝的分期列表
     */
    @Override
    public RepayOrderGrayResp repayGray(RepayOrderGrayReq repayOrderGrayReq) {
        // 加入到白名单的用户不做还款验证
        if (existWhiteList(repayOrderGrayReq)) {
            return RepayOrderGrayResp.builder()
                    .refusedRepayPlanVoList(null)
                    .build();
        }

        // 对传入的订单打标签分类，构建相关验证对象
        List<RepayOrderBo> repayOrderBoList = buildRepayOrderAndRule(repayOrderGrayReq);
        if (CollectionUtils.isEmpty(repayOrderBoList)) {
            return RepayOrderGrayResp.builder()
                    .refusedRepayPlanVoList(null)
                    .build();
        }

        //公共规则检查
        List<RefusedRepayPlanVo> refusedRepayPlanVoList = commonRepayCheck(repayOrderBoList);

        if (refusedRepayPlanVoList.size() > 0) {
            return RepayOrderGrayResp.builder()
                    .refusedRepayPlanVoList(refusedRepayPlanVoList)
                    .build();
        }

        try {
            // 差异化规则校验
            repayGrayValidate.validate(repayOrderBoList);
        } catch (RepayFrontBizException e) {
            refreshRefusedList(refusedRepayPlanVoList, e);
        }

        return RepayOrderGrayResp.builder()
                .refusedRepayPlanVoList(refusedRepayPlanVoList)
                .build();
    }

    /**
     * 多场景模式的还款置灰校验
     * <p>
     * 支持按照不同的校验模式（如按订单、按分期等）对还款进行置灰校验。
     * 根据配置的校验模式，将订单数据转换为对应模式的校验对象，然后执行置灰校验，
     * 最后将多个场景的校验结果聚合返回。
     * </p>
     *
     * @param repayOrderModeGrayReq 多场景模式还款置灰请求对象
     * @return 还款订单置灰响应对象，包含被拒绝的分期列表
     */
    @Override
    public RepayOrderGrayResp repayGrayModeCheck(RepayOrderModeGrayReq repayOrderModeGrayReq) {
        final List<RepayOrderVo> repayOrderVoList = repayOrderModeGrayReq.getRepayOrderVoList();
        final List<RepayOrderVo> repayModeOrderVoList = Lists.newArrayList();
        try {
            // 基础订单查询
            List<StagePlanDom> stagePlanList = this.queryLendingStagePlanDoms(repayOrderModeGrayReq.getUid(),
                    repayOrderVoList.stream().map(RepayOrderVo::getOrderNo).collect(Collectors.toList()),
                    repayOrderModeGrayReq.getQueryCache());
            final Map<String, List<StagePlanDom>> stagePlanDomGroup = stagePlanList.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));
            // by模式分组转换订单数据
            repayOrderVoList.forEach(repayOrderVo -> {
                final String grayCheckMode = repayOrderVo.getGrayCheckMode();
                final IGrayCheckModeService grayCheckModeService = grayCheckModeServiceMap.get(grayCheckMode);
                if (grayCheckModeService == null) {
                    throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_NOT_SUPPORT);
                }
                repayModeOrderVoList.add(grayCheckModeService.buildRepayOrderByMode(repayOrderVo, stagePlanDomGroup));
            });
        } catch (Exception e) {
            log.warn("repayGrayModeCheck param error", e);
            // 参数业务异常需要兜底,代码参数会有问题,需要暴露给前置研发
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", repayOrderModeGrayReq.getUid());
            jsonObject.put("date", new Date());
            jsonObject.put("bizKey", Constants.METRIC_REPAY_GRAY_CHECK_PARAM_BIZ_ERROR);
            jsonObject.put("desc", "repayGrayModeCheck param error");
            jsonObject.put("caller", ParameterThreadLocal.getRequester());
            jsonObject.put("requestId", ParameterThreadLocal.getRequestId());
            MetricsLogger.logJson(Constants.METRIC_REPAY_GRAY_CHECK_PARAM_BIZ_ERROR, jsonObject);
            return this.repayGray(repayOrderModeGrayReq);
        }
        // 执行置灰校验
        RepayOrderGrayReq repayOrderGrayReqNew = new RepayOrderModeGrayReq();
        modelMapper.map(repayOrderModeGrayReq, repayOrderGrayReqNew);
        repayOrderGrayReqNew.setRepayOrderVoList(repayModeOrderVoList);
        final RepayOrderGrayResp repayOrderGrayResp = this.repayGray(repayOrderGrayReqNew);
        // 聚合查询结果
        return this.aggregationGrayResults(repayOrderVoList, repayModeOrderVoList, repayOrderGrayResp);
    }


    /**
     * 还款前置校验（V1版本）
     * <p>
     * 用于用户提交还款前的最终校验。执行以下检查：
     * <ol>
     *   <li>检查用户是否在白名单</li>
     *   <li>构建还款订单及规则对象</li>
     *   <li>API渠道提前结清特殊校验</li>
     *   <li>执行公共规则检查</li>
     *   <li>执行差异化规则校验</li>
     * </ol>
     * 返回校验结果，包括是否通过、拒绝原因、是否支持部分还款等。
     * </p>
     *
     * @param repaymentCheckReq 还款校验请求对象
     * @return 还款校验响应对象
     */
    @Override
    public RepaymentCheckResp repayCheck(RepaymentCheckReq repaymentCheckReq) {
        // 加入到白名单的用户不做还款验证
        if (existWhiteList(repaymentCheckReq)) {
            return RepaymentCheckResp.builder()
                    .result(true)
                    .build();
        }

        // 对传入的订单打标签分类
        List<RepayOrderBo> repayOrderBoList = buildRepayOrderAndRule(repaymentCheckReq);

        //API渠道进入还款特殊校验逻辑
        if(StringUtils.isNotBlank(repaymentCheckReq.getAssetSourceChannel())  //入参有值(该参数理论上只有API渠道嵌入的还呗H5页面进入才会传值)
                && repayOrderBoList.stream().anyMatch(RepayOrderBo::isEarlyClearRepay)  //存在提前结清的订单
                && !checkEarlySellte(repaymentCheckReq.getAssetSourceChannel(),repaymentCheckReq.getUid())){ //资产车间配置不支持

            List<RepayOrderBo> refusedOrderList = repayOrderBoList.stream().filter(RepayOrderBo::isEarlyClearRepay).collect(Collectors.toList());
            List<RefusedRepayPlanVo> refusedRepayPlanVoList = Lists.newArrayList();
            refusedOrderList.forEach(repayOrderBo -> {
                repayOrderBo.getRepayPlanBoList().forEach(stagePlanBo -> {
                    refusedRepayPlanVoList.add(RefusedRepayPlanVo.builder()
                            .orderNo(repayOrderBo.getOrderNo())
                            .assetId(repayOrderBo.getAssetId())
                            .bank(repayOrderBo.getAssetBank())
                            .planNo(stagePlanBo.getStagePlanNo())
                            .code(ErrorResponseConstants.MULTI_NO_EXCEED_CLEAR.getCode())
                            .msg(ErrorResponseConstants.MULTI_NO_EXCEED_CLEAR.getMsg())
                            .build());
                });

            });
            return RepaymentCheckResp.builder()
                    .result(false)
                    .showAppPartRepayTag(false)
                    .refusedRepayPlanVos(refusedRepayPlanVoList)
                    .build();
        }
        //公共规则检查
        List<RefusedRepayPlanVo> refusedRepayPlanVoList = commonRepayCheck(repayOrderBoList);
        if (refusedRepayPlanVoList.size() > 0) {
            return RepaymentCheckResp.builder()
                    .result(false)
                    .showAppPartRepayTag(false)
                    .refusedRepayPlanVos(refusedRepayPlanVoList).build();
        }

        try {
            // 差异化规则校验
            repayCheckValidate.validate(repayOrderBoList);
        } catch (RepayFrontBizException e) {
            Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> logger.info(LogPayLoad.of("repay check refuse rule :" + stackTraceBo, repayOrderBoList)));
            return RepaymentCheckResp.builder()
                    .result(false)
                    .showAppPartRepayTag(false)
                    .code(e.getCode())
                    .msg(e.getMsg())
                    .build();
        }

        return RepaymentCheckResp.builder()
                .result(true)
                .showAppPartRepayTag(repayOrderBoList.stream().map(RepayOrderBo::isShowAppPartRepayTag).allMatch(BooleanUtils::isTrue))
                .build();
    }

    /**
     * API渠道H5还款提交结清校验
     * @return  false 不支持，true 支持
     */
    private Boolean checkEarlySellte(String assetSourceChannel, String uid) {
        if(StringUtils.isBlank(assetSourceChannel) || StringUtils.isBlank(uid)){
            return Boolean.TRUE;
        }
        //uid在白名单默认支持。
        Optional<BizMapPo> bizMapPo = bizMapRepository.selectOneByKeyAndValue(BizMapCode.UID_WHITE_LIST, uid);
        if(bizMapPo.isPresent()){
            return Boolean.TRUE;
        }

        RepayConfigElementObject repayConfig = channelCoreConfigClient.queryChannelRepayConfig(assetSourceChannel);
        if(repayConfig == null || repayConfig.getCanPrepay() == null){
            return Boolean.TRUE;
        }
        return repayConfig.getCanPrepay();
    }

    /**
     * 还款前置校验（V2版本 - 线下还款专用）
     * <p>
     * 专门用于线下还款场景（人工还款、AO线下还款）的校验。
     * 与V1版本的区别在于：
     * <ul>
     *   <li>只支持MANUAL_DEDUCT和AO_OFFLINE两种还款方式</li>
     *   <li>执行多订单还款校验</li>
     *   <li>使用bizFlow流程进行规则校验</li>
     *   <li>支持按分期维度返回拒绝列表</li>
     * </ul>
     * </p>
     *
     * @param repaymentCheckReq 还款校验请求对象
     * @return 还款校验响应对象
     */
    @Override
    public RepaymentCheckResp repayCheckV2(RepaymentCheckReq repaymentCheckReq) {
        // 还款方式repayWay不能为空，且只能是MANUAL_DEDUCT、AO_OFFLINE
        boolean repayWaySupported = repaymentCheckReq.getRepayWay() != null && (RepayWay.isAoOffline(repaymentCheckReq.getRepayWay()) || RepayWay.isManualDeduct(repaymentCheckReq.getRepayWay()));
        if (BooleanUtils.isNotTrue(repayWaySupported)) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL.getMsg());
        }

        //对传入订单信息组装为校验规则
        if (configSmartFunctions.isSwitchOn(SmartFunSwitchCode.SUPPORT_DCP_ORDER_REPAY_CHECK)) {
            repaymentCheckReq.setQueryEpByOrderNo(true);
        }
        List<RepayOrderBo> repayOrderBoList = buildRepayOrderAndRule(repaymentCheckReq);

        //检查多订单还款校验规则
        try {
            checkMultiPackRepayPredicate.apply(repayOrderBoList);
        } catch (RepayFrontBizException e) {
            Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> logger.info(LogPayLoad.of("repay check refuse rule :" + stackTraceBo, repayOrderBoList)));
            return RepaymentCheckResp.builder().result(false).code(e.getCode()).msg(e.getMsg()).build();
        }

        //规则校验拒绝分期信息列表以及命中规则引用关系
        List<RefusedRepayPlanVo> refusedRepayPlanVoList = Lists.newArrayList();
        AtomicReference<RefuseRepayInfoBo> refuseRepayInfoReference = new AtomicReference<>();

        // 开始走bizFlow流程
        repayOrderBoList.stream().anyMatch(repayOrderBoItem -> {
            RepayOrderBo repayOrderBo = repayBizFlowService.repayGrayBizFlowHandler(repayOrderBoItem, Constants.REPAY_CHECK_BIZFLOW_BIZKEY_V2);
            logger.debug(String.format("bizFlow key:%s result is %s", Constants.REPAY_CHECK_BIZFLOW_BIZKEY_V2, JSON.toJSONString(repayOrderBo)));
            // 将不符合校验规则的分期加入拒绝列表
            if (repayOrderBo != null && CollectionUtils.isNotEmpty(repayOrderBo.getRefusedRepayPlanList())) {
                List<RefusedRepayPlanVo> repayPlanVos = repayOrderBo.getRefusedRepayPlanList().stream()
                        .map(refusedRepayPlanBo -> modelMapper.map(refusedRepayPlanBo, RefusedRepayPlanVo.class))
                        .collect(Collectors.toList());
                refusedRepayPlanVoList.addAll(repayPlanVos);
            }

            if (repayOrderBo != null && repayOrderBo.getRefuseRepayInfo() != null) {
                refuseRepayInfoReference.set(repayOrderBo.getRefuseRepayInfo());
                return true;
            }
            return false;
        });

        //构建还款规则校验结果对象 RepaymentCheckResp
        RepaymentCheckResp repaymentCheckResp = RepaymentCheckResp.builder().result(true).build();
        if (refuseRepayInfoReference.get() != null) {
            repaymentCheckResp.setResult(false);
            repaymentCheckResp.setCode(refuseRepayInfoReference.get().getCode());
            repaymentCheckResp.setMsg(refuseRepayInfoReference.get().getMsg());
        }
        if (CollectionUtils.isNotEmpty(refusedRepayPlanVoList)) {
            repaymentCheckResp.setResult(false);
            repaymentCheckResp.setRefusedRepayPlanVos(refusedRepayPlanVoList);
        }
        return repaymentCheckResp;
    }


    @Override
    public void buildMonitorMeta(RepaymentCheckReq checkReq, RepaymentCheckResp checkResp) {
        if (checkResp != null) {
            String msg = StringUtils.defaultIfBlank(checkResp.getMsg(), null);
            int code = checkResp.getCode();
            List<RefusedRepayPlanVo> refusedRepayPlanVos = checkResp.getRefusedRepayPlanVos();
            if (CollectionUtils.isNotEmpty(refusedRepayPlanVos)) {
                code = refusedRepayPlanVos.get(0).getCode();
                msg = refusedRepayPlanVos.get(0).getMsg();
            }
            if (BooleanUtils.isTrue(checkResp.isResult())) {
                msg = "成功";
            }
            String uid = null;
            String assetId = null;
            List<RepayOrderVo> repayOrderVoList = checkReq.getRepayOrderVoList();
            if (CollectionUtils.isNotEmpty(repayOrderVoList)) {
                Set<String> uidSet = repayOrderVoList.stream().map(repayOrderVo -> repayOrderVo.getUid()).collect(Collectors.toSet());
                uid = StringUtils.join(uidSet.toArray(), ",");
                Set<String> assetIdSet = repayOrderVoList.stream().map(repayOrderVo -> repayOrderVo.getAssetId()).filter(Objects::nonNull).collect(Collectors.toSet());
                assetId = StringUtils.join(assetIdSet.toArray(), ",");
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("code", code);
            jsonObject.put("msg", msg);
            jsonObject.put("uid", uid);
            jsonObject.put("date", new Date());
            jsonObject.put("asstId", assetId);
            MetricsLogger.logJson(Constants.REPAY_CHECK_RESULT_METRIC_KEY, jsonObject);
        }
    }

    /**
     * 账期制还款校验
     * <p>
     * 针对账期制还款场景的专项校验，主要检查：
     * <ul>
     *   <li>多账期时不进行拦截</li>
     *   <li>单账期时检查是否有分期还款中</li>
     *   <li>非提前还款不进行校验</li>
     *   <li>提前还款时检查是否在限制天数内</li>
     *   <li>单期提前还款限制校验</li>
     * </ul>
     * </p>
     *
     * @param repayBillCheckReq 账期制还款校验请求对象
     * @return 账期制还款校验响应对象
     */
    @Override
    public RepayBillCheckResp repayBillCheck(RepayBillCheckReq repayBillCheckReq) {
        if(repayBillCheckReq.getBillNoList().size() > 1){
            //多账期时不进行拦截
            return RepayBillCheckResp.builder()
                    .result(true)
                    .build();
        }
        List<LoanTermBo> loanTermBoList = loanCoreClient.getStageOrderByStmtNos(repayBillCheckReq.getUid(), repayBillCheckReq.getBillNoList());
        //过滤出未还分期
        loanTermBoList = loanTermBoList.stream().filter(item -> StagePlanStatusEnum.LENDING.name().equals(item.getLendStatus())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(loanTermBoList)){
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.STAGE_ORDER_OR_PLAN_CAN_NOT_FOUND, ErrorRspCode.STAGE_ORDER_OR_PLAN_CAN_NOT_FOUND.getMsg());
        }
        // 账单还款中校验
        final boolean thirdPaying = loanTermBoList.stream().anyMatch(loanTermBo -> Indicator.Y.name().equals(loanTermBo.getPayFlag()));
        if (thirdPaying) {
            final List<RefusedRepayBillVo> refusedRepayBillVos = loanTermBoList.stream()
                    .collect(Collectors.groupingBy(LoanTermBo::getAssetId, Collectors.toList()))
                    .values()
                    .stream()
                    .map(termBoList ->
                            RefusedRepayBillVo.builder()
                                    .bank(termBoList.get(0).getAssetBank())
                                    .assetId(termBoList.get(0).getAssetId())
                                    .billNo(termBoList.get(0).getStmtNo())
                                    .code(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getCode())
                                    .msg(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getMsg())
                                    .build()
                    ).collect(Collectors.toList());
            return RepayBillCheckResp.builder()
                    .result(false)
                    .refusedRepayBillVoList(refusedRepayBillVos)
                    .build();
        }
        //非提前还款不进行校验
        Date pmtDueDate = loanTermBoList.get(0).getPmtDueDate();
        if(pmtDueDate == null || DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), pmtDueDate) <= 0){
            return RepayBillCheckResp.builder()
                    .result(true)
                    .build();
        }
        Map<String, List<LoanTermBo>> termByAssetIdMap = loanTermBoList.stream().collect(Collectors.groupingBy(LoanTermBo::getAssetId, Collectors.toList()));
        List<RefusedRepayBillVo> refusedRepayBillVoList = Lists.newArrayList();
        termByAssetIdMap.forEach((assetId,termBoList) -> {
            String assetBank = termBoList.get(0).getAssetBank();
            RepayControlModule repayControlModule = repayRuleConfigService.getRepayControlModule(assetBank, assetId, repayBillCheckReq.getUid());
            if(repayControlModule != null){
                //当期plan-单期提前提交，时间限制规则 校验
                if(repayControlModule.getEarlyRepayLimitDays() != null && repayControlModule.getEarlyRepayLimitDays() > -1
                    && DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), pmtDueDate) > repayControlModule.getEarlyRepayLimitDays()){
                    refusedRepayBillVoList.add(RefusedRepayBillVo.builder()
                            .bank(assetBank)
                            .assetId(assetId)
                            .billNo(termBoList.get(0).getStmtNo())
                            .code(ErrorResponseConstants.SINGLE_EARLY_REPAY.getCode())
                            .msg(ErrorResponseConstants.SINGLE_EARLY_REPAY.getMsg())
                            .build());
                    return;
                }
                //当期plan-单期提前提交规则 校验
                if(BooleanUtils.isTrue(repayControlModule.getEarlyRepay())
                        && configsFunction.checkDcpEarlyRepayCurrPlanGray(repayBillCheckReq.getUid())){
                    refusedRepayBillVoList.add(RefusedRepayBillVo.builder()
                            .bank(assetBank)
                            .assetId(assetId)
                            .billNo(termBoList.get(0).getStmtNo())
                            .code(ErrorResponseConstants.SINGLE_EARLY_REPAY.getCode())
                            .msg(ErrorResponseConstants.SINGLE_EARLY_REPAY.getMsg())
                            .build());
                }
            }
        });
        if(CollectionUtils.isNotEmpty(refusedRepayBillVoList)){
            return RepayBillCheckResp.builder()
                    .result(false)
                    .refusedRepayBillVoList(refusedRepayBillVoList)
                    .build();
        }
        return RepayBillCheckResp.builder()
                .result(true)
                .build();
    }

    /**
     * 判断用户是否在白名单列表
     *
     * @param repaymentCheckReq 支持扩展到 uid 之外的其他各类白名单
     * @return true - 存在白名单 falase -不在白名单
     **/
    private boolean existWhiteList(RepaymentCheckReq repaymentCheckReq) {
        if (repaymentCheckReq != null && CollectionUtils.isNotEmpty(repaymentCheckReq.getRepayOrderVoList())) {
            String uid = repaymentCheckReq.getRepayOrderVoList().get(0).getUid();
            if (configs.getNoCheckUidList() != null && configs.getNoCheckUidList().contains(uid)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将订单置灰检查结果加入置灰列表
     *
     * @param refusedRepayPlanVoList 置灰列表
     * @param e                      检查结果
     */
    private void refreshRefusedList(List<RefusedRepayPlanVo> refusedRepayPlanVoList, RepayFrontBizException e) {
        Optional.ofNullable(repayCommonService.buildStackTraceBo(e)).ifPresent(stackTraceBo -> {
                    if (StringUtils.isBlank(stackTraceBo.getDetail())) {
                        return;
                    }
                    Map<String, List<RefusedRepayPlanVo>> refusedPlanMap = refusedRepayPlanVoList.stream().collect(Collectors.groupingBy(RefusedRepayPlanVo::getPlanNo));
                    RepayOrderBo repayOrderBo = JSON.parseObject(stackTraceBo.getDetail(), RepayOrderBo.class);
                    if (repayOrderBo == null || CollectionUtils.isEmpty(repayOrderBo.getRepayPlanBoList())) {
                        return;
                    }
                    for (StagePlanBo stagePlanBo : repayOrderBo.getRepayPlanBoList()) {
                        if (!refusedPlanMap.containsKey(stagePlanBo.getStagePlanNo())) {
                            RefusedRepayPlanVo planVo =
                                    RefusedRepayPlanVo.builder()
                                            .planNo(stagePlanBo.getStagePlanNo())
                                            .assetId(stagePlanBo.getAssetId())
                                            .bank(stagePlanBo.getAssetBank())
                                            .code(e.getCode())
                                            .msg(e.getMsg()).build();
                            refusedRepayPlanVoList.add(planVo);
                        }
                    }
                }
        );
    }


    /**
     * 根据传入订单号组装分期信息以及还款校验规则数据
     *
     * @param repaymentCheckReq
     * @return
     */
    private List<RepayOrderBo> buildRepayOrderAndRule(RepaymentCheckReq repaymentCheckReq) {

        // 根据UID分组，key是uid, value是还款请求list
        Map<String, List<RepayOrderVo>> repayOrderByUidMap = repaymentCheckReq.getRepayOrderVoList().stream().collect(Collectors.groupingBy(RepayOrderVo::getUid));

        List<StagePlanDom> stagePlanList = new ArrayList<>();
        repayOrderByUidMap.forEach((uid, repayOrderVoList) -> {
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .uid(uid)
                    .orderNoList(repayOrderVoList.stream().map(RepayOrderVo::getOrderNo).collect(Collectors.toList()))
                    .fetchPendingPlan(false)
                    .allowLooseData(repaymentCheckReq.getQueryCache())
                    .queryEpByOrderNo(repaymentCheckReq.getQueryEpByOrderNo())
                    .build();

            List<StagePlanDom> stagePlanDomResp = null;
            try {
                stagePlanDomResp = tradeOrderFeignDelegator.queryStagePlan(stagePlanQueryReq);
            } catch (Exception e) {
                logger.warn(e, String.format("orderNo [ %s ] call trade-order error", stagePlanQueryReq.getOrderNoList()));
            }
            Optional.ofNullable(stagePlanDomResp).ifPresent(stagePlanDomItem -> stagePlanList.addAll(stagePlanDomItem));
        });


        // 分组key:orderNo, value:资方分期列表
        Map<String, List<StagePlanDom>> stagePlanDomMap = stagePlanList.stream()
                .filter(stagePlanDom -> !Strings.isNullOrEmpty(stagePlanDom.getOrderNo()))
                .collect(Collectors.groupingBy(StagePlanDom::getOrderNo));

        // 分组key:orderNo, value:还款请求对象
        Map<String, RepayOrderVo> repayOrderByOrderNoMap = repaymentCheckReq.getRepayOrderVoList().stream()
                .collect(Collectors.toMap(RepayOrderVo::getOrderNo, Function.identity()));

        //对还款请求对象补充客户账/资金账查询获得的资方明细,以及还款校验规则配置等
        List<RepayOrderBo> repayOrderBoList = new ArrayList<>();
        repayOrderByOrderNoMap.forEach((orderNo, repayOrderVo) -> {
            repayOrderBoList.add(buildRepayOrderBo(repayOrderVo, (stagePlanDomMap != null ? stagePlanDomMap.get(orderNo) : null), repaymentCheckReq.getRepayWay()));
        });

        return repayOrderBoList;
    }

    /**
     * 根据查询的订单和分期信息构建还款检查对象 RepayOrderBo
     *
     * @param repayOrderVo     待校验还款订单信息
     * @param stagePlanDomList 资方分期信息
     * @param repayWay         还款方式
     * @return
     */
    private RepayOrderBo buildRepayOrderBo(RepayOrderVo repayOrderVo, List<StagePlanDom> stagePlanDomList, RepayWay repayWay) {
        // 判断是否调用docking降级
        if (CollectionUtils.isEmpty(stagePlanDomList) || stagePlanDomList.get(0).isDownGrading()) {
            List<StagePlanBo> stagePlanBoList = repayOrderVo.getStagePlanVos()
                    .stream()
                    .map(stagePlanVo -> StagePlanBo.builder().stagePlanNo(stagePlanVo.getPlanNo()).build())
                    .collect(Collectors.toList());
            return RepayOrderBo.builder()
                    .downGrading(true)
                    .uid(repayOrderVo.getUid())
                    .orderNo(repayOrderVo.getOrderNo())
                    .repayPlanBoList(stagePlanBoList)
                    .refusedRepayPlanList(new ArrayList<>())
                    .build();
        }

        // 获取第一期分期作为临时分期，用于获取一些订单维度的公共属性
        StagePlanDom tStagePlanDom = stagePlanDomList.get(0);
        if (StringUtils.isBlank(repayOrderVo.getBank()) || Constants.STRING_LOWER_NULL.equals(repayOrderVo.getBank())) {
            repayOrderVo.setBank(tStagePlanDom.getAssetBank());
        }
        if (StringUtils.isBlank(repayOrderVo.getAssetId()) || Constants.STRING_LOWER_NULL.equals(repayOrderVo.getAssetId())) {
            repayOrderVo.setAssetId(tStagePlanDom.getAssetProductId());
        }

        RepayOrderBo repayOrderBo = RepayOrderBo.builder()
                .downGrading(false)
                .repayWay(repayWay)
                .orderNo(tStagePlanDom.getOrderNo())
                .businessType(tStagePlanDom.getAccountType())
                .totalStage(tStagePlanDom.getTotalStage())
                .uid(repayOrderVo.getUid())
                .assetBank(repayOrderVo.getBank())
                .assetId(repayOrderVo.getAssetId())
                .productType(StringUtils.isBlank(repayOrderVo.getProductType()) ? tStagePlanDom.getProductCd() : repayOrderVo.getProductType())
                .freeRepay(BooleanUtils.isTrue(tStagePlanDom.getSupportAnyRepayInd()) ? Constants.STRING_Y : Constants.STRING_N)
                .channel(tStagePlanDom.getChannel())
                .build();

        // 对从后台查询到的分期信息进行分组，key:订单号+期数（不直接用分期号是因为部分轻资产存在资方和数禾分期号不一致的问题） value:分期计划
        Map<String, StagePlanDom> stagePlanDomMap = stagePlanDomList.stream()
                .collect(Collectors.toMap(k -> k.getOrderNo().concat(String.valueOf(k.getCurrStage())), Function.identity()));

        // 对从后台查询到的分期信息进行组装
        List<StagePlanBo> stagePlanBoList = repayOrderVo.getStagePlanVos().stream()
                .map(stagePlanVo -> {
                    StagePlanDom stagePlanDom = stagePlanDomMap.get(repayOrderVo.getOrderNo().concat(String.valueOf(stagePlanVo.getStageNo())));
                    //分期对象统一转换为标准分期BO，传入分期号不存在资方/客户账返回分期集合中，按照脏数据处理
                    StagePlanBo stagePlanBo = stagePlanDom == null ? null : convert2StagePlanBo(repayOrderVo, repayWay, repayOrderBo, stagePlanVo, stagePlanDom);
                    //如果有分期是最后一期，则将当前的校验规则标记为"结清还款"
                    if(stagePlanDom != null ){
                        if (stagePlanBo.isLastStage()) {
                            repayOrderBo.setClearRepay(true);
                            if(DateUtil.differMinutes(DateUtil.getNowDate(),stagePlanBo.getRepaymentDate()) > 0){
                                repayOrderBo.setEarlyClearRepay(true);
                            }
                        }
                        if(stagePlanBo.getStageNo() > 1){
                            stagePlanBo.setBeforePlanRepaymentDate(stagePlanDomMap.get(repayOrderVo.getOrderNo().concat(String.valueOf(stagePlanVo.getStageNo() - 1))).getRepayDate());
                        } else {
                            stagePlanBo.setBeforePlanRepaymentDate(DateUtil.addMonth(stagePlanBo.getRepaymentDate(),-1));
                        }
                    }
                    return stagePlanBo;
                })
                //脏数据过滤
                .filter(stagePlanBo -> stagePlanBo != null)
                .sorted(Comparator.comparingInt(StagePlanBo::getStageNo))
                .collect(Collectors.toList());

        //新增提前结清场景判断规则修改，如果本次提交还款日<最后一期的还款日，且金额等于本订单剩余待还总金额，则无论提交的分期中是否包含最后一期，也视为提前结清的场景。
        if(!repayOrderBo.isClearRepay() && repayRuleConfigGray.changeNewRuleGrayConfigConf(Constants.EARLY_SETTLE_FLAG,repayOrderVo.getUid(),repayWay)){
            int repayAmount = repayOrderVo.getStagePlanVos().stream().filter(item -> item.getRepayAmount() != null).mapToInt(StagePlanVo::getRepayAmount).sum();
            if(repayAmount > 0){
                //订单剩余未还金额
                int orderLeftAmount = stagePlanDomList.stream().filter(item -> item.getLeftAmount() != null).mapToInt(StagePlanDom::getLeftAmount).sum();
                if(repayAmount == orderLeftAmount){
                    repayOrderBo.setClearRepay(true);
                    if(DateUtil.differMinutes(DateUtil.getNowDate(),stagePlanDomList.stream().map(StagePlanDom::getRepayDate).max(Comparator.naturalOrder()).get()) > 0){
                        repayOrderBo.setEarlyClearRepay(true);
                    }
                }
            }
        }


        // 本次还款订单的生息日、最早还款分期号
        if (stagePlanBoList.size() > 0) {
            repayOrderBo.setFirstInterestDate(stagePlanBoList.get(0).getFirstInterestDate());
            repayOrderBo.setFirstStagePlanNo(stagePlanBoList.get(0).getStagePlanNo());
        }

        // 判断分期中是否有核销、出让中的状态
        repayOrderBo.setWriteOff(stagePlanBoList.stream()
                .filter(stagePlanBo -> Lists.newArrayList(StagePlanStatusEnum.WRITING_OFF.toString(), StagePlanStatusEnum.WRITE_OFF.toString(), StagePlanStatusEnum.SOLD.toString()).contains(stagePlanBo.getStatus()))
                .count() > 0);

        // 设置是否多期还款
        repayOrderBo.setMultiRepay(stagePlanBoList.size() > 1);

        // 设置是否单期还款
        repayOrderBo.setSingleRepay(stagePlanBoList.size() == 1);

        // 设置本次还款涉及的逾期分期笔数
        repayOrderBo.setExceedCnt(stagePlanBoList.stream()
                .filter(stagePlanBo -> !StagePlanStatus.PAY_OFF.name().equals(stagePlanBo.getStatus()))
                .filter(stagePlanBo -> DateUtil.daysBetween(stagePlanBo.getRepaymentDate(), DateUtil.getStartDateTimeOfDay(new Date())) > 0)
                .collect(Collectors.counting()));

        // 设置资产属性
        repayOrderBo.setAssetsAttribute(repayCommonService.getAssetsAttributeByAssetKey(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId()));

        // 设置渠道组
        repayOrderBo.setChannelGroup(StringUtils.defaultIfBlank(channelConfigClient.queryChannelGroup(repayOrderBo.getChannel(), repayOrderBo.getChannelGroup()), Constants.CHANNEL_DEFAULT_DIMENSION_VAL));

        // 设置对应还款场景的校验规则
        repayOrderBo.setRepayRule(repayCommonService.getRepayRuleByAssetKeyAndRepayWay(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId(), repayWay, repayOrderBo.getProductType(), repayOrderBo.getChannelGroup(), repayOrderBo.getAssetsAttribute(), repayOrderBo.getUid()));

        // 设置本次还款的分期信息明细
        repayOrderBo.setRepayPlanBoList(stagePlanBoList);

        // 设置该订单下所有分期信息
        repayOrderBo.setAllPlanBoList(buildAllPlanBo(stagePlanDomList));

        // 初始化本次还款的拒绝的分期信息
        repayOrderBo.setRefusedRepayPlanList(new ArrayList<>());

        return repayOrderBo;
    }

    private List<StagePlanBo> buildAllPlanBo(List<StagePlanDom> stagePlanDomList) {
         return stagePlanDomList.stream().map(stagePlanDom -> StagePlanBo.builder()
                 .stagePlanNo(stagePlanDom.getPlanNo())
                 .stageTotal(stagePlanDom.getTotalStage())
                 .stageNo(stagePlanDom.getCurrStage())
                 .lastStage(stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage()))
                 .repaymentDate(stagePlanDom.getRepayDate())
                 .firstInterestDate(stagePlanDom.getFirstInterestDate())
                 .status(stagePlanDom.getPlanStatus())
                 .build())
                 .sorted(Comparator.comparingInt(StagePlanBo::getStageNo))
                 .collect(Collectors.toList());
    }

    private StagePlanBo convert2StagePlanBo(RepayOrderVo repayOrderVo, RepayWay repayWay, RepayOrderBo repayOrderBo, cn.caijiajia.repayfront.common.vo.StagePlanVo stagePlanVo, StagePlanDom stagePlanDom) {
        return StagePlanBo.builder()
                .stagePlanNo(stagePlanDom.getPlanNo())
                .stageTotal(stagePlanDom.getTotalStage())
                .stageNo(stagePlanDom.getCurrStage())
                .lastStage(stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage()))
                .assetId(repayOrderVo.getAssetId())
                .assetBank(repayOrderBo.getAssetBank())

                .leftAmount(stagePlanVo.getLeftAmount())
                .leftPrincipalAfterRepay(stagePlanVo.getLeftPrincipalAfterRepay())
                .earlyPartRepay(calEarlyPartRepay(stagePlanDom,stagePlanVo.getRepayAmount()))
                .repayAmount(stagePlanVo.getRepayAmount())
                .principal(stagePlanVo.getPrincipal())
                .fee(stagePlanVo.getFee())
                .warrantyFee(stagePlanVo.getWarrantyFee())
                .warrantyFeeIn(stagePlanVo.getWarrantyFeeIn())
                .warrantyFeeOut(stagePlanVo.getWarrantyFeeOut())
                .earlySettleFee(stagePlanVo.getEarlySettleFee())
                .repaymentDate(stagePlanDom.getRepayDate())
                .firstInterestDate(stagePlanDom.getFirstInterestDate())
                .status(stagePlanDom.getPlanStatus())
                .repayWay(repayWay)
                .hasEarlyRepay(calHasEarlyRepay(stagePlanDom))
                .build();
    }

    /**
     * 计算是否已经提前还款的逻辑。
     * 如果当前日期在还款日期之后或当天,则返回false，表示已未提前还款
     * 如果当前日期在还款日期之前，且剩余还款金额与计划还款金额不相等,则返回true，表示已提前还款
     *
     * @param stagePlanDom 阶段计划对象，包含还款日期和相关金额信息。
     * @return 返回Boolean类型
     */
    private Boolean calHasEarlyRepay(StagePlanDom stagePlanDom) {
        // 判断当前日期是否在还款日期之后或当天.则不算提起还款
        if(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()).compareTo(stagePlanDom.getRepayDate()) >= 0){
            return false;
        }
        // 判断剩余还款金额是否与计划还款金额是否相等,不相等则代表提前还款了
        return !stagePlanDom.getAmount().equals(stagePlanDom.getLeftAmount());
    }

    private boolean calEarlyPartRepay(StagePlanDom stagePlanDom,Integer repayAmount) {
        if(DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()),stagePlanDom.getRepayDate()) > 0){
             return true;
        }
        if(repayAmount == null || repayAmount == 0){
            return false;
        }
        if(DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()),stagePlanDom.getRepayDate()) == 0 && !repayAmount.equals(stagePlanDom.getAmount())){
            return true;
        }
        return false;
    }

    /**
     * 订单待还信息查询
     *
     * @param uid            用户id
     * @param orderNos       订单号列表
     * @param allowLooseData 是否允许查询缓存
     * @return
     */
    private List<StagePlanDom> queryLendingStagePlanDoms(String uid, List<String> orderNos, Boolean allowLooseData) {
        List<StagePlanDom> stagePlanList = new ArrayList<>();
        StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                .uid(uid)
                .orderNoList(orderNos)
                .fetchPendingPlan(false)
                .allowLooseData(allowLooseData)
                .build();
        try {
            stagePlanList = tradeOrderFeignDelegator.queryStagePlan(stagePlanQueryReq);
        } catch (Exception e) {
            logger.warn(e, String.format("orderNo [ %s ] call trade-order error", stagePlanQueryReq.getOrderNoList()));
        }
        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            stagePlanList = stagePlanList.stream().filter(stagePlanDom -> stagePlanDom.getLeftAmount() > 0).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(stagePlanList)) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        return stagePlanList;
    }

    /**
     * 聚合多场景模式下验证结果
     * 1.分期只要在一个场景下被拒绝即被拒绝
     * 2.兜底兼容配置导致的跨期还款问题
     * 3.没有执行实际校验的分期默认拒绝
     * @param originRepayOrderVoList 原始订单数据
     * @param realityRepayOrderVoList 实际订单数据
     * @param result 多场景校验结果
     * @return 最终聚合结果
     */
    private RepayOrderGrayResp aggregationGrayResults(List<RepayOrderVo> originRepayOrderVoList, List<RepayOrderVo> realityRepayOrderVoList, RepayOrderGrayResp result) {
        RepayOrderGrayResp repayOrderGrayResp = new RepayOrderGrayResp();
        final GrayCheckModeConfig grayCheckModeConfig = configs.getGrayCheckModeConfig();
        if (grayCheckModeConfig.isPrintLog()) {
            log.debug("repayGray result is {}", JSON.toJSONString(result));
        }
        List<RefusedRepayPlanVo> toatlRefusedRepayPlanList = Lists.newArrayList();
        // 通过业务配置拒绝列表
        List<RefusedRepayPlanVo> refusedRepayPlanList = ObjectUtils.defaultIfNull(result.getRefusedRepayPlanVoList(), Lists.newArrayList());
        final Map<String, List<RefusedRepayPlanVo>> refusedRepayPlanMap = refusedRepayPlanList.stream().collect(Collectors.groupingBy(RefusedRepayPlanVo::getPlanNo));
        // 按模式实际未发起校验配置的默认拒绝分期
        final List<String> realityStagePlanList = realityRepayOrderVoList.stream()
                .map(RepayOrderVo::getStagePlanVos).flatMap(Collection::stream).map(StagePlanVo::getPlanNo).distinct().collect(Collectors.toList());
        // 按场景增加兜底校验结果
        originRepayOrderVoList.forEach(repayOrderVo -> {
            List<RefusedRepayPlanVo> orderRefusedRepayPlanVos = Lists.newArrayList();
            List<StagePlanVo> refusedRepayPlanNoList = Lists.newArrayList();
            List<StagePlanVo> passRepayPlanNoList = Lists.newArrayList();
            final List<StagePlanVo> stagePlanVos = repayOrderVo.getStagePlanVos();
            stagePlanVos.forEach(stagePlanVo -> {
                final String planNo = stagePlanVo.getPlanNo();
                // 加载业务配置拒绝列表
                if (refusedRepayPlanMap.containsKey(planNo) &&
                        CollectionUtils.isNotEmpty(refusedRepayPlanMap.get(planNo))) {
                    refusedRepayPlanNoList.add(stagePlanVo);
                    orderRefusedRepayPlanVos.addAll(refusedRepayPlanMap.get(planNo));
                } else if (!realityStagePlanList.contains(planNo)){
                    RefusedRepayPlanVo refusedRepayPlanVo = new RefusedRepayPlanVo();
                    refusedRepayPlanVo.setOrderNo(repayOrderVo.getOrderNo());
                    refusedRepayPlanVo.setAssetId(repayOrderVo.getAssetId());
                    refusedRepayPlanVo.setBank(repayOrderVo.getBank());
                    refusedRepayPlanVo.setPlanNo(planNo);
                    refusedRepayPlanVo.setCode(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getCode());
                    refusedRepayPlanVo.setMsg(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getMsg());
                    orderRefusedRepayPlanVos.add(refusedRepayPlanVo);
                 }else {
                    passRepayPlanNoList.add(stagePlanVo);
                }
                //
            });
            // 对通过的分期做兜底校验,不能跨期还款
            refusedRepayPlanNoList.stream().min(Comparator.comparing(StagePlanVo::getStageNo)).ifPresent(minRefusedRepayPlan -> {
                passRepayPlanNoList.forEach(repayPlan -> {
                    if (repayPlan.getStageNo().compareTo(minRefusedRepayPlan.getStageNo()) >= 0) {
                        RefusedRepayPlanVo refusedRepayPlanVo = new RefusedRepayPlanVo();
                        refusedRepayPlanVo.setOrderNo(repayOrderVo.getOrderNo());
                        refusedRepayPlanVo.setAssetId(repayOrderVo.getAssetId());
                        refusedRepayPlanVo.setBank(repayOrderVo.getBank());
                        refusedRepayPlanVo.setPlanNo(repayPlan.getPlanNo());
                        refusedRepayPlanVo.setCode(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getCode());
                        refusedRepayPlanVo.setMsg(ErrorResponseConstants.REPAYMENT_NUN_ORDER.getMsg());
                        orderRefusedRepayPlanVos.add(refusedRepayPlanVo);
                        // 针对不同场景,但需要兜底处理,可能是配置问题,需要暴露给业务处理
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("uid", repayOrderVo.getUid());
                        jsonObject.put("orderNo", repayOrderVo.getOrderNo());
                        jsonObject.put("planNo", repayPlan.getPlanNo());
                        jsonObject.put("date", new Date());
                        jsonObject.put("bizKey", Constants.METRIC_REPAY_GRAY_CHECK_RESULT_STAGE_ORDER_ERROR);
                        jsonObject.put("desc", "repayGrayModeCheck param error");
                        jsonObject.put("caller", ParameterThreadLocal.getRequester());
                        jsonObject.put("requestId", ParameterThreadLocal.getRequestId());
                        MetricsLogger.logJson(Constants.METRIC_REPAY_GRAY_CHECK_RESULT_STAGE_ORDER_ERROR, jsonObject);
                    }
                });
            });
            toatlRefusedRepayPlanList.addAll(orderRefusedRepayPlanVos.stream().sorted(Comparator.comparing(RefusedRepayPlanVo::getPlanNo)).collect(Collectors.toList()));
        });
        repayOrderGrayResp.setRefusedRepayPlanVoList(toatlRefusedRepayPlanList);
        return repayOrderGrayResp;
    }

}
