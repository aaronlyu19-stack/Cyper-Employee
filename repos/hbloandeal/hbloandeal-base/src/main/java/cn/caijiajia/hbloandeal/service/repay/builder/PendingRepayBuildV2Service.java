package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.PendingRepaymentResp;
import cn.caijiajia.hbloandeal.bo.StagePlanDomBo;
import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.RepayFrontFeignClient;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.repay.EarlySettleService;
import cn.caijiajia.hbloandeal.service.repay.RepayAmountDetailService;
import cn.caijiajia.hbloandeal.service.repay.ZaimiRepaymentService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.GetStageOrdersReq;
import cn.caijiajia.loan.common.req.order.GetStageOrdersResp;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.TransLogLendExtendResp;
import cn.caijiajia.loanproduct.common.constant.*;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayfront.common.req.RepayOrderGrayReq;
import cn.caijiajia.repayfront.common.resp.RepayOrderGrayResp;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @author Terry
 * @date 2019/11/8
 */
@Service
@Slf4j
public class PendingRepayBuildV2Service {
    private DecimalFormat df = new DecimalFormat(",##0.00");

    @Autowired
    private Configs configs;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private RepayFrontFeignClient repayFrontFeignClient;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private LoanFeignClientProxy loanStageOrderFeignClient;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private ExceptionUtils exceptionUtils;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private ZaimiRepaymentService zaimiRepaymentService;

    private static ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(50, 102400);

    /**
     * 进行分期数据归类(30days)
     *
     * @param pendingRepayBuildParams
     * @return
     */
    public PendingRepayInfoResp.PendingRepayment buildThirtyPendingRepayment(PendingRepayBuildParams pendingRepayBuildParams) {
        List<PendingRepaymentResp> pendingRepaymentResps = dealThirtyStagePlanDoms(pendingRepayBuildParams.getStagePlanDoms(), pendingRepayBuildParams.getUid());
        List<PendingRepayInfoResp.RepaymentGroups> groups = buildPendingGroups(pendingRepaymentResps, PendingRepaymentTypeEnum.THIRTY_DAY, pendingRepayBuildParams.getAccounts(), pendingRepayBuildParams.getLoanDetailMap(), pendingRepayBuildParams.getCombineOrderList());
        return PendingRepayInfoResp.PendingRepayment.builder()
                .repaymentGroups(groups)
                .repaymentName(PendingRepaymentTypeEnum.THIRTY_DAY.getDesp())
                .repaymentType(PendingRepaymentTypeEnum.THIRTY_DAY.toString())
                .build();
    }

    /**
     * 进行分期归类(总待还)
     *
     * @param pendingRepayBuildParams
     * @return
     */
    public PendingRepayInfoResp.PendingRepayment buildTotalPendingRepayment(PendingRepayBuildParams pendingRepayBuildParams) {
        List<PendingRepaymentResp> pendingRepaymentResps = dealTotalStagePlanDoms(pendingRepayBuildParams.getStagePlanDoms(), pendingRepayBuildParams.getUid());
        List<PendingRepayInfoResp.RepaymentGroups> groups = buildPendingGroups(pendingRepaymentResps, PendingRepaymentTypeEnum.TOTAL, pendingRepayBuildParams.getAccounts(), pendingRepayBuildParams.getLoanDetailMap(), pendingRepayBuildParams.getCombineOrderList());

        return PendingRepayInfoResp.PendingRepayment.builder()
                .repaymentGroups(groups)
                .repaymentName(PendingRepaymentTypeEnum.TOTAL.getDesp())
                .repaymentType(PendingRepaymentTypeEnum.TOTAL.toString())
                .build();
    }

    private List<PendingRepaymentResp> dealThirtyStagePlanDoms(List<StagePlanDom> stagePlanDoms, String uid) {
        // 选择出30日待还的分期订单
        List<StagePlanDom> thirtyDayStagePlanList = new ArrayList<>();
        for (StagePlanDom stagePlanDom : stagePlanDoms) {
            Date repayDate = stagePlanDom.getRepayDate();
            int days = LoandealUtils.getDiffDays(new Date(), repayDate);
            if (days <= 30) {
                thirtyDayStagePlanList.add(stagePlanDom);
            }
        }

        // 按订单号分类
        List<StagePlanDomBo> orderBos = Lists.newArrayList();
        Map<String, List<StagePlanDom>> collect = thirtyDayStagePlanList.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));
        collect.forEach((key, value) -> {
            StagePlanDomBo stagePlanDomBo = new StagePlanDomBo();
            stagePlanDomBo.setOrderNo(key);
            StagePlanDom stagePlanDom = value.get(0);
            stagePlanDomBo.setUid(uid);
            String assetProductId = getAssetProductId(stagePlanDom.getAssetProductId(), stagePlanDom.getAssetBank(), stagePlanDom.getProduct(), stagePlanDom.getOrderNo());
            stagePlanDomBo.setAssetProductId(assetProductId);
            stagePlanDomBo.setAssetBank(stagePlanDom.getAssetBank());
            stagePlanDomBo.setAccountType(stagePlanDom.getAccountType());
            stagePlanDomBo.setStagePlanDomList(LPUtils.copyList(value, StagePlanDomBo.StagePlanDom.class));
            orderBos.add(stagePlanDomBo);
        });
        List<PendingRepaymentResp> pendingRepaymentList = getThirtyPendingRepaymentResps(thirtyDayStagePlanList, orderBos);

        // 排序
        pendingRepaymentList.sort(Comparator.comparing(PendingRepaymentResp::getOrderNo));
        pendingRepaymentList.sort(Comparator.comparing(PendingRepaymentResp::getRepayDate));
        return pendingRepaymentList;
    }

    private List<PendingRepaymentResp> getThirtyPendingRepaymentResps(List<StagePlanDom> thirtyDayStagePlanList, List<StagePlanDomBo> orderBos) {
        // 返回值处理
        List<PendingRepaymentResp> pendingRepaymentList = Lists.newArrayList();

        // 获取置灰判断 planNo
        Future<List<String>> grayPlanNosFuture = getGrayPlanNosFuture(orderBos);

        // 异步处理
        Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();

        List<ThirtyPendingRepaymentWorker> thirtyPendingRepaymentWorkers = thirtyDayStagePlanList.stream().map(stagePlanDom -> new ThirtyPendingRepaymentWorker(allParamsMap, stagePlanDom, grayPlanNosFuture)).collect(Collectors.toList());
        try {
            List<Future<Object>> futures = executorService.invokeAll(thirtyPendingRepaymentWorkers);
            futures.forEach(objectFuture -> {
                try {
                    pendingRepaymentList.add((PendingRepaymentResp) objectFuture.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            log.error("deduct task execute error", e);
        }
        return pendingRepaymentList;
    }

    /**
     * 30 日线程处理
     */
    public final class ThirtyPendingRepaymentWorker implements Callable<Object> {
        private Map<String, Object> allParamsMap;

        private StagePlanDom stagePlanDom;

        private Future grayPlanNosFuture;

        ThirtyPendingRepaymentWorker(Map<String, Object> allParamsMap, StagePlanDom stagePlanDom, Future grayPlanNosFuture) {
            this.allParamsMap = allParamsMap;
            this.stagePlanDom = stagePlanDom;
            this.grayPlanNosFuture = grayPlanNosFuture;
        }

        /**
         * 分期是否置灰
         *
         * @param grayPlanNosFuture
         * @param planNo
         * @return
         */
        private Boolean isGray(Future<List<String>> grayPlanNosFuture, String planNo) {
            // 异步判断是否置灰
            List<String> grayPlanNos;
            try {
                grayPlanNos = grayPlanNosFuture.get();
                log.info("30日,grayPlanNoList:{}", JSON.toJSONString(grayPlanNos));
            } catch (Exception e) {
                throw ExceptionUtils.getNormalizeException(e);
            }
            return CollectionUtils.isNotEmpty(grayPlanNos) && grayPlanNos.contains(planNo);
        }


        @Override
        public PendingRepaymentResp call() {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            PendingRepaymentResp pendingRepaymentResp = new PendingRepaymentResp();
            BeanUtils.copyProperties(stagePlanDom, pendingRepaymentResp);
            if (ProductEnum.ANY_REPAY.name().equals(stagePlanDom.getProduct())) {
                boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(ParameterThreadLocal.getUid(), Lists.newArrayList(stagePlanDom.getPlanNo()), PendingRepaymentTypeEnum.THIRTY_DAY.name());
                if (earlySettleDisplay && configs.getRepayAnyTrialSwitchConfig() != null && configs.getRepayAnyTrialSwitchConfig() == 1) {
                    List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = Lists.newArrayList(RepayTrialReq.StageRepayTrial.builder()
                            .stageOrderNo(stagePlanDom.getOrderNo())
                            .stageNo(stagePlanDom.getCurrStage())
                            .stagePlanNo(stagePlanDom.getPlanNo())
                            .build());
                    // 还款试算
                    RepayTrialResp repayTrialResp = repayAmountDetailService.getRepayTrialResp(stagePlanDom.getUid(), stageRepayTrialList, stagePlanDom.getLeftAmount());
                    pendingRepaymentResp.setReduceInterestAmount(repayTrialResp.getTotalAmount() - repayTrialResp.getRepayAmount());
                    pendingRepaymentResp.setTotalPrincipal(repayTrialResp.getRepayAmount());
                    pendingRepaymentResp.setLeftAmount(repayTrialResp.getRepayAmount());
                } else {
                    RepayTrialCalculationResp repayTrialCalculationResp = repayAmountDetailService.getRepayTrialCalculationResp(stagePlanDom.getUid(), Lists.newArrayList(stagePlanDom.getPlanNo()));
                    pendingRepaymentResp.setReduceInterestAmount(repayTrialCalculationResp.getReduceTotalFee());
                    pendingRepaymentResp.setTotalPrincipal(repayTrialCalculationResp.getRepayAmount());
                    pendingRepaymentResp.setLeftAmount(repayTrialCalculationResp.getRepayAmount());
                }
            }
            String planNo = pendingRepaymentResp.getPlanNo();

            pendingRepaymentResp.setBusinessType(stagePlanDom.getAccountType());
            pendingRepaymentResp.setBank(stagePlanDom.getAssetBank());
            pendingRepaymentResp.setCreatedAt(stagePlanDom.getOrderCreatedAt());
            pendingRepaymentResp.setOrderPrincipal(stagePlanDom.getOrderPrincipal());
            pendingRepaymentResp.setRepayDate(stagePlanDom.getRepayDate());
            pendingRepaymentResp.setThirdPayStatus(stagePlanDom.getPlanStatus().equals(StageOrderStatus.THIRD_PAYING.name()));
            pendingRepaymentResp.setIsGray(isGray(grayPlanNosFuture, planNo));
            return pendingRepaymentResp;
        }
    }

    private List<PendingRepaymentResp> dealTotalStagePlanDoms(List<StagePlanDom> stagePlanDoms, String uid) {
        //剔除还享花账单
        List<StagePlanDom> excludeEnjoyList = Lists.newArrayList();
        for (StagePlanDom stagePlanDom : stagePlanDoms) {
            if (!(BizTypeCode.ENJOY_PAY.name().equals(stagePlanDom.getAccountType()))) {
                excludeEnjoyList.add(stagePlanDom);
            }
        }
        //根据订单号归类
        Map<String, List<StagePlanDom>> collect = excludeEnjoyList.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));
        ArrayList<StagePlanDomBo> orderBos = Lists.newArrayList();
        collect.forEach((key, value) -> {
            StagePlanDomBo sp = new StagePlanDomBo();
            sp.setOrderNo(key);
            StagePlanDom stagePlanDom = value.get(0);
            sp.setUid(uid);
            sp.setAssetBank(stagePlanDom.getAssetBank());
            sp.setTotalStage(stagePlanDom.getTotalStage());
            String assetProductId = getAssetProductId(stagePlanDom.getAssetProductId(), stagePlanDom.getAssetBank(), stagePlanDom.getProduct(), stagePlanDom.getOrderNo());
            sp.setAssetProductId(assetProductId);
            sp.setAccountType(stagePlanDom.getAccountType());
            sp.setDownGrading(stagePlanDom.isDownGrading());
            sp.setOrderCreatedAt(stagePlanDom.getOrderCreatedAt());
            sp.setFirstInterestDate(stagePlanDom.getFirstInterestDate());
            sp.setOrderPrincipal(stagePlanDom.getOrderPrincipal());
            sp.setOrderStatus(stagePlanDom.getPlanStatus());
            sp.setProduct(stagePlanDom.getProduct());
            sp.setStagePlanDomList(LPUtils.copyList(value, StagePlanDomBo.StagePlanDom.class));
            orderBos.add(sp);
        });

        List<PendingRepaymentResp> pendingRepaymentList = getTotalPendingRepaymentResps(uid, orderBos);

        //添加核销订单
        addWriteOffOrder(pendingRepaymentList);

        pendingRepaymentList.sort(Comparator.comparing(PendingRepaymentResp::getOrderNo));
        pendingRepaymentList.sort(Comparator.comparing(PendingRepaymentResp::getCreatedAt));
        return pendingRepaymentList;
    }

    /**
     * 30 日线程处理
     */
    public final class TotalPendingRepaymentWorker implements Callable<Object> {
        private Map<String, Object> allParamsMap;

        private StagePlanDomBo stagePlanDomBo;

        private Future grayPlanNosFuture;

        TotalPendingRepaymentWorker(Map<String, Object> allParamsMap, StagePlanDomBo stagePlanDomBo, Future grayPlanNosFuture) {
            this.allParamsMap = allParamsMap;
            this.stagePlanDomBo = stagePlanDomBo;
            this.grayPlanNosFuture = grayPlanNosFuture;
        }

        /**
         * 组装 待还信息
         *
         * @param grayPlanNosFuture
         * @param stagePlanDomBo
         * @param leftAmount
         * @param repayAnyTotalAmount
         * @param repayAnyRepayAmount
         * @return
         */
        private PendingRepaymentResp buildPendingRepaymentResp(Future<List<String>> grayPlanNosFuture, StagePlanDomBo stagePlanDomBo, Integer leftAmount, Integer repayAnyTotalAmount, Integer repayAnyRepayAmount) {
            PendingRepaymentResp pendingRepaymentResp = new PendingRepaymentResp();

            // 是否置灰
            boolean isGray = isGray(grayPlanNosFuture, stagePlanDomBo);

            // 逾期天数（ExceedDays）要在RepayDate之前set，getLastPlanRepayDay()会将时间倒叙排列，逾期天数是要算最开始那笔还款时间
            Integer orderExceedDay = getOrderExceedDay(stagePlanDomBo.getStagePlanDomList().get(0));
            pendingRepaymentResp.setExceedDays(orderExceedDay);
            if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanDomBo.getOrderStatus())) {
                pendingRepaymentResp.setOrderStatus(StageOrderStatus.THIRD_PAYING.name());
                pendingRepaymentResp.setThirdPayStatus(true);
            } else {
                pendingRepaymentResp.setOrderStatus(orderExceedDay > 0 ? StageOrderStatus.EXCEED.name() : StageOrderStatus.LENDING.name());
            }

            if (stagePlanDomBo.isDownGrading()) {
                pendingRepaymentResp.setLeftAmount(stagePlanDomBo.getOrderPrincipal());
            } else {
                pendingRepaymentResp.setLeftAmount(leftAmount);
            }
            pendingRepaymentResp.setRepayDate(getLastPlanRepayDay(stagePlanDomBo.getStagePlanDomList()));

            pendingRepaymentResp.setReduceInterestAmount(repayAnyTotalAmount - repayAnyRepayAmount);
            pendingRepaymentResp.setTotalPrincipal(repayAnyRepayAmount);

            pendingRepaymentResp.setDownGrading(stagePlanDomBo.isDownGrading());
            pendingRepaymentResp.setOrderNo(stagePlanDomBo.getOrderNo());
            pendingRepaymentResp.setBusinessType(stagePlanDomBo.getAccountType());
            pendingRepaymentResp.setBank(stagePlanDomBo.getAssetBank());
            pendingRepaymentResp.setCreatedAt(stagePlanDomBo.getOrderCreatedAt());
            pendingRepaymentResp.setOrderPrincipal(stagePlanDomBo.getOrderPrincipal());
            pendingRepaymentResp.setProduct(stagePlanDomBo.getProduct());
            pendingRepaymentResp.setIsGray(isGray);
            return pendingRepaymentResp;

        }

        /**
         * 组装轻资产还款条目
         *
         * @param grayPlanNosFuture
         * @param stagePlanDomBo
         * @param leftAmount
         */
        private PendingRepaymentResp fillLightAssetRepaymentItem(Future<List<String>> grayPlanNosFuture, StagePlanDomBo stagePlanDomBo, Integer leftAmount) {
            int reduceInterestAmount = 0;
            // 通过开关控制轻资产是否走bg
            boolean lightAssetFromDocking = configs.getLightAssetFromDocking() != null && configs.getLightAssetFromDocking() == 1;
            if (lightAssetFromDocking) {
                // 从 bg 获取订单详情
                BankStageOrderBo stageOrder = getStageOrderFromBankGatewayDowngrading(stagePlanDomBo.getAssetBank(), stagePlanDomBo.getOrderNo());
                if (stageOrder != null) {
                    // 订单待还金额
                    Integer amount = stageOrder.getAmount();
                    // 订单提前结清手续费
                    Integer nvl = LPUtils.nvl(stageOrder.getEarlySettleFee(), 0);
                    // 订单剩余应还金额 - 分期订单提前结清手续费
                    leftAmount = amount - nvl;
                    // 总订单待还金额
                    Integer totalAmount = getTotalAmount(stageOrder.getStagePlans());
                    // 减息金额
                    reduceInterestAmount = totalAmount - leftAmount;

                    // 特殊资方
                    List<String> assetList = configs.getRemindInfoSpecialAssetList();
                    boolean cashAndSpecialAsset = (BizTypeCode.CASH.name().equals(stageOrder.getBusinessType()) || BizTypeCode.TT_CASH.name().equals(stageOrder.getBusinessType()))
                            && CollectionUtils.isNotEmpty(assetList) && assetList.contains(stagePlanDomBo.getAssetBank());
                    if (cashAndSpecialAsset) {
                        Integer principal = stageOrder.getPrincipal();
                        // 减利息数
                        reduceInterestAmount = totalAmount - principal - nvl;
                    }
                } else {
                    stagePlanDomBo.setDownGrading(true);
                }
            } else {
                if (!stagePlanDomBo.isDownGrading()) {
                    // 排序第一的分期
                    StagePlanDomBo.StagePlanDom stagePlanDom = stagePlanDomBo.getStagePlanDomList().get(0);
                    // 分期订单提前结清手续费
                    Integer nvl = LPUtils.nvl(stagePlanDom.getOrderEarlySettleFee(), 0);
                    // 分期订单剩余应还金额 - 分期订单提前结清手续费
                    leftAmount = stagePlanDom.getOrderAmount() - nvl;
                    // 总订单待还金额
                    Integer totalAmountFromTradeOrder = getTotalAmountFromTradeOrder(stagePlanDomBo.getStagePlanDomList());
                    // 减利息数
                    reduceInterestAmount = totalAmountFromTradeOrder - leftAmount;

                    // 特殊资方
                    List<String> assetList = configs.getRemindInfoSpecialAssetList();
                    boolean cashAndSpecialAsset = (BizTypeCode.CASH.name().equals(stagePlanDom.getAccountType())
                            || BizTypeCode.TT_CASH.name().equals(stagePlanDom.getAccountType()))
                            && CollectionUtils.isNotEmpty(assetList) && assetList.contains(stagePlanDomBo.getAssetBank());
                    if (cashAndSpecialAsset) {
                        Integer orderPrincipal = stagePlanDom.getOrderPrincipal();
                        // 减利息数
                        reduceInterestAmount = totalAmountFromTradeOrder - orderPrincipal - nvl;
                    }
                } else {
                    stagePlanDomBo.setDownGrading(true);
                }
            }

            //轻资产组装
            return buildTTPendingRepaymentResp(grayPlanNosFuture, stagePlanDomBo, leftAmount, reduceInterestAmount);
        }

        /**
         * 请求还款试算接口：/repay_trial/v2.0.0
         */
        private RepayTrialResp requestRepayTrialResp(String uid, StagePlanDomBo stagePlanDomBo, Integer leftAmount) {
            List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = stagePlanDomBo.getStagePlanDomList().stream().map(stagePlanDom -> RepayTrialReq.StageRepayTrial.builder()
                    .stageNo(stagePlanDom.getCurrStage())
                    .stageOrderNo(stagePlanDom.getOrderNo())
                    .stagePlanNo(stagePlanDom.getPlanNo())
                    .build()).collect(Collectors.toList());
            return repayAmountDetailService.getRepayTrialResp(uid, stageRepayTrialList, leftAmount);
        }


        @Override
        public PendingRepaymentResp call() {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            String uid = ParameterThreadLocal.getUid();
            String orderNo = stagePlanDomBo.getOrderNo();
            String assetBank = stagePlanDomBo.getAssetBank();
            List<String> planNoList = stagePlanDomBo.getStagePlanDomList().stream().map(StagePlanDomBo.StagePlanDom::getPlanNo).collect(Collectors.toList());

            // 剩余还款金额
            Integer leftAmount = 0;
            for (StagePlanDomBo.StagePlanDom stagePlanDom : stagePlanDomBo.getStagePlanDomList()) {
                leftAmount += stagePlanDom.getLeftAmount();
            }

            // 支持提前结清改造的老版本，逻辑不动，新版本轻重一致，不包含减免金额信息
            boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(uid, Lists.newArrayList(orderNo), PendingRepaymentTypeEnum.TOTAL.name());

            // 判断这笔订单是否是轻资产
            boolean isLightAssetBank = assetBankConfigService.isLightAssetBank(assetBank);

            // 是否需要通过试算获取还款金额
            boolean needTrialToConfirmRepayAmount = Optional.of(configs.getNeedTrialToConfirmRepayAmount()).orElse(Lists.newArrayList()).contains(assetBank);


            // 轻资产订单 且 不支持提前结清 且 无需试算获取还款金额
            if (isLightAssetBank && !earlySettleDisplay && !needTrialToConfirmRepayAmount) {
                return fillLightAssetRepaymentItem(grayPlanNosFuture, stagePlanDomBo, leftAmount);
            }

            // ANY_REPAY 随借随还 进行试算
            boolean repayAny = ProductEnum.ANY_REPAY.name().equals(stagePlanDomBo.getProduct());
            boolean repayAnyTrialSwitch = configs.getRepayAnyTrialSwitchConfig() != null && configs.getRepayAnyTrialSwitchConfig() == 1;
            Integer trialTotalAmount = 0;
            Integer trialAnyRepayAmount = 0;

            if (repayAny) {
                // 支持提前结清 且 随借随还 试算开关打开
                if (earlySettleDisplay && repayAnyTrialSwitch) {
                    // 调用 v2 试算接口
                    RepayTrialResp repayTrialResp = requestRepayTrialResp(uid, stagePlanDomBo, leftAmount);
                    trialTotalAmount = repayTrialResp.getTotalAmount();
                    trialAnyRepayAmount = repayTrialResp.getRepayAmount();
                } else {
                    // 老还款试算接口
                    RepayTrialCalculationResp repayTrialCalculationResp = repayAmountDetailService.getRepayTrialCalculationResp(uid, planNoList);
                    trialTotalAmount = repayTrialCalculationResp.getTotalAmount();
                    trialAnyRepayAmount = repayTrialCalculationResp.getRepayAmount();
                }
                // 更新待还金额
                leftAmount = trialAnyRepayAmount;
            }

            // 轻资产指定资方通过试算获取金额；
            boolean downGrading = false;
            if (isLightAssetBank && needTrialToConfirmRepayAmount) {
                try {
                    RepayTrialResp repayTrialResp = requestRepayTrialResp(uid, stagePlanDomBo, leftAmount);
                    trialTotalAmount = repayTrialResp.getTotalAmount();
                    trialAnyRepayAmount = repayTrialResp.getRepayAmount();
                    leftAmount = trialAnyRepayAmount;
                    log.info("轻资产指定资方通过试算获取金额,assetBank:{},trialTotalAmount:{},trialAnyRepayAmount:{}", assetBank, trialTotalAmount, trialAnyRepayAmount);
                } catch (Exception e) {
                    downGrading = true;
                    log.warn("试算接口异常,uid:{}", uid);
                }
            }

            //重资产组装
            PendingRepaymentResp pendingRepaymentResp = buildPendingRepaymentResp(grayPlanNosFuture, stagePlanDomBo, leftAmount, trialTotalAmount, trialAnyRepayAmount);
            if (downGrading) {
                pendingRepaymentResp.setDownGrading(true);
            }
            return pendingRepaymentResp;
        }
    }


    private List<PendingRepaymentResp> getTotalPendingRepaymentResps(String uid, ArrayList<StagePlanDomBo> orderBos) {
        List<PendingRepaymentResp> pendingRepaymentList = Lists.newArrayList();
        // 订单置灰
        Future<List<String>> grayPlanNosFuture = getGrayPlanNosFuture(orderBos);

        Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();

        List<TotalPendingRepaymentWorker> totalPendingRepaymentWorkers = orderBos.stream().map(stagePlanDomBo -> new TotalPendingRepaymentWorker(allParamsMap, stagePlanDomBo, grayPlanNosFuture)).collect(Collectors.toList());
        try {
            List<Future<Object>> futures = executorService.invokeAll(totalPendingRepaymentWorkers);
            futures.forEach(objectFuture -> {
                try {
                    pendingRepaymentList.add((PendingRepaymentResp) objectFuture.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            log.error("deduct task execute error", e);
        }
        return pendingRepaymentList;
    }


    /**
     * 获取资方产品
     *
     * @param assetProductId
     * @param assetBank
     * @param product
     * @param orderNo
     * @return
     */
    private String getAssetProductId(String assetProductId, String assetBank, String product, String orderNo) {
        if (assetBankConfigService.isLightAssetBank(assetBank)) {
            String assetId = transLogService.getAssetIdByOrderNo(orderNo);
            if (StringUtils.isNotEmpty(assetId)) {
                return assetId;
            } else {
                return assetBank;
            }
        }
        if (ProductEnum.ANY_REPAY.name().equals(product)) {
            return StringUtils.isEmpty(assetProductId) ? assetBank + '_' + product : assetProductId + '_' + product;
        }
        if (assetProductId == null) {
            return assetBank;
        } else {
            return assetProductId;
        }
    }


    /**
     * 异步获取置灰判断 planNo 列表
     *
     * @param orderBos
     * @return
     */
    private Future<List<String>> getGrayPlanNosFuture(List<StagePlanDomBo> orderBos) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            List<String> grayPlanNoList = null;

            List<RepayOrderVo> listRepay = Lists.newArrayList();
            for (StagePlanDomBo stagePlanDomBo : orderBos) {
                RepayOrderVo repayOrderVo = new RepayOrderVo();
                repayOrderVo.setUid(stagePlanDomBo.getUid());
                repayOrderVo.setAssetId(stagePlanDomBo.getAssetProductId());
                repayOrderVo.setOrderNo(stagePlanDomBo.getOrderNo());
                repayOrderVo.setBank(stagePlanDomBo.getAssetBank());
                repayOrderVo.setProductType(stagePlanDomBo.getAccountType());
                List<StagePlanVo> collect1 = stagePlanDomBo.getStagePlanDomList().stream().map(stagePlanDom -> StagePlanVo.builder().planNo(stagePlanDom.getPlanNo()).stageNo(stagePlanDom.getCurrStage()).build()).collect(Collectors.toList());
                repayOrderVo.setStagePlanVos(collect1);
                listRepay.add(repayOrderVo);
            }
            RepayOrderGrayReq repayOrderGrayReq = new RepayOrderGrayReq();
            repayOrderGrayReq.setRepayOrderVoList(listRepay);
            repayOrderGrayReq.setUid(ParameterThreadLocal.getUid());
            repayOrderGrayReq.setBizSerial(UUID.randomUUID().toString());
            RepayOrderGrayResp repayOrderGrayResp = repayFrontFeignClient.repayGray(repayOrderGrayReq);
            if (repayOrderGrayResp == null) {
                return null;
            }
            List<RefusedRepayPlanVo> refusedRepayPlanVoList = repayOrderGrayResp.getRefusedRepayPlanVoList();
            if (CollectionUtils.isNotEmpty(refusedRepayPlanVoList)) {
                grayPlanNoList = refusedRepayPlanVoList.stream().map(RefusedRepayPlanVo::getPlanNo).collect(Collectors.toList());
            }
            return grayPlanNoList;
        });
    }




    /**
     * 订单是否置灰
     *
     * @param grayPlanNosFuture
     * @param stagePlanDomBo
     * @return
     */
    private boolean isGray(Future<List<String>> grayPlanNosFuture, StagePlanDomBo stagePlanDomBo) {
        // 异步判断是否置灰
        List<String> grayPlanNos;
        try {
            grayPlanNos = grayPlanNosFuture.get();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }

        boolean isGray = false;
        for (StagePlanDomBo.StagePlanDom s : stagePlanDomBo.getStagePlanDomList()) {
            if (CollectionUtils.isNotEmpty(grayPlanNos) && grayPlanNos.contains(s.getPlanNo())) {
                isGray = true;
                break;
            }
        }
        return isGray;
    }


    /**
     * 组装轻资产待还信息
     *
     * @param grayPlanNosFuture
     * @param stagePlanDomBo
     * @param leftAmount
     * @param reduceInterestAmount
     * @return
     */
    private PendingRepaymentResp buildTTPendingRepaymentResp(Future<List<String>> grayPlanNosFuture, StagePlanDomBo stagePlanDomBo, Integer leftAmount, Integer reduceInterestAmount) {
        PendingRepaymentResp pendingRepaymentResp = new PendingRepaymentResp();

        // 是否置灰
        boolean isGray = isGray(grayPlanNosFuture, stagePlanDomBo);

        // 逾期天数（ExceedDays）要在RepayDate之前set，getLastPlanRepayDay()会将时间倒叙排列，逾期天数是要算最开始那笔还款时间
        Integer orderExceedDay = getOrderExceedDay(stagePlanDomBo.getStagePlanDomList().get(0));
        pendingRepaymentResp.setExceedDays(orderExceedDay);
        if (StageOrderStatus.THIRD_PAYING.name().equals(stagePlanDomBo.getOrderStatus())) {
            pendingRepaymentResp.setOrderStatus(StageOrderStatus.THIRD_PAYING.name());
            pendingRepaymentResp.setThirdPayStatus(true);
        } else {
            pendingRepaymentResp.setOrderStatus(orderExceedDay > 0 ? StageOrderStatus.EXCEED.name() : StageOrderStatus.LENDING.name());
        }

        if (stagePlanDomBo.isDownGrading()) {
            pendingRepaymentResp.setLeftAmount(stagePlanDomBo.getOrderPrincipal());
        } else {
            pendingRepaymentResp.setLeftAmount(leftAmount);
        }
        pendingRepaymentResp.setRepayDate(getLastPlanRepayDay(stagePlanDomBo.getStagePlanDomList()));

        pendingRepaymentResp.setReduceInterestAmount(reduceInterestAmount);
        pendingRepaymentResp.setTotalPrincipal(leftAmount);

        pendingRepaymentResp.setDownGrading(stagePlanDomBo.isDownGrading());
        pendingRepaymentResp.setOrderNo(stagePlanDomBo.getOrderNo());
        pendingRepaymentResp.setBusinessType(stagePlanDomBo.getAccountType());
        pendingRepaymentResp.setBank(stagePlanDomBo.getAssetBank());
        pendingRepaymentResp.setCreatedAt(stagePlanDomBo.getOrderCreatedAt());
        pendingRepaymentResp.setOrderPrincipal(stagePlanDomBo.getOrderPrincipal());
        pendingRepaymentResp.setProduct(stagePlanDomBo.getProduct());
        pendingRepaymentResp.setIsGray(isGray);
        return pendingRepaymentResp;

    }


    private Integer getOrderExceedDay(StagePlanDomBo.StagePlanDom stageOrder) {
        Integer exceedDay = 0;
        Date repayDate = stageOrder.getRepayDate();
        Integer days = LoandealUtils.getDiffDays(new Date(), repayDate);
        if (days < 0) {
            exceedDay = -days;
        }
        return exceedDay;
    }

    private List<String> getBusinessTypes(List<Map> accounts) {
        List<String> businessTypes = new ArrayList<>();
        if (!org.springframework.util.CollectionUtils.isEmpty(accounts)) {
            for (int i = 0; i < accounts.size(); i++) {
                businessTypes.add(accounts.get(i).get("businessType").toString());

            }
        }
        return businessTypes;
    }

    private Integer getTotalStage(String bank, String orderNo) {
        // 临时修复，非FOCUS_LOAN的都先走BG查询（理论上轻资产走docking查询，重资产走loan），目前先修复有问题的，后期调整
        if (commonService.isSeamless(bank)) {
            BankStageOrderBo bankGatewayOrder = getStageOrderFromBankGatewayDowngrading(bank, orderNo);
            return bankGatewayOrder == null ? null : bankGatewayOrder.getTotalStage();
        } else {
            GetStageOrdersReq getStageOrdersReq = new GetStageOrdersReq();
            getStageOrdersReq.setIncludePlan(false);
            getStageOrdersReq.setOrderNo(orderNo);
            getStageOrdersReq.setUid(ParameterThreadLocal.getUid());
            GetStageOrdersResp loanOrder = JSONObject.parseObject(JSONObject.toJSONString(loanStageOrderFeignClient.getStageOrders(
                    getStageOrdersReq.getUid(),
                    getStageOrdersReq.getOrderNo(),
                    null,
                    getStageOrdersReq.getCreationSerial(),
                    getStageOrdersReq.getIncludePlan(),
                    getStageOrdersReq.getAccountNo(),
                    getStageOrdersReq.getStatuses(),
                    getStageOrdersReq.getIncludeCardNo(),
                    getStageOrdersReq.getChannel()
            )), GetStageOrdersResp.class);
            return loanOrder.getOrderInfoList().get(0).getStage();
        }
    }

    private BankStageOrderBo getStageOrderFromBankGatewayDowngrading(String bank, String orderNo) {
        try {
            // 无缝模式的订单
            return getStageOrderFromBankGateway(bank, orderNo);
        } catch (Exception e) {
            log.warn("从bg获取订单详情失败，进入降级逻辑", e);
        }
        return null;
    }

    /**
     * 到bankGateWay查询订单信息
     *
     * @param bank
     * @param orderNo
     * @return
     */
    private BankStageOrderBo getStageOrderFromBankGateway(String bank, String orderNo) {
        try {
            String assetId = transLogService.getAssetIdByOrderNo(orderNo);
            GetStageOrderReq stageOrderReq = GetStageOrderReq.builder()
                    .bank(bank)
                    .uid(ParameterThreadLocal.getUid())
                    .orderNo(orderNo)
                    .assetId(assetId).build();
            return bankGatewayProxyService.getStageOrder(stageOrderReq);
        } catch (Exception e) {
            if (exceptionUtils.isClientException(e)) {
                throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG, e);
            } else {
                throw new CjjServerException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG, e);
            }
        }
    }

    /**
     * 获取最后还款日
     *
     * @param stagePlans
     * @return
     */
    private Date getLastPlanRepayDay(List<StagePlanDomBo.StagePlanDom> stagePlans) {
        stagePlans.sort((o1, o2) -> o2.getCurrStage() - o1.getCurrStage());
        return stagePlans.get(0).getRepayDate();
    }

    private String buildRemindInfo(String bizType, String bank, Integer reduceAmount) {
        boolean lightAsset = assetBankConfigService.isLightAssetBank(bank);
        if (lightAsset && configs.getLightAssetNotShowRemindInfoSwitch() != null && configs.getLightAssetNotShowRemindInfoSwitch() == 1) {
            return null;
        }
        List<String> specialAssetList = configs.getRemindInfoSpecialAssetList();
        boolean cashAndSpecialAsset = (cn.caijiajia.loanutil.enums.BusinessTypeEnum.CASH.name().equals(bizType) || cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.name().equals(bizType)) && CollectionUtils.isNotEmpty(specialAssetList) && StringUtils.isNotEmpty(bank) && specialAssetList.contains(bank);
        if (cashAndSpecialAsset) {
            return String.format(LoanProductConstants.CASH_SPECIAL_REMIND_INFO, TradeUtils.decimalFormatFromFen(reduceAmount));
        }
        return String.format(LoanProductConstants.CASH_NORMAL_REMIND_INFO, TradeUtils.decimalFormatFromFen(reduceAmount));
    }

    /**
     * 计算还款总金额
     *
     * @param stagePlans
     * @return
     */
    private Integer getTotalAmount(List<BankStagePlanBo> stagePlans) {
        Integer totalAmount = 0;
        for (BankStagePlanBo planBo : stagePlans) {
            if (!SeamlessConstans.SEAMLESS_STAGEPLAN_PAY_OFF.equals(planBo.getRepayStatusEnum())) {
                totalAmount += planBo.getTotalAmount();
            }
        }
        return totalAmount;
    }

    /**
     * 计算还款总金额，通过tradeorder返回的还款计划计算
     *
     * @param StagePlanDomList
     * @return
     */
    private Integer getTotalAmountFromTradeOrder(List<StagePlanDomBo.StagePlanDom> StagePlanDomList) {
        Integer totalAmount = 0;
        for (StagePlanDomBo.StagePlanDom stagePlanDom : StagePlanDomList) {
            if (cn.caijiajia.hbloandeal.common.enums.StagePlanStatus.LENDING.toString().equals(stagePlanDom.getPlanStatus())
                    || cn.caijiajia.hbloandeal.common.enums.StagePlanStatus.THIRD_PAYING.toString().equals(stagePlanDom.getPlanStatus())) {
                totalAmount += stagePlanDom.getLeftAmount();
            }
        }
        return totalAmount;
    }

    /**
     * 添加核销数据
     */
    private void addWriteOffOrder(List<PendingRepaymentResp> pendingRepayments) {
        //如果已经存在核销状态的订单就不去查loan补充核销订单了
        for (PendingRepaymentResp pendingRepaymentResp : pendingRepayments) {
            if (StageOrderStatus.WRITE_OFF.toString().equals(pendingRepaymentResp.getOrderStatus())
                    || StageOrderStatus.WRITING_OFF.toString().equals(pendingRepaymentResp.getOrderStatus())
                    || StageOrderStatus.SOLD.toString().equals(pendingRepaymentResp.getOrderStatus())) {
                return;
            }
        }
        GetStageOrdersReq req = new GetStageOrdersReq();
        req.setIncludePlan(true);
        req.setUid(ParameterThreadLocal.getUid());
        List<String> statusList = Lists.newArrayList();
        statusList.add(StageOrderStatus.WRITE_OFF.toString());
        statusList.add(StageOrderStatus.WRITING_OFF.toString());
        statusList.add(StageOrderStatus.SOLD.toString());
        StageOrdersResp ordersInfo = loanStageOrderFeignClient.getOrdersInfo(ParameterThreadLocal.getUid(), null, null, statusList, true, false);

        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            for (OrdersInfo orderInfo : ordersInfo.getOrdersInfoList()) {
                int writeOffAmount = 0;
                for (OrdersInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
                    if (planInfo.getLendStatus().equals(StagePlanStatus.WRITE_OFF.toString())
                            || planInfo.getLendStatus().equals(StagePlanStatus.WRITING_OFF.toString())
                            || planInfo.getLendStatus().equals(StagePlanStatus.SOLD.toString())) {
                        writeOffAmount = writeOffAmount + planInfo.getLeftAmount();
                    }
                }
                pendingRepayments.add(PendingRepaymentResp.builder().leftAmount(writeOffAmount)
                        .channel(orderInfo.getChannel())
                        .reduceInterestAmount(0)
                        .orderNo(orderInfo.getOrderNo())
                        .cusOrderNo(orderInfo.getCusOrderNo())
                        .createdAt(orderInfo.getCreatedAt())
                        .businessType(orderInfo.getBusinessType())
                        .principal(orderInfo.getPrincipal())
                        .orderStatus(orderInfo.getLendStatus())
                        .exceedDays(orderInfo.getExceedDay())
                        .thirdPayStatus(false)
                        .bank(orderInfo.getBank())
                        .orderPrincipal(orderInfo.getPrincipal())
                        .totalPrincipal(orderInfo.getPrincipal())
                        .firstInterestDate(orderInfo.getFirstInterestDate())
                        .isGray(true)
                        .product(orderInfo.getProduct())
                        .build());

            }
        }
    }


    private PendingRepayInfoResp.RepaymentItems buildRepaymentItems(PendingRepaymentResp resp, String orderConstant, PendingRepaymentTypeEnum pendingRepaymentTypeEnum, Map<String, TransLogLendExtendResp> loanDetailMap, List<String> combineOrderList) {

        String remindInfo = "";
        String bank = resp.getBank();
        String bankName = null;
        Boolean isGray = resp.getIsGray();
        //借款渠道
        String channel = resp == null ? null : resp.getChannel();
        String channelDesc = lpFunctions.getLendChannelDesc(channel);

        Integer amount = resp.getLeftAmount();
        String channelMsg = StringUtils.isEmpty(channelDesc) ? null : "<font color='#94685c'>借款渠道:" + channelDesc + "</font>";

        PendingRepayInfoResp.ColorVO deductType = null;

        if (PendingRepaymentTypeEnum.THIRTY_DAY.equals(pendingRepaymentTypeEnum)) {
            Integer days = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(resp.getRepayDate())).getDays();

            if (days > 0) {
                remindInfo = String.format(LoanProductConstants.NORMAL_REMIND_INFO, days);
            } else if (days == 0) {
                remindInfo = LoanProductConstants.TODAY_REPAY_INFO;
            } else {
                days = Days.daysBetween(new DateTime(resp.getRepayDate()), new DateTime()).getDays();
                remindInfo = String.format(LoanProductConstants.EXCEED_REMIND_INFO, days);
            }

            if (ProductEnum.ANY_REPAY.name().equals(resp.getProduct())) {
                if (resp.getReduceInterestAmount() != null && resp.getReduceInterestAmount() > 0) {
                    remindInfo = "已减免利息￥" + TradeUtils.fenInteger2YuanBigDecimal(resp.getReduceInterestAmount());
                }
                //随借随还版本控制 最后一期，30日待还 by gyk
                StagePlanResp stagePlanResp = loanStagePlanFeignClient.getRepayInfoStagePlan(resp.getPlanNo());
                Integer totalStage = getTotalStage(resp.getBank(), resp.getOrderNo());
                if (stagePlanResp.getStageNo().equals(totalStage) && !AppVersionConfig.supported(AppVersionEnum.REPAY_ANY, configs)) {
                    remindInfo = "请更新App进行还款";
                }
                deductType = PendingRepayInfoResp.ColorVO.builder()
                        .value("随借随还")
                        .color("#5fcdd3")
                        .build();
            }
        }
        if (PendingRepaymentTypeEnum.TOTAL.equals(pendingRepaymentTypeEnum)) {
            if (resp.getReduceInterestAmount() != null && resp.getReduceInterestAmount() > 0) {
                remindInfo = buildRemindInfo(resp.getBusinessType(), resp.getBank(), resp.getReduceInterestAmount());
            }
            if (StageOrderStatus.EXCEED.toString().equals(resp.getOrderStatus()) && resp.getExceedDays() != null) {
                remindInfo = String.format(LoanProductConstants.EXCEED_REMIND_INFO, resp.getExceedDays());
            }

            if (ProductEnum.ANY_REPAY.name().equals(resp.getProduct())) {
                if (resp.getReduceInterestAmount() != null && resp.getReduceInterestAmount() > 0) {
                    remindInfo = buildRemindInfo(resp.getBusinessType(), resp.getBank(), resp.getReduceInterestAmount());
                }
                if (!AppVersionConfig.supported(AppVersionEnum.REPAY_ANY, configs)) {
                    remindInfo = "请更新App进行还款";
                }
                deductType = PendingRepayInfoResp.ColorVO.builder()
                        .value("随借随还")
                        .color("#5fcdd3")
                        .build();
            }
            if (StageOrderStatus.SOLD.name().equals(resp.getOrderStatus())
                    || StageOrderStatus.WRITING_OFF.name().equals(resp.getOrderStatus())
                    || StageOrderStatus.WRITE_OFF.name().equals(resp.getOrderStatus())) {
                remindInfo = LoanProductConstants.SOLD_REMIND_INFO;
            }
        }

        // 无缝模式需要展示合作方
        if (commonService.isSeamless(bank)) {
            bankName = assetBankConfigService.getBankName(bank);
        }
        //需要显示资方的名称
        if (configs.getBillShowBankNameList() != null && configs.getBillShowBankNameList().contains(bank)) {
            bankName = assetBankConfigService.getBankName(bank);
        }

        if (resp.isThirdPayStatus()) {
            remindInfo = LoanProductConstants.THIRD_PAYING_INFO;
        }

        return PendingRepayInfoResp.RepaymentItems.builder()
                .detailUrl(loanDetailMap.get(resp.getOrderNo()) == null ? null : loanDetailMap.get(resp.getOrderNo()).getLoanDetailUrl())
                .amount(amount)
                .amountStr(resp.isDownGrading() ? "¥--" : "¥" + MoneyUtil.decimalFormatForYuan(amount))
                .cusOrderNo(StringUtils.isEmpty(resp.getCusOrderNo()) ? resp.getOrderNo() : resp.getCusOrderNo())
                .createdAt(new DateTime(resp.getCreatedAt()).toString("yyyy.MM.dd"))
                .orderId(PendingRepaymentTypeEnum.TOTAL.equals(pendingRepaymentTypeEnum) ? resp.getOrderNo() : resp.getPlanNo())
                .orderNo(resp.getOrderNo())
                .orderInfo(String.format(orderConstant, df.format(resp.getOrderPrincipal() / 100.0)))
                .remindInfo(resp.isDownGrading() ? null : remindInfo)
                .businessType(resp.getBusinessType())
                .gray(resp.isDownGrading() ? true : isGray)
                .promptContent(resp.isDownGrading() ? "外部系统异常，暂无法为您提供订单查询及还款功能，请稍后尝试。" : null)
                .fundParty(bankName) // 资金方
                .channel(channelMsg)//借款渠道
                .deductType(deductType)
                .zaimiNewFlag(false)
                .build();
    }


    /**
     * 分类组装信息组
     *
     * @param pendingRepaymentResps
     * @param pendingRepaymentTypeEnum
     * @param accounts
     * @param loanDetailMap
     * @param combineOrderList
     * @return
     */
    private List<PendingRepayInfoResp.RepaymentGroups> buildPendingGroups(List<PendingRepaymentResp> pendingRepaymentResps, PendingRepaymentTypeEnum pendingRepaymentTypeEnum, List<Map> accounts, Map<String, TransLogLendExtendResp> loanDetailMap, List<String> combineOrderList) {

        List<PendingRepayInfoResp.RepaymentGroups> groups = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> btItems = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> ctItems = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> cashItems = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> hlItems = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> blItems = Lists.newArrayList();
        List<PendingRepayInfoResp.RepaymentItems> impItems = Lists.newArrayList();

        Integer btAmount = 0;
        Integer ctAmount = 0;
        Integer cashAmount = 0;
        Integer hlAmount = 0;
        Integer blAmount = 0;
        Integer impAmount = 0;

        if (CollectionUtils.isNotEmpty(pendingRepaymentResps)) {
            for (PendingRepaymentResp pendingRepaymentResp : pendingRepaymentResps) {
                switch (BizTypeCode.valueOf(pendingRepaymentResp.getBusinessType())) {
                    case BALANCE_TRANSFER:
                    case TRAFFIC_TRANSFER:
                        btAmount += pendingRepaymentResp.getLeftAmount();
                        btItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.BT_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    case CREDIT_TRANSACTION:
                        ctAmount += pendingRepaymentResp.getLeftAmount();
                        ctItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.CT_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    case CASH:
                    case TT_CASH:
                        cashAmount += pendingRepaymentResp.getLeftAmount();
                        cashItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.CASH_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    case HUGE_LOAN:
                        hlAmount += pendingRepaymentResp.getLeftAmount();
                        hlItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.HUGE_LOAN_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    case BUSINESS_LOAN:
                        blAmount += pendingRepaymentResp.getLeftAmount();
                        blItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.HUGE_LOAN_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    case HB_IMPREST:
                        impAmount += pendingRepaymentResp.getLeftAmount();
                        impItems.add(buildRepaymentItems(pendingRepaymentResp, LoanProductConstants.HUGE_LOAN_ORDER_INFO, pendingRepaymentTypeEnum, loanDetailMap, combineOrderList));
                        break;
                    default:
                        throw new CjjClientException();
                }
            }

            Map<String, String> bizTypeNameConfig = configs.getBizTypeNameConfig();
            List<String> businessTypes = getBusinessTypes(accounts);
            if (businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.BALANCE_TRANSFER.toString()) && btAmount > 0) {
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(bizTypeNameConfig.get(BizTypeCode.BALANCE_TRANSFER.name()))
                        .repaymentItems(btItems)
                        .repaymentAmount(df.format(btAmount / 100.0))
                        .build());
            }
            if (businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.CREDIT_TRANSACTION.toString()) && ctAmount > 0) {
                ctItems.forEach(repaymentItem -> repaymentItem.setZaimiNewFlag(zaimiRepaymentService.zaimiNewFlag(repaymentItem.getOrderNo())));
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(lpFunctions.changeCtTitle(bizTypeNameConfig.get(BizTypeCode.CREDIT_TRANSACTION.name()), false))
                        .repaymentItems(ctItems)
                        .repaymentAmount(df.format(ctAmount / 100.0))
                        .build());
            }
            if ((businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.CASH.toString())
                    || businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.TT_CASH.toString())) && cashAmount > 0) {
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(bizTypeNameConfig.get(BizTypeCode.CASH.name()))
                        .repaymentItems(cashItems)
                        .repaymentAmount(df.format(cashAmount / 100.0))
                        .build());
            }
            if (businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.HUGE_LOAN.toString()) && hlAmount > 0) {
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(bizTypeNameConfig.get(BizTypeCode.HUGE_LOAN.name()))
                        .repaymentItems(hlItems)
                        .repaymentAmount(df.format(hlAmount / 100.0))
                        .build());
            }
            if (businessTypes.contains(cn.caijiajia.loanutil.enums.BusinessTypeEnum.BUSINESS_LOAN.toString()) && blAmount > 0) {
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(bizTypeNameConfig.get(BizTypeCode.BUSINESS_LOAN.name()))
                        .repaymentItems(blItems)
                        .repaymentAmount(df.format(blAmount / 100.0))
                        .build());
            }
            if (businessTypes.contains(BusinessTypeEnum.HB_IMPREST.toString()) && impAmount > 0) {
                groups.add(PendingRepayInfoResp.RepaymentGroups.builder()
                        .groupName(bizTypeNameConfig.get(BizTypeCode.HB_IMPREST.name()))
                        .repaymentItems(impItems)
                        .repaymentAmount(df.format(impAmount / 100.0))
                        .build());
            }
        }

        return groups;
    }

}