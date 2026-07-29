package cn.caijiajia.lendengine.service.impl.lendview;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.preloan.PreLoanStatus;
import cn.caijiajia.lendengine.common.req.EquityOrderInfoReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.EquityOrderInfoResp;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.domain.*;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.impl.lendapply.TidbLendApplyService;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.utils.LendApplyStatusUtils;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendview.ILendViewService;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author handian
 * @Date 2021/12/6 13:58
 * @Description:
 */
@Service
@Slf4j
public class LendViewServiceImpl implements ILendViewService {


    @Resource
    private TLendApplyMapper lendApplyMapper;

    @Autowired
    private LightAssetProxyService lightAssetProxyService;

    @Autowired
    private IExtendService iExtendService;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private LoanCoreTrialService loanCoreTrialService;

    @Autowired
    protected ProductConfigProvider productConfigProvider;

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private TidbLendApplyService tidbLendApplyService;

    @Autowired
    private Configs configs;

    @Autowired
    private PendingLendRequestMapper pendingLendRequestMapper;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private HeavyTrialV2Resolver heavyTrialV2Resolver;


    //借款费终态状态集
    private static final List<String> processingStatus = LendApplyStatus.getNonFinalStatuses();

    //预借款非终态状态集
    private static final List<String> pendingProcessingStatus = Arrays.asList(PreLoanStatus.PROCESSING.name(), PreLoanStatus.INIT.name());

    /**
     * 查询订单信息
     *
     * @param queryOrderInfoReq 查询参数
     * @return 订单信息
     */

    @Override
    public QueryOrderInfoResp queryOrderInfo(QueryOrderInfoReq queryOrderInfoReq) {
        List<TLendApply> tLendApplies = tidbLendApplyService.queryLendApply(buildQueryExample(queryOrderInfoReq)
                , queryOrderInfoReq.isColdBackupQuery());
        if (CollectionUtils.isEmpty(tLendApplies)) {
            return null;
        }
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(tLendApplies.size());

        //查询订单数据
        QueryOrderInfoResp infoResp = commonQueryOrderInfo(tLendApplies, orderInfoBos, queryOrderInfoReq);
        // 判断是否需要查询扩展字段（借款所在地或曝光权益信息，如果需要查询，则赋值对应字段）
        if (queryOrderInfoReq.isOnlyQueryLendLocation() || queryOrderInfoReq.isQueryExposeEquity()) {
            buildOrderWithExtensionFields(tLendApplies, orderInfoBos, queryOrderInfoReq);
        }
        return infoResp;
    }


    //将通用查询逻辑抽出独立函数
    private QueryOrderInfoResp commonQueryOrderInfo(List<TLendApply> tLendApplies, List<OrderInfoBo> orderInfoBos, QueryOrderInfoReq queryOrderInfoReq) {
        lightAssetProxyService.handleForLentStatus(tLendApplies);
        QueryOrderInfoResp resp = QueryOrderInfoResp.builder().orderInfoBos(orderInfoBos).build();
        for (TLendApply tLendApply : tLendApplies) {
            //去除极限贷订单
            if (tLendApply.getOrderNo().startsWith("JX")) {
                continue;
            }
            Map<String, Object> extContent = null;
            LendRecord lendRecord = null;
            if (Boolean.TRUE.equals(queryOrderInfoReq.getFetchFundTag())) {
                // 获取资方信息
                extContent = getExtContent(tLendApply);
                String lendRecordBizSerial = (String) extContent.get(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL);
                if (StringUtils.isNotBlank(lendRecordBizSerial)) {
                    lendRecord = lendRecordService.getByBizSerial(lendRecordBizSerial, false);
                }
            }

            if (extContent == null && BizTypeTagCode.hasReduceLend(tLendApply.getBizTypeTag())) {
                // 降额通过借款查询降额前借款金额
                extContent = getExtContent(tLendApply);
            }
            //兼容其他场景 订单状态同步
            if (!queryOrderInfoReq.isNoSyncLightOrderStatus()) {
                syncLightOrderStatus(tLendApply);
            }
            orderInfoBos.add(convertToResp(tLendApply, extContent, lendRecord));
        }
        return resp;
    }

    @Override
    public EquityOrderInfoResp queryEquityOrderInfo(EquityOrderInfoReq equityOrderInfoReq) {

        // 查询用户hold单中的订单
        TLendApply lendApply = queryEquityHoldOrder(equityOrderInfoReq.getUid());
        if (Objects.isNull(lendApply)) {
            return null;
        }

        // 根据hold单订单调用试算
        LeLoanTrialResp resp = equityOrderTrial(lendApply);
        if (Objects.isNull(resp)) {
            return null;
        }

        // 组装hold单订单信息返回
        return buildEquityOrderResp(lendApply, resp);
    }

    /**
     * 组装hold单订单信息返回
     *
     * @param lendApply 借款订单申请信息
     * @param resp      权益hold单订单试算返回
     * @return hold单订单信息
     */
    private EquityOrderInfoResp buildEquityOrderResp(TLendApply lendApply, LeLoanTrialResp resp) {
        String repayMethod = StringUtils.isNotBlank(lendApply.getBizTypeTag()) && lendApply.getBizTypeTag().contains(RepaymentEnum.ANY_REPAY.name()) ? RepaymentEnum.ANY_REPAY.name() : RepaymentEnum.PLAN_REPAY.name();

        // 获取首期还款计划
        EquityOrderInfoResp.RepayPlan repayPlan = null;
        if (CollectionUtils.isNotEmpty(resp.getTrialStagePlanForTrialRespList())) {
            List<TrialStagePlanForTrialResp> sortedTrialStagePlans = resp.getTrialStagePlanForTrialRespList().stream().sorted(Comparator.comparing(TrialStagePlanForTrialResp::getStageNo)).toList();
            TrialStagePlanForTrialResp firstTrialStagePlan = sortedTrialStagePlans.get(0);
            repayPlan = EquityOrderInfoResp.RepayPlan.builder()
                    .firstRepayAmt(firstTrialStagePlan.getTotalAmount())
                    .firstRepayDate(firstTrialStagePlan.getRepaymentDate())
                    .build();
        }
        return EquityOrderInfoResp.builder()
                .bizSerial(lendApply.getBizSerial())
                .lendAmount(lendApply.getLendAmount())
                .stage(Integer.valueOf(lendApply.getStage()))
                .lendCardId(lendApply.getLendCardId())
                .lendFeeRate(lendApply.getLendFeeRate())
                .customerIrr(lendApply.getCustomerIrr())
                .assetId(lendApply.getAssetProductId())
                .assetBank(lendApply.getAssetBank())
                .repayMethod(repayMethod)
                .repayPlan(repayPlan)
                .accountType(lendApply.getAccountType())
                .build();
    }

    /**
     * 权益订单试算，获取试算信息
     *
     * @param lendApply 借款申请订单信息
     * @return 试算信息
     */
    private LeLoanTrialResp equityOrderTrial(TLendApply lendApply) {

        // 获取当前订单提交快照信息
        LendRecord lendRecord = lendRecordService.getByBizSerial(lendApply.getBizSerial(), true);
        if (Objects.isNull(lendRecord) || StringUtils.isBlank(lendRecord.getLendSnapshot())) {
            return null;
        }
        LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);

        // 构建借款试算请求参数
        cn.caijiajia.lendengine.bo.Coupon leCoupon = null;
        try {
            leCoupon = safetyRpc.getCoupon(lendApply.getCouponId());
        } catch (Exception e) {
            // 优惠券不可用时会进此异常，按照未传优惠券处理
            LELog.warn(log, null, () -> "优惠券不可用：" + lendApply.getCouponId());
        }
        String productCd = lendApplyBo.getAccount().getProductCd();
        LeLoanTrialReq loanTrialReq = new LeLoanTrialReq();
        loanTrialReq.setUid(lendApply.getUid());
        loanTrialReq.setBizSerial(lendApply.getBizSerial());
        loanTrialReq.setTotalStage(Integer.valueOf(lendApply.getStage()));
        loanTrialReq.setPrincipal(lendApply.getLendAmount());
        loanTrialReq.setAccountType(productConfigProvider.safetyAccountType(productCd));
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(lendApply.getApplyTime());
        loanTrialReq.setAnnualFeeRate(LEUtils.safetyDivide100(String.valueOf(lendApply.getCustomerIrr())).toString());
        loanTrialReq.setCoupon(leCoupon);
        loanTrialReq.setBank(lendApply.getAssetBank());
        loanTrialReq.setAssetId(lendApply.getAssetProductId());
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        loanTrialReq.setFlowScene(LoanServiceMapLeSceneEnum.HEAVY_TRIAL.getCode());

        return loanCoreTrialService.trial(loanTrialReq);
    }


    /**
     * 查询用户权益hold单订单
     *
     * @param uid 用户id
     * @return 用户权益hold单订单信息
     */
    private TLendApply queryEquityHoldOrder(String uid) {
        TLendApplyExample example = new TLendApplyExample();
        example.createCriteria().andUidEqualTo(uid)
                .andApplyStatusEqualTo(LendApplyStatus.equityHold.name());
        List<TLendApply> lendApplies = lendApplyMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(lendApplies)) {
            return lendApplies.get(0);
        }
        return null;
    }

    /**
     * 为订单信息列表补充扩展字段（借款位置、曝光权益等）
     *
     * @param tLendApplies      借款申请列表
     * @param orderInfoBos      订单信息列表（需要被补充扩展字段）
     * @param queryOrderInfoReq 查询参数
     */
    public void buildOrderWithExtensionFields(List<TLendApply> tLendApplies,
                                              List<OrderInfoBo> orderInfoBos,
                                              QueryOrderInfoReq queryOrderInfoReq) {
        // 如果订单信息列表为空，直接返回
        if (CollectionUtils.isEmpty(orderInfoBos)) {
            return;
        }

        // 收集所有需要查询的扩展编号
        List<String> extNos = tLendApplies.stream()
                .map(TLendApply::getExtNo)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 批量查询扩展字段信息
        List<TExtension> tExtensions = iExtendService.getTextension(extNos);
        if (CollectionUtils.isEmpty(tExtensions)) {
            return;
        }

        // 根据扩展编号构建Map，便于快速查找
        Map<String, TExtension> tExtensionMap = tExtensions.stream()
                .collect(Collectors.toMap(TExtension::getExtNo, t -> t, (existing, replacement) -> existing));

        // 构建订单号到TLendApply的映射，便于关联
        Map<String, TLendApply> lendApplyMap = tLendApplies.stream()
                .collect(Collectors.toMap(TLendApply::getOrderNo, t -> t, (existing, replacement) -> existing));

        // 遍历已有的订单信息，补充扩展字段
        for (OrderInfoBo orderInfoBo : orderInfoBos) {
            TLendApply tLendApply = lendApplyMap.get(orderInfoBo.getOrderNo());
            if (tLendApply == null || tLendApply.getExtNo() == null) {
                continue;
            }

            TExtension tExtension = tExtensionMap.get(tLendApply.getExtNo());
            if (tExtension == null || StringUtils.isEmpty(tExtension.getContent())) {
                LELog.warn(log, null, () -> "扩展字段为空，orderNo: " + orderInfoBo.getOrderNo() + ", extNo: " + tLendApply.getExtNo());
                continue;
            }

            // 解析扩展信息内容为JSON对象
            JSONObject jsonObject = null;
            try {
                jsonObject = JSON.parseObject(tExtension.getContent());
            } catch (Exception e) {
                LELog.warn(log, e, () -> "扩展字段JSON解析失败，orderNo: " + orderInfoBo.getOrderNo());
                continue;
            }

            if (jsonObject == null) {
                LELog.warn(log, null, () -> "扩展字段JSON解析为null，orderNo: " + orderInfoBo.getOrderNo());
                continue;
            }

            // 根据查询参数补充对应的扩展字段
            fillExtensionFields(orderInfoBo, jsonObject, queryOrderInfoReq);
        }
    }

    /**
     * 根据查询参数为订单信息对象填充扩展字段
     *
     * @param orderInfoBo       订单信息对象（待填充）
     * @param jsonObject        扩展信息JSON对象
     * @param queryOrderInfoReq 查询参数
     */
    private void fillExtensionFields(OrderInfoBo orderInfoBo,
                                      JSONObject jsonObject,
                                      QueryOrderInfoReq queryOrderInfoReq) {
        // 填充借款位置信息
        if (queryOrderInfoReq.isOnlyQueryLendLocation()) {
            String lendLocationLabel = LendExtFieldEnum.LEND_LOCATION_LABEL.getKey();
            if (jsonObject.containsKey(lendLocationLabel)) {
                orderInfoBo.setLendLocation(jsonObject.getString(lendLocationLabel));
            }
        }

        // 填充曝光权益信息
        if (queryOrderInfoReq.isQueryExposeEquity()) {
            String exposeEquityProductClass = jsonObject.getString(LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey());
            String exposeEquityToken = jsonObject.getString(LendExtFieldEnum.EXPOSE_EQUITY_TOKEN.getKey());
            orderInfoBo.setExposeEquityProductClass(exposeEquityProductClass);
            orderInfoBo.setExposeEquityToken(exposeEquityToken);
            BigDecimal equityCustomerRate = new BigDecimal(loanCorePricingProxyService.safetyFetchEquityFeeRate(orderInfoBo.getUid(),
                    orderInfoBo.getLendSource(), orderInfoBo.getAssetBank(), orderInfoBo.getAssetProductId()));
            orderInfoBo.setEquityCustomerRate(heavyTrialV2Resolver.calIRRPreposition(equityCustomerRate));
        }
    }

    /**
     * 借款订单状态校验(包含借款、预借款)
     *
     * @param uid 用户uid
     * @return 借款订单校验结果
     */
    @Override
    public OrderStatusCheckResp closeOrderStatusCheck(String uid) {
        //1.查询借款非终态订单
        List<TLendApply> tLendApplies = searchNotFinishedLendApply(uid);

        //2.查询预借款非终态流水
        List<PendingLendRequest> preLoanInfoList = searchNotFinishedPendingLend(uid);

        //3.校验结果
        List<OrderStatusCheckResp.OrderInfo> unfinishedOrders = new ArrayList<>();
        boolean canClose = checkCanClose(preLoanInfoList, tLendApplies, unfinishedOrders);

        return OrderStatusCheckResp.builder().canClose(canClose).unfinishedOrders(unfinishedOrders).build();
    }

    /**
     * 校验是否可注销
     * 存在非终态借款申请或预借款流水则不可注销,二者均不存在则可注销
     *
     * @param preLoanInfoList 预借款流水列表
     * @param tLendApplies     借款申请列表
     * @param orderInfos       订单信息列表
     */
    private boolean checkCanClose(List<PendingLendRequest> preLoanInfoList, List<TLendApply> tLendApplies, List<OrderStatusCheckResp.OrderInfo> orderInfos) {
        if(CollectionUtils.isEmpty(preLoanInfoList) && CollectionUtils.isEmpty(tLendApplies)){
            return true;
        }
        // 去重,去除预借款流水中订单号在借款申请中存在的记录
        if (CollectionUtils.isNotEmpty(preLoanInfoList) && CollectionUtils.isNotEmpty(tLendApplies)) {
            Set<String> lendApplyOrderNos = tLendApplies.stream()
                    .map(TLendApply::getOrderNo)
                    .collect(Collectors.toSet());
            preLoanInfoList.removeIf(preLoan -> lendApplyOrderNos.contains(preLoan.getOrderNo()));
        }
        //组装非终态预借款流水信息
        for (PendingLendRequest preLoanInfo : preLoanInfoList) {
            OrderStatusCheckResp.OrderInfo orderInfo = OrderStatusCheckResp.OrderInfo.builder()
                    .orderNo(preLoanInfo.getLendToken())
                    .assetId(preLoanInfo.getAssetId())
                    .lendAmount(Long.valueOf(preLoanInfo.getRequestedPrincipal()))
                    .refuseReason(preLoanInfo.getStatus())
                    .build();
            orderInfos.add(orderInfo);
        }
        //组装非终态预借款申请信息
        for (TLendApply tLendApply : tLendApplies) {
            OrderStatusCheckResp.OrderInfo orderInfo = OrderStatusCheckResp.OrderInfo.builder()
                    .orderNo(tLendApply.getOrderNo())
                    .assetId(tLendApply.getAssetProductId())
                    .lendAmount(Long.valueOf(tLendApply.getLendAmount()))
                    .refuseReason(tLendApply.getApplyStatus())
                    .build();
            orderInfos.add(orderInfo);
        }
        return false;
    }

    /**
     * 查询非终态预借款流水
     *
     * @param uid 用户uid
     * @return 非终态预借款流水
     */
    private List<PendingLendRequest> searchNotFinishedPendingLend(String uid) {
        PendingLendRequestExample example = new PendingLendRequestExample();
        example.createCriteria().andUidEqualTo(uid).andStatusIn(pendingProcessingStatus);
        return pendingLendRequestMapper.selectByExample(example);
    }

    /**
     * 查询非终态借款申请
     *
     * @param uid 用户uid
     * @return 非终态借款申请订单
     */
    private List<TLendApply> searchNotFinishedLendApply(String uid) {
        //查询非终态借款订单
        TLendApplyExample example = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = example.createCriteria();
        criteria.andUidEqualTo(uid);
        criteria.andApplyStatusIn(processingStatus);
        return lendApplyMapper.selectByExample(example);
    }

    private Map<String, Object> getExtContent(TLendApply tLendApply) {
        String content = iExtendService.getContent(tLendApply.getExtNo());
        if (content != null) {
            return JSON.parseObject(content, Map.class);
        }
        return new HashMap<>(0);
    }

    private TLendApplyExample buildQueryExample(QueryOrderInfoReq queryOrderInfoReq) {

        TLendApplyExample example = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotEmpty(queryOrderInfoReq.getUid())) {
            criteria.andUidEqualTo(queryOrderInfoReq.getUid());
        }
        if (CollectionUtils.isNotEmpty(queryOrderInfoReq.getOrderNos())) {
            criteria.andOrderNoIn(queryOrderInfoReq.getOrderNos());
        }
        if (CollectionUtils.isNotEmpty(queryOrderInfoReq.getBizSerial())) {
            criteria.andBizSerialIn(queryOrderInfoReq.getBizSerial());
        }
        if (CollectionUtils.isNotEmpty(queryOrderInfoReq.getBizType())) {
            criteria.andBizTypeIn(queryOrderInfoReq.getBizType());
        }
        criteria.andApplyStatusIn(LendApplyStatusUtils.convertStatus(queryOrderInfoReq.getLendStatues()));

        //默认不查询还享花数据,但是如果是by订单查，忽略accountType
        if(BooleanUtils.isTrue(queryOrderInfoReq.isByOrderNo())){
            return example;
        }
        if (CollectionUtils.isNotEmpty(queryOrderInfoReq.getAccountTypes())) {
            criteria.andAccountTypeIn(queryOrderInfoReq.getAccountTypes());
        } else {
            criteria.andAccountTypeNotIn(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY.name(), BusinessTypeEnum.FUN_PAY.name()));
        }
        return example;
    }

    /**
     * 轻资产订单状态同步
     *
     * @param tLendApply 订单
     */
    private void syncLightOrderStatus(TLendApply tLendApply) {
        if (LightUtils.accountTypes.contains(tLendApply.getAccountType())) {
            if (LendApplyStatus.isLent(tLendApply.getApplyStatus())) {
                lightAssetProxyService.lightOrderStatusSync(tLendApply);
            }
        }
    }

    /**
     * 转换为订单bo信息
     *
     * @param lendApply  订单
     * @param extContent 扩展信息
     * @param lendRecord 借据信息
     * @return 订单bo信息
     */
    private OrderInfoBo convertToResp(TLendApply lendApply, Map<String, Object> extContent, LendRecord lendRecord) {
        return OrderInfoBo.builder()
                .uid(lendApply.getUid())
                .orderNo(lendApply.getOrderNo())
                .bizSerial(lendApply.getBizSerial())
                .lendStatus(LendApplyStatusUtils.convertToLoanStatus(lendApply.getApplyStatus()))
                .applyStatus(lendApply.getApplyStatus())
                .accountType(lendApply.getAccountType())
                .bizType(lendApply.getBizType())
                .stage(lendApply.getStage().intValue())
                .lendAmount(lendApply.getLendAmount())
                .assetBank(lendApply.getAssetBank())
                .assetProductId(lendApply.getAssetProductId())
                .lendCardId(lendApply.getLendCardId())
                .lendSource(lendApply.getSource())
                .createdAt(lendApply.getCreatedAt())
                .cusOrderNo(lendApply.getCusOrderNo())
                .applyTime(lendApply.getApplyTime())
                .lendType(lendApply.getLendType())
                .parentBizSerial(lendApply.getParentBizSerial())
                .reduceLend(BizTypeTagCode.hasReduceLend(lendApply.getBizTypeTag()))
                .usedEquity(BizTypeTagCode.hasUsedEquity(lendApply.getBizTypeTag()))
                .applyPrincipal(Optional.ofNullable(MapUtils.getInteger(extContent, "applyPrincipal")).orElse(lendApply.getLendAmount()))
                .fundTag(lendRecord != null ? lendRecord.getFundTag() : null)
                .lendPurpose(lendApply.getLendPurpose())
                .customerIrr(lendApply.getCustomerIrr())
                .lendFeeRate(lendApply.getLendFeeRate())
                .lendPurposeMapping(convertLendPurpose(lendApply.getLendPurpose()))
                .build();
    }

    /**
     * 订单用途转换中文
     *
     * @param lendPurpose 借款用途
     * @return 借款用途中文
     */
    public String convertLendPurpose(String lendPurpose) {
        //判断是否为空  为空直接返回
        if (StringUtils.isBlank(lendPurpose)) {
            return lendPurpose;
        }
        //判断是否1-9  如果1-9枚举则映射中文
        List<LendPurpose> lendPurposes = configs.getCashLoanProposes();
        for (LendPurpose purpose : lendPurposes) {
            if (purpose.getKey().equals(lendPurpose)) {
                return purpose.getLabel();
            }
        }
        //如果不在枚举内 则可能是特殊资方 特殊资方直接返回借款用途值
        return lendPurpose;
    }

}
