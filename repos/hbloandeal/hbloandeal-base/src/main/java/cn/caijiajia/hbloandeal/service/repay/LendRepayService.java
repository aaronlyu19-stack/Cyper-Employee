package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.bankgateway.common.dto.bosc.BoscCrtAccountDto;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.req.DefaultDebitCardListReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardListResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.configs.LendInfoConfig;
import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.common.UnionAssetInfo;
import cn.caijiajia.hbloandeal.common.bo.CoopInfo;
import cn.caijiajia.hbloandeal.common.bo.UnionLoanDetail;
import cn.caijiajia.hbloandeal.common.bo.UnionLoanInsureDetail;
import cn.caijiajia.hbloandeal.common.bo.repay.BreakCashAmountInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.DeductRule;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.RepaymentConstant;
import cn.caijiajia.hbloandeal.common.enums.*;
import cn.caijiajia.hbloandeal.common.resp.LendRepayDetailResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.SettleCertificateConfig;
import cn.caijiajia.hbloandeal.delegator.BankGatewayFeignClient;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.impl.LoandealRepayServiceImpl;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.CouponService;
import cn.caijiajia.hbloandeal.service.translog.TransLogCoreService;
import cn.caijiajia.hbloandeal.service.translog.TransLogShiftService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.ApiChannelEnum;
import cn.caijiajia.loan.common.req.loantrial.LoanTrialReq;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.Req.TransLogReq;
import cn.caijiajia.loanproduct.common.Resp.TransLogResp;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.productconfig.common.resp.LendTrialResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.SyncLightAssetsLimitsReq;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @ClassName LendRepayService
 * @Author wangzhenbin
 * @Date 2019/7/2 3:57 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class LendRepayService {

    private DecimalFormat df = new DecimalFormat(",##0.00");

    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Autowired
    private LoanFeignClientProxy loanTrialDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private ExceptionUtils exceptionUtils;

    @Autowired
    private CouponService couponService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LoandealRepayServiceImpl loandealRepayService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogShiftService transLogShiftService;

    @Autowired
    private TransLogCoreService transLogCoreService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private BankGatewayFeignClient bankGatewayFeignClient;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static final DecimalFormat annualdf = new DecimalFormat("0.00%");
    private static final DecimalFormat wholedf = new DecimalFormat("0%");
    private DecimalFormat typedf = new DecimalFormat("0.00");
    private static final String INSURE_CREDIT = "Y";
    private static final String INSURE_FEE_TYPE = "insuFee";


    @BizAopSlice(scenario = BizScenario.LOAD_REPAY_DETAIL)
    public LendRepayDetailResp getLendRepayDetailByOrderNo(String uid, String orderNo) {
        LendRepayDetailResp result = LendRepayDetailResp.builder().uid(uid).build();
        StageOrdersResp ordersInfo = loanTrialDelegator.getOrdersInfo(uid, null, Lists.newArrayList(orderNo), null, true, false);
        boolean hasNoOrderInfoList = (null == ordersInfo || CollectionUtils.isEmpty(ordersInfo.getOrdersInfoList()) || null == ordersInfo.getOrdersInfoList().get(0));
        if (hasNoOrderInfoList) {
            return result;
        }

        OrdersInfo orderInfo = ordersInfo.getOrdersInfoList().get(0);
        String assetBank = orderInfo.getBank();
        // 需要优化，已经调用过订单详情
        String assetId = transLogService.getAssetIdByOrderNo(orderInfo.getOrderNo());
        result.setBank(assetBank);
        result.setAssetId(assetId);
        result.setOrderId(orderInfo.getOrderNo());

        // 获取放款机构
        String etLendingInstitute = etLendingInstitute(assetBank);

        boolean isLightAssetBank = assetBankConfigService.isLightAssetBank(assetBank);
        if (isLightAssetBank) {
            List<String> lightAssetRepayInfoBankList = configs.getLightAssetRepayInfoBankList();
            if (CollectionUtils.isNotEmpty(lightAssetRepayInfoBankList) && lightAssetRepayInfoBankList.contains(assetBank)) {
                buildSeamlessPlansNew(orderInfo, true, result, assetId);
            } else {
                buildSeamlessPlans(orderInfo, true, result);
            }
            etLendingInstitute = assetBankConfigService.getBankName(assetBank);
        }

        //马上消费联合贷机构名称特殊展示
        Map<String, UnionLoanBo> unionLoanBoMap = configs.getUnionLoanConfig();
        if (MapUtils.isNotEmpty(unionLoanBoMap) && StringUtils.isNotEmpty(assetBank) && unionLoanBoMap.containsKey(assetBank)) {
            UnionLoanBo unionLoanBo = unionLoanBoMap.get(assetBank);
            if (unionLoanBo.getUnionLoanAssetId().equals(assetId)) {
                etLendingInstitute = unionLoanBo.getInstitutionName();
            }
        }

        // 组装 orderExtInfo
        List<LendRepayDetailResp.OrderExtItem> orderExtItemList = buildOrderExtItemList(orderInfo);

        if (StringUtils.isNotBlank(etLendingInstitute)) {
            orderExtItemList.add(buildOrderExtItem(RepaymentConstant.LEND_INSTITUTE_TITLE + etLendingInstitute, null));
        }

        orderExtItemList.add(buildOrderExtItem(getOrderDesc(orderInfo.getPlanInfoList(), orderInfo), null));

        boolean reLendFlag = buildPromptContentAndReLend(result, orderInfo);
        result.setReLendUrl(reLendFlag ? getReLendUrl(uid, orderNo) : null);
        result.setOrderExtList(orderExtItemList);
        result.setOrderInfoList(buildOrderBaseItemList(orderInfo));
        result.setStageTotal(orderInfo.getStage());
        result.setRepaidStage(getRepaidStage(orderInfo.getPlanInfoList()));
        result.setOrderStatusDesc(getOrderStatusDesc(orderInfo));

        boolean repayButtonShow = (StringUtils.equals(orderInfo.getLendStatus(), StageOrderStatus.EXCEED.name())
                || StringUtils.equals(orderInfo.getLendStatus(), StageOrderStatus.LENDING.name()))
                && !result.isDowngrading();
        if (repayButtonShow) {
            result.setCanShowRepayButton(true);
        }

        // 银行卡信息
        result.setLendCardContent(buildLendCardContent(orderInfo.getLendCardId()));


        // 保险、vip、折扣券等额外信息
        result.setLoanExtendInfo(buildExtendInfo(orderInfo.getOrderNo(), orderInfo.getLendStatus()));

        // 马上联合贷资金方自带的保险信息
        UnionLoanDetail unionLoanDetail = buildUnionLoanDetail(orderNo, assetBank);
        if (unionLoanDetail != null) {
            result.setUnionLoanInsureDetail(unionLoanDetail.getInsureDetail());
            result.setUnionLoanInsureDesc(unionLoanDetail.getUnionLoanDesc());
        }

        // 分期构建
        Map<Integer, Integer> discountMap = getDiscountMap(orderInfo, uid);
        result.setStagePlans(buildStagePlan(orderInfo.getPlanInfoList(), discountMap, result, assetId));

        // 构建还款方式
        result.setSelectWay(buildRepaySelectWay(orderInfo));

        // 可用的付款方式
        result.setAvailableThirdPay(getPayChannels(uid, orderNo, assetBank));

        // 提前结清
        result.setEarlySettleInfo(buildEarlySettleInfo(uid, orderNo));

        // 结清证明
        result.setSettleCertificateInfo(buildSettleCertificateInfo(orderInfo));

        return result;
    }

    /**
     * 同步轻资产额度;
     * bankGateway 是否返回授信账户信息
     * 授信额度>0: 同步轻资产额度 /syncLightAssetsLimits
     */
    private void syncLightAssertBanks(String uid, OrdersInfo orderInfo, String assetId) {
        String productId = orderInfo.getAssetId();
        if (StringUtils.isEmpty(productId)) {
            productId = assetId;
        }
        if (StringUtils.isEmpty(productId)) {
            return;
        }
        String finalProductId = productId;
        executorService.submit(() -> {
            CreditAccountResp creditAccountResp = null;
            try {
                creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(CreditAccountReq.builder()
                        .assetId(finalProductId)
                        .bank(orderInfo.getBank())
                        .uid(uid)
                        .build());
            } catch (Exception e) {
                log.warn("uid {} query bankGateway credit info error.", uid, e);
            }

            if (creditAccountResp == null) {
                return;
            }

            try {
                if (creditAccountResp.getCreditLimit() > 0) {
                    String accountType = orderInfo.getBusinessType();
                    SyncLightAssetsLimitsReq syncLightAssetsLimitsReq = SyncLightAssetsLimitsReq.builder()
                            .uid(uid)
                            .businessType(accountType + "$" + finalProductId)
                            .bizSerial(IDUtils.genUUID())
                            .creditLimit(creditAccountResp.getCreditLimit())
                            .availableLimit(creditAccountResp.getAvailableLimit())
                            .event(AccountOperationTypeEnum.LIGHT_ASSETS_QUERY_SYNC.name())
                            .build();
                    creditAccountFeignClient.syncLightAssetsLimits(syncLightAssetsLimitsReq);
                }
            } catch (Exception e) {
                log.warn("uid {} sync light asset limit error.", uid, e);
            }
        });
    }

    /**
     * @param orderNo   订单号
     * @param assetBank 资金方
     * @return UnionLoanDetail 联合贷明细
     */
    public UnionLoanDetail buildUnionLoanDetail(String orderNo, String assetBank) {
        Map<String, UnionLoanBo> unionLoanMap = configs.getUnionLoanConfig();
        if (MapUtils.isEmpty(unionLoanMap) || StringUtils.isEmpty(assetBank) || unionLoanMap.get(assetBank) == null) {
            return null;
        }
        UnionLoanBo unionLoanBo = unionLoanMap.get(assetBank);
        UnionAssetInfo unionAssetInfo;
        String dockingResult = transLogShiftService.getDockingResult(orderNo);
        if (StringUtils.isEmpty(dockingResult)) {
            return null;
        }
        unionAssetInfo = JSON.parseObject(dockingResult, UnionAssetInfo.class);


        List<CoopInfo> coopInfoList = unionAssetInfo.getCoopInfo().stream()
                .filter(coopInfo -> StringUtils.isNotEmpty(coopInfo.getCoopScale())
                        && new BigDecimal(coopInfo.getCoopScale()).compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
        Collections.sort(coopInfoList, (o1, o2) -> {
            if ("MSXF".equals(o1.getCoopCode())) {
                return -1;
            } else {
                return 1;
            }
        });
        UnionLoanDetail unionLoanDetail = new UnionLoanDetail();
        String insureAssetRomanNum = "";
        StringBuilder scaleSb = new StringBuilder();
        String insureDesc = "";
        for (int i = 0; i < coopInfoList.size(); i++) {
            CoopInfo coopInfo = coopInfoList.get(i);
            String romanNum = StringUtil.convertIntToRoman(i + 1);
            if (INSURE_CREDIT.equals(coopInfo.getIsCredit())) {
                insureAssetRomanNum = romanNum;
            }
            String scaleDesc = "借款" + romanNum + "：" + coopInfo.getCoopName() + wholedf.format(new BigDecimal(coopInfo.getCoopScale())) + "，";
            scaleSb.append(scaleDesc);
        }

        if (unionAssetInfo.getInsuFee() != null) {
            insureDesc = "银行出资部分已投保" + unionLoanBo.getInsureDesc() + "；";
            UnionLoanInsureDetail insureDetail = new UnionLoanInsureDetail();
            insureDetail.setTitle(unionLoanBo.getInsureTitle());
            if (StringUtils.isNotEmpty(unionAssetInfo.getInsuName())) {
                insureDetail.setInsureDesc("银行出资部分由" + unionAssetInfo.getInsuName() + "提供保险/担保服务");
            } else {
                insureDetail.setInsureDesc("借款" + insureAssetRomanNum + "由永诚财险承保/中证信用和花旗担保提供担保服务");
            }
            insureDetail.setItemList(buildInsureItemList(unionAssetInfo));
            unionLoanDetail.setInsureDetail(insureDetail);
        }
        String unionLoanDesc = unionLoanBo.getInstitutionDesc() + ":<br>出资比例：" + scaleSb.substring(0, scaleSb.length() - 1) + "；" + insureDesc;
        unionLoanDetail.setUnionLoanDesc(unionLoanDesc);
        return unionLoanDetail;
    }

    /**
     * @param unionAssetInfo 联合资金方信息
     * @return List<UnionLoanInsureDetail.InsureItem> 保费弹框中的内容
     */
    private List<UnionLoanInsureDetail.InsureItem> buildInsureItemList(UnionAssetInfo unionAssetInfo) {
        List<UnionLoanInsureDetail.InsureItem> itemList = Lists.newArrayList();
        if (unionAssetInfo.getInsuFee() != null) {
            itemList.add(UnionLoanInsureDetail.InsureItem.builder().key("保费/担保费率").desc(annualdf.format(unionAssetInfo.getInsuFeeRate())).build());
        }
        if (unionAssetInfo.getInsureAmt() != null) {
            itemList.add(UnionLoanInsureDetail.InsureItem.builder().key("保险/担保金额").desc(typedf.format(unionAssetInfo.getInsureAmt()) + "元").build());
        }
        if (unionAssetInfo.getInsuFee() != null) {
            itemList.add(UnionLoanInsureDetail.InsureItem.builder().key("期缴保费/担保费").desc(unionAssetInfo.getInsuFee().toString() + "元").build());
        }
        if (unionAssetInfo.getInsuTerm() != null) {
            itemList.add(UnionLoanInsureDetail.InsureItem.builder().key("保险期间").desc(unionAssetInfo.getInsuTerm().toString() + "个月").build());
        } else {
            itemList.add(UnionLoanInsureDetail.InsureItem.builder().key("保险期间").desc("/").build());
        }
        return itemList;
    }

    /**
     * 获取已还分期
     *
     * @param planInfoList
     * @return
     */
    private int getRepaidStage(List<OrdersInfo.PlanInfo> planInfoList) {
        int repaidStage = 0;
        if (!CollectionUtils.isEmpty(planInfoList)) {
            for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                    repaidStage += 1;
                }
            }
        }
        return repaidStage;
    }

    /**
     * 获取借款状态
     *
     * @param orderInfo
     * @return
     */
    private String getOrderStatusDesc(OrdersInfo orderInfo) {
        String lendStatus = orderInfo.getLendStatus();
        String orderStatusDesc = null;
        switch (StageOrderStatus.valueOf(lendStatus)) {
            case PAY_OFF:
                orderStatusDesc = RepaymentConstant.PAYOFF_REMIND;
                break;
            case LENDING:
                orderStatusDesc = RepaymentConstant.REPAYING_REMIND;
                break;
            case WRITING_OFF:
            case WRITE_OFF:
            case SOLD:
                orderStatusDesc = RepaymentConstant.SOLD_REMIND_INFO;
                break;
            case EXCEED:
                orderStatusDesc = RepaymentConstant.EXCEED_REMIND;
                break;
            case LEND_FAIL:
            case LOAN_DENIED:
                orderStatusDesc = RepaymentConstant.LEND_FAIL_REMIND;
                break;
            case THIRD_PAYING:
            case CREATED:
            case INVESTED:
                orderStatusDesc = RepaymentConstant.LENDING_REMIND;
                break;
            default:
                break;
        }

        return orderStatusDesc;
    }

    /**
     * 获取优惠券信息
     *
     * @param orderInfo
     * @param uid
     * @return
     */
    private Map<Integer, Integer> getDiscountMap(OrdersInfo orderInfo, String uid) {
        Map<Integer, Integer> result = Maps.newHashMap();
        if (orderInfo.getPlanInfoList().stream()
                .anyMatch(planInfo -> LPUtils.nvl(planInfo.getCouponFeeDownAmount(), 0) > 0
                        || LPUtils.nvl(planInfo.getCouponWarrantyFeeDownAmount(), 0) > 0)) {
            orderInfo.getPlanInfoList().forEach(planInfo -> result.put(planInfo.getStageNo(),
                    LPUtils.nvl(planInfo.getCouponFeeDownAmount(), 0) + LPUtils.nvl(planInfo.getCouponWarrantyFeeDownAmount(), 0)));
            return result;
        }

        Map<String, Object> couponMap = couponService.getCouponInfoByOrderNo(orderInfo.getOrderNo());
        if (MapUtils.isNotEmpty(couponMap)) {
            Coupon coupon = new Coupon();
            coupon.setCouponId((String) couponMap.get("couponId"));
            coupon.setUseConditions((String) couponMap.get("useConditions"));
            coupon.setCouponTypeEnum(CouponTypeEnum.valueOf((String) couponMap.get("type")));
            coupon.setValue((Integer) couponMap.get("value"));

            LoanTrialReq loanTrialReq = new LoanTrialReq();
            loanTrialReq.setPrincipal(orderInfo.getPrincipal());
            loanTrialReq.setTotalStage(orderInfo.getStage());
            loanTrialReq.setUid(uid);
            loanTrialReq.setBusinessType(BusinessTypeEnum.valueOf(orderInfo.getBusinessType()));
            loanTrialReq.setBank(orderInfo.getBank());
            loanTrialReq.setAssetId(orderInfo.getAssetId() == null ? orderInfo.getBank() : orderInfo.getAssetId());
            loanTrialReq.setCoupon(coupon);

            if (StringUtils.isNotEmpty(orderInfo.getProduct())) {
                loanTrialReq.setProduct(ProductEnum.valueOf(orderInfo.getProduct()));
            }

            LoanTrialResp trialResp = loanTrialDelegator.loanTrial(loanTrialReq);
            List<LendTrialResp> trialPlans = trialResp.getTrialPlans();
            if (!CollectionUtils.isEmpty(trialPlans)) {
                for (LendTrialResp trialPlan : trialPlans) {
                    Integer discountAmount = trialPlan.getDeductAmount();
                    result.put(trialPlan.getStage(), discountAmount);
                }
            }
        }
        return result;
    }

    /**
     * 组装orderExtInfo
     *
     * @param orderInfo
     * @return
     */
    private List<LendRepayDetailResp.OrderExtItem> buildOrderExtItemList(OrdersInfo orderInfo) {
        List<LendRepayDetailResp.OrderExtItem> result = Lists.newArrayList();
        result.add(buildOrderExtItem(RepaymentConstant.ORDER_NO_TITLE + orderInfo.getCusOrderNo(), null));

        boolean flag = (StageOrderStatus.SOLD.name().equals(orderInfo.getLendStatus())
                || StageOrderStatus.WRITE_OFF.name().equals(orderInfo.getLendStatus())
                || StageOrderStatus.WRITING_OFF.name().equals(orderInfo.getLendStatus()))
                && StringUtils.isNotBlank(orderInfo.getSoldTo());
        if (flag) {
            result.add(buildOrderExtItem(RepaymentConstant.SOLD_INSTITUTE_TITLE + orderInfo.getSoldTo(), null));
        }

        return result;
    }

    private LendRepayDetailResp.OrderExtItem buildOrderExtItem(String context, String url) {
        return LendRepayDetailResp.OrderExtItem.builder()
                .context(context)
                .url(url)
                .build();
    }

    /**
     * 组装orderInfoList
     *
     * @param orderInfo
     * @return
     */
    private List<LendRepayDetailResp.OrderBaseItem> buildOrderBaseItemList(OrdersInfo orderInfo) {
        List<LendRepayDetailResp.OrderBaseItem> result = Lists.newArrayList();

        if (OrdersInfo.isStatusExceed(orderInfo.getExceedStatus())) {

            result.add(buildOrderBaseItem(MoneyUtil.decimalFormatForYuan(getOverdueAmountInOrderLevel(orderInfo.getPlanInfoList())), RepaymentConstant.EXCEED_AMOUNT_TITLE));
        }
        result.add(buildOrderBaseItem(MoneyUtil.decimalFormatForYuan(orderInfo.getPrincipal()), RepaymentConstant.LEND_AMOUNT_TITLE));
        result.add(buildOrderBaseItem(orderInfo.getCreatedAt() == null ? "--" : DateUtil.convert2Str(orderInfo.getCreatedAt(), DateUtil.NYR), RepaymentConstant.LEND_DATE_TITLE));

        return result;
    }

    /**
     * 计算订单级别的逾期金额
     *
     * @param planInfoList
     * @return
     */
    private Integer getOverdueAmountInOrderLevel(List<OrdersInfo.PlanInfo> planInfoList) {
        if (CollectionUtils.isEmpty(planInfoList)) {
            return null;
        }

        Integer overdueAmount = 0;

        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
            if (OrdersInfo.isStatusExceed(planInfo.getExceedStatus())) {
                overdueAmount += planInfo.getLeftAmount();
            }
        }

        return overdueAmount;
    }

    private LendRepayDetailResp.OrderBaseItem buildOrderBaseItem(String content, String title) {
        return LendRepayDetailResp.OrderBaseItem.builder()
                .content(content)
                .title(title)
                .build();
    }

    /**
     * 构建失败、降级、拒绝内容栏
     *
     * @param bo
     */
    private boolean buildPromptContentAndReLend(LendRepayDetailResp bo, OrdersInfo orderInfo) {
        boolean reLend = false;
        LendInfoConfig lendInfoConfig = configs.getLendInfoConfig();
        if (null != lendInfoConfig) {
            if (StringUtils.equals(orderInfo.getLendStatus(), StageOrderStatus.LEND_FAIL.name())) {
                bo.setPromptContent(lendInfoConfig.getLendFailPrompt());
                reLend = true;
            } else if (StringUtils.equals(orderInfo.getLendStatus(), StageOrderStatus.LOAN_DENIED.name())) {
                bo.setPromptContent(lendInfoConfig.getLendDeniedPrompt());
            } else if (bo.isDowngrading()) {
                bo.setPromptContent(lendInfoConfig.getDowngradingPrompt());
            }
        }
        bo.setReLend(reLend);

        return reLend;
    }

    /**
     * 构建最终返回客户端的分期
     *
     * @param planInfoList
     * @param lendRepayDetailResp
     * @return
     */
    private List<LendRepayDetailResp.StagePlan> buildStagePlan(List<OrdersInfo.PlanInfo> planInfoList, Map<Integer, Integer> discountMap, LendRepayDetailResp lendRepayDetailResp, String assetId) {
        if (CollectionUtils.isEmpty(planInfoList)) {
            return null;
        }
        List<LendRepayDetailResp.StagePlan> stagePlans = Lists.newArrayList();
        for (OrdersInfo.PlanInfo planInfo : planInfoList) {
            if (StagePlanStatus.CREATED.name().equals(planInfo.getLendStatus())
                    || StagePlanStatus.FAILED.name().equals(planInfo.getLendStatus())) {
                continue;
            }
            LendRepayDetailResp.StagePlan.StagePlanDetailResp stagePlanDetailResp = null;
            LendRepayDetailResp.StagePlan stagePlan = new LendRepayDetailResp.StagePlan();
            if (lendRepayDetailResp.isDowngrading()) {
                stagePlan.setRepayAmount(0d);
                stagePlan.setRepayAmountStr("￥--");
            } else {
                Integer discountAmount = 0;
                if (MapUtils.isNotEmpty(discountMap)) {
                    discountAmount = discountMap.get(planInfo.getStageNo());
                }
                stagePlanDetailResp = buildStagePlanDetailResp(planInfo, lendRepayDetailResp.getBank(), discountAmount, assetId);
                if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                    stagePlan.setRepayAmount(planInfo.getAmount() / 100d);
                    stagePlan.setRepayAmountStr("￥" + MoneyUtil.decimalFormatForYuan(planInfo.getAmount()));
                } else {
                    stagePlan.setRepayAmount(planInfo.getLeftAmount() / 100d);
                    stagePlan.setRepayAmountStr("￥" + MoneyUtil.decimalFormatForYuan(planInfo.getLeftAmount()));
                }
            }
            stagePlan.setPlanDetail(stagePlanDetailResp);
            stagePlan.setRepaymentDate(DateUtil.convert2Str(planInfo.getRepaymentDate(), DateUtil.NYR));
            stagePlan.setStagePlanNo(planInfo.getStagePlanNo());
            if (planInfo.getStageNo() < 10) {
                stagePlan.setStageStr("第 0" + planInfo.getStageNo() + " 期");
            } else {
                stagePlan.setStageStr("第 " + planInfo.getStageNo() + " 期");
            }
            stagePlan.setStage(planInfo.getStageNo());

            boolean exceed = OrdersInfo.isStatusExceed(planInfo.getExceedStatus())
                    && (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus())
                    || StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus()));
            stagePlan.setTag(exceed ? "逾" : null);
            stagePlan.setCanShowDetail(isCanShowDetail(lendRepayDetailResp.isDowngrading(), stagePlanDetailResp));
            stagePlan.setStatusExtContent(buildStatusExtContent(planInfo));
            stagePlan.setCantSelectType(getCanSelectType(planInfo.getLendStatus(), lendRepayDetailResp.isDowngrading()));
            stagePlans.add(stagePlan);
        }
        return stagePlans;
    }




    /**
     * 借还详情显示息费明细的资方列表
     *
     * @param planInfo
     * @param bank
     * @param discountAmount
     * @param assetId
     * @return
     */
    private LendRepayDetailResp.StagePlan.StagePlanDetailResp buildStagePlanDetailResp(OrdersInfo.PlanInfo planInfo, String bank, Integer discountAmount, String assetId) {
        Map<String, UnionLoanBo> unionLoanConfig = configs.getUnionLoanConfig();
        boolean unionLoan = MapUtils.isNotEmpty(unionLoanConfig) && StringUtils.isNotEmpty(bank) && StringUtils.isNotEmpty(assetId) && unionLoanConfig.get(bank) != null && assetId.equals(unionLoanConfig.get(bank).getUnionLoanAssetId());
        if (unionLoan || !assetBankConfigService.isLightAssetBank(bank)
                || (assetBankConfigService.isLightAssetBank(bank) && configs.getPlanDetailLightAssetList().contains(bank))) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp stagePlanDetailResp = new LendRepayDetailResp.StagePlan.StagePlanDetailResp();
            stagePlanDetailResp.setAmountDetail(packageStagePlanDetail(planInfo, discountAmount, unionLoan));
            if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                stagePlanDetailResp.setAmount(MoneyUtil.fenInteger2YuanBigDecimal(planInfo.getAmount()).toString());
            } else {
                stagePlanDetailResp.setAmount(MoneyUtil.fenInteger2YuanBigDecimal(planInfo.getLeftAmount()).toString());
            }
            return stagePlanDetailResp;
        }
        return null;
    }

    /**
     * 获取分期详情
     *
     * @param orderInfo
     * @param canDowngrading
     * @param lendRepayDetailResp
     * @param assetId
     */
    private void buildSeamlessPlansNew(OrdersInfo orderInfo, boolean canDowngrading, LendRepayDetailResp lendRepayDetailResp, String assetId) {
        syncLightAssertBanks(orderInfo.getUid(), orderInfo, assetId);
        // 不是放款中，不是逾期，不是已还清
        if (!StageOrderStatus.LENDING.name().equals(orderInfo.getLendStatus())
                && !StageOrderStatus.EXCEED.name().equals(orderInfo.getLendStatus())
                && !StageOrderStatus.PAY_OFF.name().equals(orderInfo.getLendStatus())) {
            return;
        }

        try {
            BankStageOrderBo bankStageOrder = getStageOrderFromBankGateway(orderInfo.getBank(), orderInfo.getOrderNo(), lendRepayDetailResp.getUid());
            List<BankStagePlanBo> bankStagePlans = bankStageOrder.getStagePlans();
            if (CollectionUtils.isEmpty(bankStagePlans)) {
                log.warn("获取分期数据异常");
                throw new CjjClientException();
            }
            //针对老的360，借款时间 和 订单状态取新字段
            if (BankEnum.QIHU360.name().equals(orderInfo.getBank())) {
                orderInfo.setLendStatus(bankStageOrder.getOrderStatus() == null ? bankStageOrder.getHbStatus() : bankStageOrder.getOrderStatus());
            } else {
                orderInfo.setLendStatus(bankStageOrder.getHbStatus());
            }
            orderInfo.setPrincipal(bankStageOrder.getPrincipal());
            orderInfo.setStage(bankStageOrder.getTotalStage());
            List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();
            Map<Integer, OrdersInfo.PlanInfo> stageNoMap = Maps.newHashMap();
            orderInfo.getPlanInfoList().forEach(repayPlanInfo -> stageNoMap.put(repayPlanInfo.getStageNo(), repayPlanInfo));
            boolean exceed = false;
            for (BankStagePlanBo bankStagePlan : bankStagePlans) {
                OrdersInfo.PlanInfo planInfo = OrdersInfo.PlanInfo.builder()
                        .stageNo(bankStagePlan.getStageNo())
                        .amount(bankStagePlan.getTotalAmount())
                        .principal(bankStagePlan.getPrincipal())
                        .fee(bankStagePlan.getInterest())
                        .leftAmount(bankStagePlan.getTotalAmount())
                        .lateFee(bankStagePlan.getDamageFee() != null ? bankStagePlan.getDamageFee() : 0)
                        .repaymentDate(bankStagePlan.getRepayDate())
                        .lendStatus(bankStagePlan.getHbStatus())
                        .exceedStatus("M0")
                        .stagePlanNo(stageNoMap.get(bankStagePlan.getStageNo()).getStagePlanNo())
                        .build();
                if (CollectionUtils.isNotEmpty(bankStagePlan.getComponents())) {
                    BankStagePlanBo.BalanceItem balanceItem = bankStagePlan.getComponents().stream().filter(component -> INSURE_FEE_TYPE.equals(component.getType())).findFirst().orElse(new BankStagePlanBo.BalanceItem());
                    planInfo.setWarrantyFee(balanceItem.getAmount());
                }
                if (StagePlanStatus.LENDING.name().equals(bankStagePlan.getHbStatus())
                        || StagePlanStatus.THIRD_PAYING.name().equals(bankStagePlan.getHbStatus())) {
                    if (Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(bankStagePlan.getRepayDate())).getDays() < 0) {
                        planInfo.setExceedStatus("M1");
                        exceed = true;
                    }
                    if (StagePlanStatus.THIRD_PAYING.name().equals(stageNoMap.get(bankStagePlan.getStageNo()).getLendStatus())) {
                        planInfo.setLendStatus(StagePlanStatus.THIRD_PAYING.name());
                    }
                }
                planInfoList.add(planInfo);
            }
            if (exceed) {
                orderInfo.setExceedStatus(StageOrderStatus.EXCEED.name());
            }
            orderInfo.setPlanInfoList(planInfoList);
        } catch (Exception e) {
            if (canDowngrading) {
                log.warn("从bg获取订单详情失败，降级逻辑", e);
                lendRepayDetailResp.setDowngrading(true);
            } else {
                throw e;
            }
        }
    }

    /**
     * 处理无缝订单
     *
     * @param orderInfo
     * @param canDowngrading      是否允许降级，老接口不允许降级
     * @param lendRepayDetailResp
     */
    private void buildSeamlessPlans(OrdersInfo orderInfo, boolean canDowngrading, LendRepayDetailResp lendRepayDetailResp) {
        List<OrdersInfo.PlanInfo> loanPlan = LoandealUtils.copyList(orderInfo.getPlanInfoList(), OrdersInfo.PlanInfo.class);
        Integer totalStage = orderInfo.getStage();
        Integer stageNum = 0;
        try {
            BankStageOrderBo bankStageOrder = getStageOrderFromBankGateway(orderInfo.getBank(), orderInfo.getOrderNo(), lendRepayDetailResp.getUid());
            List<BankStagePlanBo> bankStagePlans = bankStageOrder.getStagePlans();
            boolean stageOrderIsPayOff = StringUtils.equals(StageOrderStatus.PAY_OFF.name(), bankStageOrder.getHbStatus());

            for (OrdersInfo.PlanInfo plan : orderInfo.getPlanInfoList()) {
                for (BankStagePlanBo bankStagePlan : bankStagePlans) {
                    if (plan.getStageNo().equals(bankStagePlan.getStageNo())) {
                        plan.setAmount(bankStagePlan.getTotalAmount());
                        plan.setLeftAmount(bankStagePlan.getTotalAmount());
                        plan.setInterest(bankStagePlan.getInterest());
                        plan.setLateFee(bankStagePlan.getDamageFee() != null ? bankStagePlan.getDamageFee() : 0);
                        if (CollectionUtils.isNotEmpty(bankStagePlan.getComponents())) {
                            BankStagePlanBo.BalanceItem balanceItem = bankStagePlan.getComponents().stream().filter(component -> INSURE_FEE_TYPE.equals(component.getType())).findFirst().orElse(new BankStagePlanBo.BalanceItem());
                            plan.setWarrantyFee(balanceItem.getAmount());
                        }
                        boolean isPayOff = stageOrderIsPayOff || StringUtils.equals(StagePlanStatus.PAY_OFF.name(), bankStagePlan.getHbStatus());
                        if (isPayOff) {
                            plan.setLendStatus(StagePlanStatus.PAY_OFF.name());
                        }
                        stageNum++;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            if (canDowngrading) {
                log.warn("从bg获取订单详情失败，降级逻辑", e);
                lendRepayDetailResp.setDowngrading(true);
            } else {
                throw e;
            }
        }
        if (!Objects.equals(stageNum, totalStage) && Objects.equals(totalStage, lendRepayDetailResp.getRepaidStage())) {
            orderInfo.setPlanInfoList(loanPlan);
        }
    }

    /**
     * 去bankgateway查询订单详情
     *
     * @param bank
     * @param orderNo
     * @param uid
     * @return
     */
    private BankStageOrderBo getStageOrderFromBankGateway(String bank, String orderNo, String uid) {
        try {
            String assetId = transLogService.getAssetIdByOrderNo(orderNo);
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .bank(bank)
                    .orderNo(orderNo)
                    .uid(uid)
                    .assetId(assetId)
                    .build();
            return bankGatewayProxyService.getStageOrder(stageOrderReq);
        } catch (Exception e) {
            if (exceptionUtils.isClientException(e)) {
                throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG);
            } else {
                throw new CjjServerException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG);
            }
        }
    }


    /**
     * 组装订单详情
     *
     * @param planInfo
     * @param discountAmount
     * @return
     */
    private List<LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp> packageStagePlanDetail(OrdersInfo.PlanInfo planInfo, Integer discountAmount, boolean unionLoan) {
        List<LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp> result = Lists.newArrayList();

        Integer interest = LPUtils.nvl(planInfo.getInterest(), 0);
        Integer lateFee = LPUtils.nvl(planInfo.getLateFee(), 0);
        Integer fee = LPUtils.nvl(planInfo.getFee(), 0);
        Integer warrantyFee = LPUtils.nvl(planInfo.getWarrantyFee(), 0);
        Integer prepaymentFee = LPUtils.nvl(planInfo.getPrepaymentFee(), 0);

        Integer repayAmount = planInfo.getAmount() - planInfo.getLeftAmount();
        Integer amount = planInfo.getAmount();

        // 本金
        LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp principleInfo = buildDifferentTypeMoney("本金", planInfo.getPrincipal());
        result.add(principleInfo);

        // 利息
        if (0 != fee + discountAmount) {
            fee = fee + discountAmount;
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp feeInfo = buildDifferentTypeMoney("利息", fee);
            result.add(feeInfo);
        }

        // 罚息
        if (0 != interest) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp interestInfo = buildDifferentTypeMoney("罚息", interest);
            result.add(interestInfo);
        }

        //担保费
        if (0 != warrantyFee) {
            String warrantyTitle = unionLoan ? "保费/担保费" : "担保费";
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp warrantyFeeInfo = buildDifferentTypeMoney(warrantyTitle, warrantyFee);
            result.add(warrantyFeeInfo);
        }

        // 违约金
        if (0 != lateFee) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp lateFeeInfo = buildDifferentTypeMoney("违约金", lateFee);
            result.add(lateFeeInfo);
        }

        // 提前结清违约金
        if (0 != prepaymentFee) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp prepaymentFeeInfo = buildDifferentTypeMoney("提前结清违约金", prepaymentFee);
            result.add(prepaymentFeeInfo);
        }

        // 优惠券减免金额
        if (0 != discountAmount) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp discountAmountInfo = buildDifferentTypeMoney("利息减免", 0 - discountAmount);
            result.add(discountAmountInfo);
        }

        if (0 != repayAmount && !repayAmount.equals(amount)) {
            LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp repayAmountInfo = buildDifferentTypeMoney("已还", 0 - repayAmount);
            result.add(repayAmountInfo);
        }

        return result;
    }

    private LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp buildDifferentTypeMoney(String type, Integer money) {
        LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp moneyInfo = new LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp();
        moneyInfo.setKey(type);
        moneyInfo.setValue(df.format((money) / 100.0));

        return moneyInfo;
    }

    /**
     * 如果降级 或者 plan为null就不显示详情
     *
     * @param downGrading
     * @param stagePlanDetailResp
     * @return
     */
    private boolean isCanShowDetail(boolean downGrading, LendRepayDetailResp.StagePlan.StagePlanDetailResp stagePlanDetailResp) {
        if (downGrading || null == stagePlanDetailResp) {
            return false;
        }
        return true;
    }

    /**
     * 构建分期状态富文本
     *
     * @param planInfo
     * @return
     */
    private String buildStatusExtContent(OrdersInfo.PlanInfo planInfo) {
        String stagePlanStatusDesc;
        switch (StagePlanStatus.valueOf(planInfo.getLendStatus())) {
            case PAY_OFF:
                stagePlanStatusDesc = "已还";
                break;
            case THIRD_PAYING:
                stagePlanStatusDesc = "还款中";
                break;
            case WRITING_OFF:
            case WRITE_OFF:
            case SOLD:
                stagePlanStatusDesc = "已核销";
                break;
            default:
                stagePlanStatusDesc = "待还";
                if (OrdersInfo.isStatusExceed(planInfo.getExceedStatus())
                        && (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus()))
                        || StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
                    stagePlanStatusDesc = "<font color='#FF322C'>已逾期</font>";
                }
        }
        return stagePlanStatusDesc;
    }

    /**
     * 分期是否可选
     *
     * @param status
     * @param downgrading
     * @return
     */
    private String getCanSelectType(String status, boolean downgrading) {
        boolean payUnableSelect = StagePlanStatus.THIRD_PAYING.name().equals(status) || StagePlanStatus.PAY_OFF.name().equals(status);
        boolean otherUnableSelect = StagePlanStatus.WRITING_OFF.name().equals(status)
                || StagePlanStatus.WRITE_OFF.name().equals(status)
                || StagePlanStatus.SOLD.name().equals(status)
                || downgrading;

        if (payUnableSelect) {
            return UnableSelectType.PAY_UNABLE_SELECT.name();
        } else if (otherUnableSelect) {
            return UnableSelectType.OTHER_UNABLE_SELECT.name();
        } else {
            return UnableSelectType.ABLE_SELECT.name();
        }
    }

    /**
     * 获取放款机构
     *
     * @param bank
     * @return
     */
    private String etLendingInstitute(String bank) {
        if (!RepaymentConstant.SELF.equals(bank) && null != bank) {
            for (BankConfigBo.BankBo bankBo : configs.getBankConfig().getBankList()) {
                if (bankBo.toString().equals(bank)) {
                    return bankBo.getBankName();
                }
            }
        }
        return null;
    }

    /**
     * 构建借款卡信息
     *
     * @param cardId
     * @return
     */
    private LendRepayDetailResp.LendCardContent buildLendCardContent(String cardId) {
        LendRepayDetailResp.LendCardContent result = LendRepayDetailResp.LendCardContent.builder().build();
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        if (null == cardWrapper || null == cardWrapper.getCard()) {
            return null;
        }

        String bankName = cardWrapper.getCard().getBankName();
        String cardType = cardWrapper.getCard().getCardType().name();
        String cardNo = cardWrapper.getCard().getCardNo();

        result.setBankPicUrl(loandealRepayService.getBankPicUrl(bankName, cardType));
        result.setCardDesc(bankName + "(" + StringUtil.getCardTailNumber(cardNo, 4) + ")");
        result.setCardTypeTitle(StringUtils.equals(CardType.DEBIT.name(), cardType) ? "借款储蓄卡" : "借款信用卡");
        return result;
    }

    /**
     * 保险 、vip等信息、折扣券信息
     *
     * @param orderNo
     * @return
     */
    private List<LendRepayDetailResp.LoanExtendInfo> buildExtendInfo(String orderNo, String lendStatus) {
        List<LendRepayDetailResp.LoanExtendInfo> result = Lists.newArrayList();

        // 优惠券信息
        Map<String, Object> couponMap = couponService.getCouponInfoByOrderNo(orderNo);
        if (MapUtils.isNotEmpty(couponMap)) {
            LendRepayDetailResp.LoanExtendInfo extendInfo = LendRepayDetailResp.LoanExtendInfo.builder().build();
            extendInfo.setDescription(RepaymentConstant.ORDER_COUPON_TITLE + couponMap.get("name"));
            result.add(extendInfo);
        }

        if (configs.getSwitchReapyDetailComplianceConfig() == 1) {
            if ((StringUtils.equals(lendStatus, StageOrderStatus.EXCEED.name()) || StringUtils.equals(lendStatus, StageOrderStatus.LENDING.name()))) {
                LendRepayDetailResp.LoanExtendInfo extendInfo = LendRepayDetailResp.LoanExtendInfo.builder().build();
                extendInfo.setDesc(configs.getReapyDetailComplianceConfig());
                result.add(extendInfo);
            }
        }

        return result;
    }

    /**
     * 还款选择方式
     *
     * @param orderInfo
     * @return
     */
    private String buildRepaySelectWay(OrdersInfo orderInfo) {
        List<OrdersInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
        if (BankEnum.FOTIC.name().equals(orderInfo.getBank())) {
            if (CollectionUtils.isEmpty(planInfoList)) {
                return null;
            }
            for (OrdersInfo.PlanInfo plan : planInfoList) {
                Date today = new Date();
                Date startDate = DateUtil.getStartDateTimeOfDay(today).toDate();
                Date repaymentDate = plan.getRepaymentDate();
                if (!startDate.before(repaymentDate)) {
                    return SelectWayType.SINGLE.name();
                }
            }
        }
        return SelectWayType.DEFAULT.name();
    }

    /**
     * 获取支付渠道
     *
     * @param bank
     * @return
     */
    public List<String> getPayChannels(String uid, String orderNo, String bank) {
        List<String> payChannels = Lists.newArrayList();
        boolean support;
        if (thirdPayService.graySupportWeChatPay(bank)) {
            List<RepayToolCheckWrapper> thirdPayList = thirdPayService.getThirdPayList(uid, Lists.newArrayList(orderNo));
            support = thirdPayService.supportWeChatPay(thirdPayList);
        } else {
            support = isSupportedBankOfThirdPay(bank);
        }
        if (support) {
            Map<String, Boolean> switcher = configs.getThirdPaySwitcher();
            Set<Map.Entry<String, Boolean>> channels = switcher.entrySet();
            for (Map.Entry<String, Boolean> channel : channels) {
                if (Boolean.TRUE.equals(channel.getValue()) && !ParameterThreadLocalUtils.isDsXdb()) {
                    payChannels.add(channel.getKey());
                }
            }
        }
        return payChannels;
    }

    public boolean isSupportedBankOfThirdPay(String bank) {
        List<String> banks = configs.getThirdPaySupportBanks();
        String os = ParameterThreadLocal.getOs();
        Integer iv = ParameterThreadLocal.getIv();
        Map<String, Integer> supportOsAndVersion = configs.getThirdPaySupportOsAndVersion();
        if (org.springframework.util.CollectionUtils.isEmpty(banks) || org.springframework.util.CollectionUtils.isEmpty(supportOsAndVersion)) {
            return false;
        }
        return banks.contains(bank) && (supportOsAndVersion.get(os) != null && supportOsAndVersion.get(os) <= iv);
    }

    private String getOrderDesc(List<OrdersInfo.PlanInfo> planInfoList, OrdersInfo orderInfo) {
        String channelDesc = getLendChannelDesc(orderInfo.getChannel());
        if (CollectionUtils.isEmpty(planInfoList)) {
            return StringUtils.isEmpty(channelDesc) ? "" : "<font color='#94685c'>借款渠道:" + channelDesc + "</font>";
        } else {
            String channelMsg = (StringUtils.isEmpty(channelDesc) ? "" : "<font color='#94685c'>借款渠道:" + channelDesc + "</font>");
            return StringUtils.isEmpty(orderDesc(orderInfo.getBank(), orderInfo.getUid())) ? channelMsg : orderDesc(orderInfo.getBank(), orderInfo.getUid()) + channelMsg;
        }
    }

    private String getLendChannelDesc(String channel) {
        if (StringUtils.isBlank(channel)) {
            return null;
        }
        if ("SHUHE".equals(channel) || HbloandealCommonConstant.CHANNEL_NAME_APP.equals(channel)) {
            return null;
        }
        if ("H5_APPLY".equals(channel)) {
            return "还呗手机网页";
        }
        if ("CALLBOX".equals(channel)) {
            return "电话邀约";
        }
        for (ApiChannelEnum apiChannelEnum : ApiChannelEnum.values()) {
            if (StringUtils.equals(apiChannelEnum.name(), channel)) {
                return apiChannelEnum.getDesc();
            }
        }
        return null;
    }

    private String orderDesc(String bank, String uid) {
        if (StringUtils.equals(BankEnum.BOSC.name(), bank)) {
            try {
                BoscCrtAccountDto boscCrtAccountDto = bankGatewayFeignClient.getBoscCrtAccount(uid);
                if (null != boscCrtAccountDto && StringUtils.isNotEmpty(boscCrtAccountDto.getBankSubAcctNo())) {
                    String bankSubAcctNo = boscCrtAccountDto.getBankSubAcctNo();
                    return "二类户账户：" + StringUtil.stringHide(bankSubAcctNo, 4, 4);
                }
            } catch (Exception e) {
                log.error("获取上海二类户异常，uid=" + uid, e);
            }
        }
        return null;
    }

    private String getReLendUrl(String uid, String orderNo) {
        TransLogReq transLogReq = new TransLogReq();
        transLogReq.setUid(uid);
        transLogReq.setOrderNo(orderNo);

        List<TransLogResp> transLogRespList = transLogCoreService.getTransLogInfoList(transLogReq);
        if (CollectionUtils.isNotEmpty(transLogRespList)) {
            return "huanbei://borrow";
        }

        return null;
    }

    /**
     * 根据订单号获取减免，返现信息
     *
     * @param orderNo
     * @param uid
     * @return
     */
    private EarlySettleInfo buildEarlySettleInfo(String uid, String orderNo) {
        List<BreakCashAmountInfo> breakCashAmountInfoList = earlySettleService.getBreakCashAmount(uid, Lists.newArrayList(orderNo));
        if (CollectionUtils.isEmpty(breakCashAmountInfoList)) {
            return null;
        }
        BreakCashAmountInfo breakCashAmount = breakCashAmountInfoList.get(0);
        if ((LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0) > 0
                || LPUtils.nvl(breakCashAmount.getBreakAmount(), 0) > 0)) {
            Map<String, DeductRule> earlySettleRuleConfig = configs.getEarlySettleRuleConfig();
            DeductRule deductRule;
            if (LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0) > 0 && LPUtils.nvl(breakCashAmount.getBreakAmount(), 0) == 0) {
                deductRule = earlySettleRuleConfig.get(EarlySettleDeductEnum.CASH_BACK.name());
            } else if (LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0) == 0 && LPUtils.nvl(breakCashAmount.getBreakAmount(), 0) > 0) {
                deductRule = earlySettleRuleConfig.get(EarlySettleDeductEnum.AMOUNT_BREAK.name());
            } else {
                deductRule = earlySettleRuleConfig.get(EarlySettleDeductEnum.AMOUNT_BREAK_AND_CASH_BACK.name());
            }
            String backShortCardNo = "";
            String bankName = "";
            if (LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0) > 0) {
                DefaultDebitCardListResp.DefaultDebitCard hbDefaultDebitCard = getHbDefaultDebitCard(uid);
                bankName = hbDefaultDebitCard.getCardBankName();
                String cardNo = hbDefaultDebitCard.getCardNo();
                if (StringUtils.isNotEmpty(cardNo)) {
                    backShortCardNo = cardNo.substring(cardNo.length() > 4 ? cardNo.length() - 4 : 0);
                }
            }
            String amountStr = deductRule.getAmountStr().replace("#deductAmount",
                    LoandealUtils.fenInteger2YuanBigDecimal(LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0) + LPUtils.nvl(breakCashAmount.getBreakAmount(), 0)).toString());
            String content;
            if (StringUtils.isEmpty(backShortCardNo) || StringUtils.isEmpty(bankName)) {
                content = deductRule.getSafeDetailContent().replace("#breakAmount",
                                LoandealUtils.fenInteger2YuanBigDecimal(LPUtils.nvl(breakCashAmount.getBreakAmount(), 0)).toString())
                        .replace("#cashBackAmount", LoandealUtils.fenInteger2YuanBigDecimal(LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0)).toString());
            } else {
                content = deductRule.getDetailContent().replace("#breakAmount",
                                LoandealUtils.fenInteger2YuanBigDecimal(LPUtils.nvl(breakCashAmount.getBreakAmount(), 0)).toString())
                        .replace("#cashBackAmount", LoandealUtils.fenInteger2YuanBigDecimal(LPUtils.nvl(breakCashAmount.getCashBackAmount(), 0)).toString())
                        .replace("#backShortCardNo", backShortCardNo).replace("#bankName", bankName);
            }

            return EarlySettleInfo.builder()
                    .alertInfo(AlertInfo.builder()
                            .title(deductRule.getTitle())
                            .content(deductRule.getContent())
                            .build())
                    .title(deductRule.getDetailTitle())
                    .amountStr(amountStr)
                    .backgroundImageUrl(deductRule.getBackgroundImageUrl())
                    .trackName(deductRule.getTrackName())
                    .content(content)
                    .build();
        }

        return null;
    }

    /**
     * 获取还呗默认还款卡
     *
     * @param uid 用户ID
     * @return DefaultDebitCard 默认还款卡
     */
    private DefaultDebitCardListResp.DefaultDebitCard getHbDefaultDebitCard(String uid) {
        DefaultDebitCardListReq defaultDebitCardListReq = new DefaultDebitCardListReq();
        defaultDebitCardListReq.setUid(uid);
        List<DefaultDebitCardListReq.AssetBankComponent> bankComponentList = Lists.newArrayList();
        DefaultDebitCardListReq.AssetBankComponent assetBankComponent = new DefaultDebitCardListReq.AssetBankComponent();
        assetBankComponent.setAssetBank(BankEnum.SELF.name());
        bankComponentList.add(assetBankComponent);
        defaultDebitCardListReq.setAssetBankComponentList(bankComponentList);
        defaultDebitCardListReq.setQueryEnjoyPay(false);
        DefaultDebitCardListResp defaultDebitCardListResp;
        if (switchConfigService.cardenegineOfflineSwitch()) {
            defaultDebitCardListResp = signDebitCardFeignClient.fetchDefaultDebitCardList(defaultDebitCardListReq);
        } else {
            defaultDebitCardListResp = cardEngineFeignClient.fetchDefaultDebitCardList(defaultDebitCardListReq);
        }
        List<DefaultDebitCardListResp.DefaultDebitCard> defaultDebitCardList = defaultDebitCardListResp.getDefaultDebitCardList();
        return defaultDebitCardList.stream().filter(defaultDebitCard -> BankEnum.SELF.equals(defaultDebitCard.getAssetBank())).findFirst().orElse(new DefaultDebitCardListResp.DefaultDebitCard());
    }

    /**
     * 获取结清对象
     *
     * @param orderInfo
     * @return
     */
    private LendRepayDetailResp.SettleCertificateInfo buildSettleCertificateInfo(OrdersInfo orderInfo) {
        if (StageOrderStatus.PAY_OFF.name().equals(orderInfo.getLendStatus())
                && !assetBankConfigService.isLightAssetBank(orderInfo.getBank()) && !switchConfigService.settleIssueV2Swtich()) {
            SettleCertificateConfig settleCertificateConfig = configs.getSettleCertificateConfig();
            if (settleCertificateConfig != null && settleCertificateConfig.getSettleCertificateInfo() != null) {
                String url = settleCertificateConfig.getSettleCertificateInfo().getSettleCertificateUrl();
                if (StringUtils.isNotEmpty(url)) {
                    url = url + "?orderNo=" + orderInfo.getOrderNo();
                }
                return LendRepayDetailResp.SettleCertificateInfo.builder()
                        .settleCertificateTitle(settleCertificateConfig.getSettleCertificateInfo().getSettleCertificateTitle())
                        .settleCertificateUrl(url)
                        .build();
            }
        }
        return null;
    }
}
