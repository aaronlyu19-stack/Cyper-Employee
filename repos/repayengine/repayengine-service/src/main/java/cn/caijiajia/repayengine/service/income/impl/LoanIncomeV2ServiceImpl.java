package cn.caijiajia.repayengine.service.income.impl;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialByDeduct;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.loan.proxy.LoanRepayFeignClientProxy;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillHandler;
import cn.caijiajia.repayengine.service.income.LoanIncomeV2Service;
import cn.caijiajia.repayengine.service.income.util.IncomeTrialReqV2Builder;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.service.RepayFeeCalculatorTrialService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("loanIncomeV2Service")
public class LoanIncomeV2ServiceImpl implements LoanIncomeV2Service {

    private static List<ComponentsEnum> normalDeductComponentList = new ArrayList<>();
    private static List<ComponentsEnum> principalComponentList = new ArrayList<>();

    static {
        normalDeductComponentList.add(ComponentsEnum.PRINCIPAL);
        normalDeductComponentList.add(ComponentsEnum.FEE);
        normalDeductComponentList.add(ComponentsEnum.EARLY_SETTLE_FEE);
        normalDeductComponentList.add(ComponentsEnum.WARRANTY_FEE);
        normalDeductComponentList.add(ComponentsEnum.INTEREST);
        normalDeductComponentList.add(ComponentsEnum.LATE_FEE);
        normalDeductComponentList.add(ComponentsEnum.COMPOUND_INTEREST);
        principalComponentList.add(ComponentsEnum.PRINCIPAL);
        principalComponentList.add(ComponentsEnum.FEE);
    }

    @Autowired
    private LoanClient loanClient;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private RepaymentBillHandler repaymentBillHandler;
    @Autowired
    private LoanRepayFeignClientProxy loanRepayFeignClientProxy;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;
    @Autowired
    private ProductMappingService productMappingService;
    @Autowired
    private RepayFeeCalculatorTrialService repayFeeCalculatorTrialService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    /**
     * 构建 feecalculator 入账试算v2.0 请求参数
     *
     * @param repayContext   - 本次还款请求相关信息
     * @param deductBillList - 本次入账扣款单列表
     * @param discountCoupon - 本次入账优惠券，如有，没有传null
     * @return 入账试算结果
     */
    @Override
    public IncomeTrialReqV2 buildIncomeTrialReqV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, DiscountCoupon discountCoupon){
        IncomeTrialReqV2 incomeTrialReq = buildIncomeTrialReq(repayContext);
        incomeTrialReq.setCoupon(discountCoupon);
        incomeTrialReq.setIncomeTrialByDeducts(buildIncomeDeductList(deductBillList));
        return incomeTrialReq;
    }


    @Override
    public IncomeTrialRespV2 incomeTrialV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, DiscountCoupon discountCoupon) {
        IncomeTrialReqV2 incomeTrialReq = buildIncomeTrialReq(repayContext);
        incomeTrialReq.setCoupon(discountCoupon);
        incomeTrialReq.setIncomeTrialByDeducts(buildIncomeDeductList(deductBillList));
        return feecalculatorClient.incomeTrialV2(incomeTrialReq);
    }


    /**
     * 构建 loan 还款入账基于入账试算新接口v2.0 请求参数
     *
     * @param repayContext    - 本次还款请求相关信息
     * @param deductBillList  - 本次入账扣款单列表
     * @param incomeTrialResp -feecalculator 入账试算结果
     * @param discountCoupon  -本次入账优惠券，如有，没有传null
     * @return 还款入账结果
     */
    @Override
    public RepayIncomeReq buildRepayIncomeReqV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, IncomeTrialRespV2 incomeTrialResp, CouponDeductVo discountCoupon,Map<String, BaseDeductBill> deductBillMap){
        List<RepayIncomeBo> repayIncomeList = Lists.newArrayList();
        incomeTrialResp.getIncomeDetailByDeducts().stream().forEach(incomeDetailItem -> {
            RepayIncomeBo repayIncomeBo = RepayIncomeBo
                    .builder()
                    .incomeSerial(incomeDetailItem.getIncomeSerial())
                    .couponDownAmount(incomeDetailItem.getCouponUseAmount())
                    .build();

            List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
            incomeDetailItem.getIncomeOrderTrials().stream().forEach(item -> {
                IncomeOrderTrial incomeOrderTrial = new IncomeOrderTrial();
                BeanUtils.copyProperties(item, incomeOrderTrial);
                incomeOrderTrial.setIncomePlanTrial(ConvertUtils.convertByMapper(item.getIncomePlanTrial(), IncomePlanTrial.class, modelMapper));
                incomeOrderTrialList.add(incomeOrderTrial);
            });
            repayIncomeBo.setIncomeOrderTrials(incomeOrderTrialList);

            BaseDeductBill deductBill = deductBillMap.get(incomeDetailItem.getBizSerial());
            repayIncomeBo.setAmount(deductBill.getRealDeductAmount());
            repayIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType()) ? deductBill.getDeductBillExtInfo().getWeChatSubAppPayChannel() : deductBill.getDeductBillExtInfo().getRepayChannel());
            repayIncomeBo.setExtRepayType(MapUtils.getString(repayContext.getBo().getExtInfoMap(), CommonConst.EXT_REPAY_TYPE));
            repayIncomeList.add(repayIncomeBo);
            //更新本次入账的 Coupon 金额
            if (discountCoupon != null) {
                discountCoupon.setUseValue(IntegerUtil.add(discountCoupon.getUseValue(), incomeDetailItem.getCouponUseAmount()));
            }
        });

        Coupon coupon = null;
        if (ObjectUtils.anyNotNull(discountCoupon)) {
            coupon = new Coupon();
            BeanUtils.copyProperties(discountCoupon, coupon);
            coupon.setCouponTypeEnum(discountCoupon.getCouponTypeEnum());
            coupon.setValue(discountCoupon.getUseValue());
        }

        RepayIncomeReq repayIncomeReq = RepayIncomeReq.builder()
                .uid(repayContext.getUid())
                .ignoreLimit(true)
                .lockSerial(repayContext.getBo().getRepayApplyNo())
                .repayDate(incomeTrialResp.getRepayDate())
                .coupon(coupon)
                .repayIncomeBos(repayIncomeList)
                .totalAmount(deductBillMap.values().stream().mapToInt(BaseDeductBill::getRealDeductAmount).sum())
                .build();
        return repayIncomeReq;
    }

    @Override
    public RepayIncomeResp repayIncomeV2(RepayApplyContext repayContext, List<BaseDeductBill> deductBillList, IncomeTrialRespV2 incomeTrialResp, CouponDeductVo discountCoupon) {
        Map<String, BaseDeductBill> deductBillMap = deductBillList.stream().collect(Collectors.toMap(BaseDeductBill::getIncomeSerialNo, Function.identity()));
        List<RepayIncomeBo> repayIncomeList = Lists.newArrayList();
        incomeTrialResp.getIncomeDetailByDeducts().stream().forEach(incomeDetailItem -> {
            RepayIncomeBo repayIncomeBo = RepayIncomeBo
                    .builder()
                    .incomeSerial(incomeDetailItem.getIncomeSerial())
                    .couponDownAmount(incomeDetailItem.getCouponUseAmount())
                    .build();

            List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
            incomeDetailItem.getIncomeOrderTrials().stream().forEach(item -> {
                IncomeOrderTrial incomeOrderTrial = new IncomeOrderTrial();
                BeanUtils.copyProperties(item, incomeOrderTrial);
                incomeOrderTrial.setIncomePlanTrial(ConvertUtils.convertByMapper(item.getIncomePlanTrial(), IncomePlanTrial.class, modelMapper));
                incomeOrderTrialList.add(incomeOrderTrial);
            });
            repayIncomeBo.setIncomeOrderTrials(incomeOrderTrialList);

            BaseDeductBill deductBill = deductBillMap.get(incomeDetailItem.getBizSerial());
            repayIncomeBo.setAmount(deductBill.getRealDeductAmount());
            repayIncomeBo.setChannel(PayType.isWechatPay(deductBill.getPayType()) ? deductBill.getDeductBillExtInfo().getWeChatSubAppPayChannel() : deductBill.getDeductBillExtInfo().getRepayChannel());
            repayIncomeList.add(repayIncomeBo);
            //更新本次入账的 Coupon 金额
            if (discountCoupon != null) {
                discountCoupon.setUseValue(IntegerUtil.add(discountCoupon.getUseValue(), incomeDetailItem.getCouponUseAmount()));
            }
        });

        Coupon coupon = null;
        if (ObjectUtils.anyNotNull(discountCoupon)) {
            coupon = new Coupon();
            BeanUtils.copyProperties(discountCoupon, coupon);
            coupon.setCouponTypeEnum(discountCoupon.getCouponTypeEnum());
            coupon.setValue(discountCoupon.getUseValue());
        }

        RepayIncomeReq repayIncomeReq = RepayIncomeReq.builder()
                .uid(repayContext.getUid())
                .ignoreLimit(true)
                .lockSerial(repayContext.getBo().getRepayApplyNo())
                .repayDate(incomeTrialResp.getRepayDate())
                .coupon(coupon)
                .repayIncomeBos(repayIncomeList)
                .totalAmount(deductBillMap.values().stream().mapToInt(BaseDeductBill::getRealDeductAmount).sum())
                .build();
        RepayIncomeResp response = loanRepayFeignClientProxy.repayIncome(repayIncomeReq);
        return response;
    }


    /**
     * 构建入账试算请求对象
     *
     * @param repayContext
     * @return
     */
    private IncomeTrialReqV2 buildIncomeTrialReq(RepayApplyContext repayContext) {
        IncomeTrialReqV2 request = new IncomeTrialReqV2();
        //还款流水号
        request.setRepaySerial(repayContext.getBo().getRepayApplyNo());

        //还款申请日期
        request.setRepayDate(DateUtil.toDate(repayContext.getBo().getRepayApplyDate()));

        //是否账期制
        request.setIsBill(RepayCategory.BILL.equals(repayContext.getBo().getRepayCategory()));

        //还款订单明细
        request.setRepayStageOrders(buildRepayTrialOrders(repayContext));

        //入账试算计算方式
        request.setIncomeTypeEnum(calcIncomeTypeEnum(request));
        return request;
    }

    private IncomeTypeEnum calcIncomeTypeEnum(IncomeTrialReqV2 request) {
        if (CollectionUtils.isEmpty(request.getRepayStageOrders())) {
            return IncomeTypeEnum.CALCULATE_SELF;
        }
        for (RepayTrialOrderV2 repayStageOrder : request.getRepayStageOrders()) {
            if (CollectionUtils.isNotEmpty(repayStageOrder.getBankStagePlans())) {
                return IncomeTypeEnum.SYNC_WITH_BANK;
            }
        }
        return IncomeTypeEnum.CALCULATE_SELF;
    }

    /**
     * 构造还款入账试算订单列表（订单维度）
     *
     * @param repayContext
     * @return
     */
    private List<RepayTrialOrderV2> buildRepayTrialOrders(RepayApplyContext repayContext) {
        //还款入账试算订单列表
        List<RepayTrialOrderV2> repayStageOrderList = Lists.newArrayList();

        //更新分期信息，获取当前的最新分期信息
        repayContext.getBo().setStagePlanItemList(refreshStagePlans(repayContext.getUid(), repayContext.getBo().getStagePlanItemList()));

        //分期按照订单号分组归类
        Map<String, List<StagePlanItem>> stagePlanGroupedMap = repaymentBillHandler.classifyByStageOrder(repayContext.getBo().getStagePlanItemList());

        HashMap<String, RepayTrialConfigsV2> repayTrialConfigs=repayFeeCalculatorTrialService.refreshRepayTrialConfigs(repayContext);
        stagePlanGroupedMap.keySet()
                .stream()
                .forEach(stageOrderNo -> {
                    RepayTrialOrderV2 repayTrialOrderV2=buildRepayTrialOrder(repayContext,stagePlanGroupedMap,stageOrderNo);
                    repayTrialOrderV2.setRepayTrialConfig(repayTrialConfigs.get(repayTrialOrderV2.getOrderNo()));
                    repayStageOrderList.add(repayTrialOrderV2);
                });
        return repayStageOrderList;
    }

    public List<StagePlanItem> refreshStagePlans(String uid, List<StagePlanItem> stagePlanItems) {
        //更新订单信息
        List<String> stageOrderNoList = stagePlanItems.stream().map(StagePlanItem::getStageOrderNo).collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(
                uid, null, stageOrderNoList,
                Lists.newArrayList(StageOrderStatus.THIRD_PAYING.name(), StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));

        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND);
        }

        Map<String, StagePlanItem> stagePlanItemMap = new HashMap<>();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().stream().
                    forEach(stagePlanItem -> stagePlanItemMap.put(stagePlanItem.getStagePlanNo(), buildStagePlanDetail(stagePlanItem)));
        });

        //更新 stagePlanItems
        stagePlanItems.forEach(stagePlanItem -> {
            //  避免覆盖，不要直接拷贝
            //  BeanUtils.copyProperties(stagePlanItemMap.get(stagePlanItem.getStagePlanNo()), stagePlanItem);
            StagePlanItem srcStagePlan = stagePlanItemMap.get(stagePlanItem.getStagePlanNo());
            refreshStagePlanAmount(srcStagePlan, stagePlanItem);
        });
        return stagePlanItems;
    }

    //  避免覆盖，不要直接拷贝
    private void refreshStagePlanAmount(StagePlanItem source, StagePlanItem target) {
        target.setRepaymentDate(source.getRepaymentDate());
        target.setAmount(source.getAmount());
        target.setPrincipalFee(source.getPrincipalFee());
        target.setPrincipal(source.getPrincipal());
        target.setFee(source.getFee());
        target.setWarrantyFee(source.getWarrantyFee());
        target.setLateFee(source.getLateFee());
        target.setInterest(source.getInterest());
        target.setEarlySettleFee(source.getEarlySettleFee());
        target.setCompoundInterest(source.getCompoundInterest());

        target.setLeftAmount(source.getLeftAmount());
        target.setLeftPrincipalFee(source.getLeftPrincipalFee());
        target.setLeftPrincipal(source.getLeftPrincipal());
        target.setLeftFee(source.getLeftFee());
        target.setLeftWarrantyFee(source.getLeftWarrantyFee());
        target.setLeftLateFee(source.getLeftLateFee());
        target.setLeftInterest(source.getLeftInterest());
        target.setLeftEarlySettleFee(source.getLeftEarlySettleFee());
        target.setLeftCompoundInterest(source.getLeftCompoundInterest());
    }

    /**
     * 构建入账试算请求对象
     *
     * @param deductBillList
     * @return List<IncomeTrialByDeduct>
     */
    private List<IncomeTrialByDeduct> buildIncomeDeductList(List<BaseDeductBill> deductBillList) {
        List<IncomeTrialByDeduct> incomeTrialList = Lists.newArrayList();
        deductBillList.stream().forEach(deductBill -> {
                    IncomeTrialByDeduct incomeTrial = new IncomeTrialByDeduct();
                    incomeTrial.setIncomeSerial(deductBill.getIncomeSerialNo());
                    incomeTrial.setBizSerial(deductBill.getDeductBillNo());
                    incomeTrial.setIncomeOrder(deductBill.getDeductSeqNo());
                    incomeTrial.setRepayAmount(deductBill.getRealDeductAmount());
                    //获取入账成分-如有差异化需求请在getRepayComponents()方法实现
                    incomeTrial.setRepayComponents(fetchRepayComponents(deductBill));
                    incomeTrialList.add(incomeTrial);
                }
        );
        return incomeTrialList;
    }


    /**
     * 获取本次入账的成分列表
     */
    private List<ComponentsEnum> fetchRepayComponents(BaseDeductBill deductBill) {
        List<ComponentsEnum> componentList = Lists.newArrayList();
        if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType())) {
            componentList.addAll(principalComponentList);
        } else {
            componentList.addAll(normalDeductComponentList);
        }
        //如果是类似海尔提前结清手续的，如果包含提前结清手续费，则需要在本息单入账成分里面入账提前结清手续费。
        if (grayApiConfigs.getIncomeEarlyFeeCompatibleBankList().contains(deductBill.getAssetBank().name()))
            if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType()) && deductBill.getDeductBillExtInfo().getEarlySettleFee() > 0) {
                if (!componentList.contains(ComponentsEnum.EARLY_SETTLE_FEE)) {
                    componentList.add(ComponentsEnum.EARLY_SETTLE_FEE);
                }
            }
        return componentList;
    }

    private RepayTrialOrderV2 buildRepayTrialOrder(RepayApplyContext repayContext, Map<String, List<StagePlanItem>> stagePlanGroupedMap, String stageOrderNo) {
        RepayTrialOrderV2 repayTrialOrder = new RepayTrialOrderV2();
        repayTrialOrder.setOrderNo(stageOrderNo);

        List<RepayTrialPlan> trialStagePlanList = Lists.newArrayList();
        //TODO RepayTrialConfigs
        //RepayTrialConfigsV2 repayTrialConfigs = new RepayTrialConfigsV2();
        stagePlanGroupedMap.get(stageOrderNo)
                .stream()
                .forEach(stagePlanItem -> {
                    RepayTrialPlan trialStagePlan = RepayTrialPlan.builder().build();
                    BeanUtils.copyProperties(stagePlanItem, trialStagePlan);
                    //分期应该还款日期
                    trialStagePlan.setRepaymentDate(stagePlanItem.getRepaymentDate());
                    trialStagePlan.setStageNo(Integer.valueOf(stagePlanItem.getStageNo()));
                    trialStagePlan.setEarlySettleFee(ObjectUtils.defaultIfNull(stagePlanItem.getEarlySettleFee(), 0));
                    trialStagePlan.setLeftEarlySettleFee(ObjectUtils.defaultIfNull(stagePlanItem.getLeftEarlySettleFee(), 0));
                    trialStagePlan.setWarrantyFee(ObjectUtils.defaultIfNull(stagePlanItem.getWarrantyFee(), 0));
                    trialStagePlan.setLeftWarrantyFee(ObjectUtils.defaultIfNull(stagePlanItem.getLeftWarrantyFee(), 0));
                    // repayTrialConfigs.setAllowedCouponType(ObjectUtils.defaultIfNull(repayTrialConfigs.getAllowedCouponType(), stagePlanItem.getAllowCouponTypeList()));
                    // repayTrialConfigs.setAllowCouponComponents(ObjectUtils.defaultIfNull(repayTrialConfigs.getAllowCouponComponents(), stagePlanItem.getAllowCouponComponents()));
                    trialStagePlanList.add(trialStagePlan);
                });
        repayTrialOrder.setRepayStagePlans(trialStagePlanList);
        //repayTrialOrder.setRepayTrialConfig(repayTrialConfigs);
        //IRR36 息费改造项目新增下述四个参数
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(
                repayContext.getUid(), null, Lists.newArrayList(stageOrderNo),
                Lists.newArrayList(StageOrderStatus.THIRD_PAYING.name(), StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));
        StageOrderWrapper stageOrderWrapper = stageOrderWrapperList.get(0);
        repayTrialOrder.setBank(stageOrderWrapper.getBank().name());
        repayTrialOrder.setAssetId(stageOrderWrapper.getAssetId());
        ProductMapping productMapping = productMappingService.mapByBusinessTypeAndProduct(stageOrderWrapper.getBusinessType(), stageOrderWrapper.getProduct() == null ? null : stageOrderWrapper.getProduct().name());
        ProductSubMapping productSubMapping = productMappingService.mapByStage(productMapping, stageOrderWrapper.getTotalStage());
        repayTrialOrder.setProductCd(productMapping.getProductCd());
        repayTrialOrder.setProductSubCd(productSubMapping.getProductSubCd());
        repayTrialOrder.setAnnualFeeRate(NumberUtils.divide100(stageOrderWrapper.getAnnualFeeRate()));
        repayTrialOrder.setCapitalIrr(stageOrderWrapper.getCapitalIRR());
        repayTrialOrder.setFirstInterestDate(stageOrderWrapper.getFirstInterestDate());
        repayTrialOrder.setTotalStage(stageOrderWrapper.getTotalStage());
        repayTrialOrder.setPrincipal(stageOrderWrapper.getPrincipal());
        repayTrialOrder.setBankStagePlans(IncomeTrialReqV2Builder.assembleBankStagePlans(repayContext.getBo().getDockingStagePlanComponentList()));
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
        repayTrialOrder.setCalculatorVersion(stageOrderWrapper.getCalculatorVersion());
        repayTrialOrder.setSettleConfigs(stageOrderWrapper.getSettleConfigs());
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
        List<RepayTrialBill> repayTrialBillList = repayTrialService.selectByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        IncomeTrialReqV2Builder.assembleRepayTrialOrder(repayTrialOrder, repayTrialBillList, repayContext.getBo().getStagePlanRepayComponentList());

        List<RepayStagePlanBo> repayStagePlanBoList = Lists.newArrayList();
        stageOrderWrapper.getPlanInfoList().stream().forEach(item -> {
            RepayStagePlanBo repayStagePlanBo = new RepayStagePlanBo();
            BeanUtils.copyProperties(item, repayStagePlanBo);
            repayStagePlanBoList.add(repayStagePlanBo);
        });
        repayTrialOrder.setOriginalStagePlans(repayStagePlanBoList);
        return repayTrialOrder;
    }

    private StagePlanItem buildStagePlanDetail(StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                //分期应还款日
                .repaymentDate(stagePlanItem.getRepaymentDate())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())

                //还款金额只用通过试算以后才可以确定
                .amount(stagePlanItem.getAmount())
                .principalFee(IntegerUtil.add(stagePlanItem.getPrincipal(), stagePlanItem.getFee()))
                .principal(stagePlanItem.getPrincipal())
                .fee(stagePlanItem.getFee())
                .warrantyFee(stagePlanItem.getWarrantyFee())
                .lateFee(stagePlanItem.getLateFee())
                .interest(stagePlanItem.getInterest())
                .earlySettleFee(stagePlanItem.getEarlySettleFee())
                .compoundInterest(stagePlanItem.getCompoundInterest())

                .leftAmount(stagePlanItem.getLeftAmount())
                .leftPrincipalFee(IntegerUtil.add(stagePlanItem.getLeftPrincipal(), stagePlanItem.getLeftFee()))
                .leftPrincipal(stagePlanItem.getLeftPrincipal())
                .leftFee(stagePlanItem.getLeftFee())
                .leftWarrantyFee(stagePlanItem.getLeftWarrantyFee())
                .leftLateFee(stagePlanItem.getLeftLateFee())
                .leftInterest(stagePlanItem.getLeftInterest())
                .leftEarlySettleFee(stagePlanItem.getLeftEarlySettleFee())
                .leftCompoundInterest(stagePlanItem.getLeftCompoundInterest())

                .build();
    }
}
