package cn.caijiajia.repayengine.service.test.mock.feecalculator;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.req.*;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.mockito.Mockito;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author lujie
 * @date 2021/3/30
 */
public class FeeCalculatorRepayTrialV3Mock {

    private FeeCalculatorRepayTrialV3Mock() {
    }

    //随机的优惠券抵扣金额，对于一次试算，所有优惠券、所有订单的的抵扣金额一致
    //private static final int couponReduceAmount = new Random().nextInt(15);
    private static final int couponReduceAmount = 10;

    /**
     * 分期制还款试算Mock
     *
     * @param repayTrialFeignClientV3 被Mock接口
     */
    public static void stab4Stage(RepayTrialFeignClientV3 repayTrialFeignClientV3) {
        Mockito.when(repayTrialFeignClientV3.repayTrial(Mockito.any())).thenAnswer(mock -> {
            RepaymentTrialReqV3 repaymentTrialReqV3 = mock.getArgument(0);
            //构造 BY 订单维度的试算结果
            Map<String, RepaymentOrderResult> orderResultMap = convert2OriginStageOrderListByRepayTrialOrderRequest(repaymentTrialReqV3.getOrderList());
            //构造 BY 扣款单维度的试算结果
            List<RepaymentDetailByDeduct> repaymentDetailByDeductList = Lists.newArrayList();
            RepaymentTrialRespV3 repaymentTrialRespV3 = new RepaymentTrialRespV3();
            repaymentTrialRespV3.setRepayTrialConfigsMap(new JSONObject());
            repaymentTrialRespV3.setRepaymentDetailByDeducts(repaymentDetailByDeductList);
            repaymentTrialRespV3.setOrderResultMap(orderResultMap);

            return repaymentTrialRespV3;
        });
    }


    /**
     * 账期制还款试算Mock
     *
     * @param repayTrialFeignClientV3 被Mock接口
     */
    public static void stab4Bill(RepayTrialFeignClientV3 repayTrialFeignClientV3) {
        Mockito.when(repayTrialFeignClientV3.billRepayTrial(Mockito.any())).thenAnswer(mock -> {
            BillRepaymentTrialReq repayTrialRequest = mock.getArgument(0);
            //还款试算根据订单/分期信息Mock用户的试算结果，入账试算根据扣款单信息Mock用户的试算结果
            BillRepaymentTrialResp billRepaymentTrialResp = CollectionUtils.isEmpty(repayTrialRequest.getTrialDeducts()) ? buildRepayTrialResp4Bill(repayTrialRequest) : buildIncomeTrialResp4Bill(repayTrialRequest);
            return billRepaymentTrialResp;
        });
    }


    /**
     * 还款试算根据订单/分期信息Mock用户的试算结果
     *
     * @param repayTrialRequest 还款试算请求对象
     * @return BillRepaymentTrialResp
     */
    private static BillRepaymentTrialResp buildRepayTrialResp4Bill(BillRepaymentTrialReq repayTrialRequest) {
        RepayCoupon noneRepayCoupon = RepayCoupon.builder().couponType(CouponTypeEnum.NONE).leftValue(0).maxValue(0).build();
        repayTrialRequest.setCoupons(ObjectUtils.defaultIfNull(repayTrialRequest.getCoupons(), Lists.newArrayList(noneRepayCoupon)));
        //原始订单信息转换，不使用优惠券的情况
        Map<String, RepaymentOrderResult> originStageOrderMap = convert2OriginStageOrderListByRepayTrialOrderRequest(repayTrialRequest.getOrderList());
        //构建还款试算返回报文
        return BillRepaymentTrialResp.builder().couponRepaymentTrialResps(buildCouponRepaymentTrialRespList(repayTrialRequest, originStageOrderMap)).build();
    }

    /**
     * 入账试算根据扣款单信息Mock用户的试算结果
     *
     * @param repayTrialRequest 还款试算请求对象
     * @return BillRepaymentTrialResp
     */
    private static BillRepaymentTrialResp buildIncomeTrialResp4Bill(BillRepaymentTrialReq repayTrialRequest) {
        RepayCoupon noneRepayCoupon = RepayCoupon.builder().couponType(CouponTypeEnum.NONE).leftValue(0).maxValue(0).build();
        repayTrialRequest.setCoupons(ObjectUtils.defaultIfNull(repayTrialRequest.getCoupons(), Lists.newArrayList(noneRepayCoupon)));
        //原始订单信息转换，不使用优惠券的情况
        Map<String, RepaymentOrderResult> originStageOrderMap = convert2OriginStageOrderListByRepayTrialOrderRequest(repayTrialRequest.getOrderList());
        //构建还款试算返回报文
        return BillRepaymentTrialResp.builder().couponRepaymentTrialResps(buildCouponRepaymentTrialRespList(repayTrialRequest, originStageOrderMap)).build();
    }


    /**
     * 构建还款试算返回报文，将每个优惠券的试算结果组合
     *
     * @param repayTrialRequest   还款试算请求对象
     * @param originStageOrderMap 还款试算请求对象中提交的订单信息
     * @return List<CouponRepaymentTrialResp>
     */
    private static List<CouponRepaymentTrialResp> buildCouponRepaymentTrialRespList(BillRepaymentTrialReq repayTrialRequest, Map<String, RepaymentOrderResult> originStageOrderMap) {
        return repayTrialRequest.getCoupons()
                .stream()
                .map(repayCouponItem -> CouponRepaymentTrialResp.builder().coupon(repayCouponItem).repaymentTrialRespV3(buildRepaymentTrialRespV3(repayTrialRequest, repayCouponItem, originStageOrderMap)).build())
                .collect(Collectors.toList());
    }

    /**
     * 构建优惠券试算结果明细
     *
     * @param repayTrialRequest   还款试算请求对象
     * @param repayCoupon         优惠券信息
     * @param originStageOrderMap 待试算的订单信息，By 订单号分组
     * @return RepaymentTrialRespV3
     */
    private static RepaymentTrialRespV3 buildRepaymentTrialRespV3(BillRepaymentTrialReq repayTrialRequest, RepayCoupon repayCoupon, Map<String, RepaymentOrderResult> originStageOrderMap) {
        //试算单为空,BY 订单维度构造随机的还款试算结果
        Map<String, RepaymentOrderResult> trialStageOrderMap = Maps.newHashMap();
        originStageOrderMap.forEach((k, v) -> {
            RepaymentOrderResult repayOrderResult = JSON.parseObject(JSON.toJSONString(v), RepaymentOrderResult.class);
            if (!CouponTypeEnum.NONE.equals(repayCoupon.getCouponType())) {
                repayOrderResult.setCouponReduceValue(couponReduceAmount);
                repayOrderResult.setRepayAmount(IntegerUtil.add(repayOrderResult.getRepayAmount(), -1 * couponReduceAmount));
            }
            trialStageOrderMap.put(k, repayOrderResult);
        });
        return RepaymentTrialRespV3.builder()
                .repayTrialConfigsMap(new JSONObject())
                .orderResultMap(trialStageOrderMap)
                .repaymentDetailByDeducts(buildRepayDetail(repayTrialRequest, trialStageOrderMap))
                .build();
    }

    /**
     * 构建还款试算单
     *
     * @param repayTrialRequest  还款试算请求对象
     * @param trialStageOrderMap 待试算的订单信息，By 订单号分组
     */
    private static List<RepaymentDetailByDeduct> buildRepayDetail(BillRepaymentTrialReq repayTrialRequest, Map<String, RepaymentOrderResult> trialStageOrderMap) {
        return CollectionUtils.isNotEmpty(repayTrialRequest.getTrialDeducts()) ? buildRandomRepayDetailDeductListByTrialDeduct(trialStageOrderMap, repayTrialRequest.getTrialDeducts()) : buildRandomRepayDetailDeductListByStageOrder(trialStageOrderMap);
    }

    /**
     * 构建试算单维度的试算结果
     *
     * @param orderResultMap 待试算的订单信息，By 订单号分组
     */
    private static List<RepaymentDetailByDeduct> buildRandomRepayDetailDeductListByStageOrder(Map<String, RepaymentOrderResult> orderResultMap) {
        List<RepaymentDetailByDeduct> repaymentDetailByDeductList = Lists.newArrayList();
        List<Integer> randomIntList = Lists.newArrayList(1, 2, 3, 2, 4, 2, 1, 3, 2, 4, 5, 6, 2, 5, 4, 6);
        AtomicInteger randomIntIndex = new AtomicInteger(0);
        //如果没有传试算单信息，则随机生成试算单信息用户后续拆分扣款单
        orderResultMap.values().forEach(stageOrderItem -> {
                    IncomeOrderTrialFeign incomeOrderTrialFeign = buildIncomeOrderTrialFeign(stageOrderItem);
                    if (randomIntIndex.get() >= randomIntList.size()) {
                        randomIntIndex.set(0);
                    }
                    if (randomIntList.get(randomIntIndex.getAndAdd(1)) % 2 == 0) {
                        RepaymentDetailByDeduct cashPayRepaymentDetailByDeduct = buildRepaymentDetailByDeduct(incomeOrderTrialFeign, stageOrderItem, TrialDeductTypeEnum.CASH_PAY);
                        repaymentDetailByDeductList.add(cashPayRepaymentDetailByDeduct);
                    } else {
                        RepaymentDetailByDeduct overPayRepaymentDetailByDeduct = buildRepaymentDetailByDeduct(incomeOrderTrialFeign, stageOrderItem, TrialDeductTypeEnum.OVER_PAY);
                        repaymentDetailByDeductList.add(overPayRepaymentDetailByDeduct);
                    }
                }
        );
        return repaymentDetailByDeductList;
    }

    /**
     * 构建试算单维度的试算结果
     *
     * @param orderResultMap  待试算的订单信息，By 订单号分组
     * @param trialDeductList 扣款单/试算单信息
     */
    private static List<RepaymentDetailByDeduct> buildRandomRepayDetailDeductListByTrialDeduct(Map<String, RepaymentOrderResult> orderResultMap, List<TrialDeduct> trialDeductList) {
        List<RepaymentDetailByDeduct> repaymentDetailByDeductList = Lists.newArrayList();
        //如果传递了扣款单信息，则说明是入账个试算，生成的试算单不多于请求参数
        List<IncomeOrderTrialFeign> incomeOrderTrialFeignList = Lists.newArrayList();
        for (TrialDeduct trialDeduct : trialDeductList) {
            orderResultMap.values().forEach(repaymentOrderResultItem -> {
                IncomeOrderTrialFeign incomeOrderTrialFeign = buildIncomeOrderTrialFeign(repaymentOrderResultItem);
                incomeOrderTrialFeignList.add(incomeOrderTrialFeign);
            });
            RepaymentDetailByDeduct repaymentDetailByDeduct = RepaymentDetailByDeduct.builder()
                    .bizSerial(trialDeduct.getBizSerial())
                    .couponUseAmount(trialDeduct.getTrialAmount())
                    .incomeOrder(1)
                    //此处类型默认全部是银行卡支付，入账时根据扣款单类型自行处理
                    .type(TrialDeductTypeEnum.CASH_PAY)
                    .repaymentOrderInfos(incomeOrderTrialFeignList)
                    .build();
            repaymentDetailByDeductList.add(repaymentDetailByDeduct);
        }
        return repaymentDetailByDeductList;
    }


    /**
     * 构造BY订单维度的试算信息
     *
     * @param repayTrailOrderV3List 还款试算请求对象中提交的订单信息列表
     */
    private static Map<String, RepaymentOrderResult> convert2OriginStageOrderListByRepayTrialOrderRequest(List<RepaymentOrderV3> repayTrailOrderV3List) {
        //原始订单信息转换结果
        Map<String, RepaymentOrderResult> originStageOrderMap = Maps.newHashMap();

        //按照待试算订单号分组,分组结果BY订单维度
        Map<String, List<RepaymentOrderV3>> repayTrailStageOrderV3Map = repayTrailOrderV3List.stream().collect(Collectors.groupingBy(RepaymentOrderV3::getOrderNo));
        //按照待试算订单号分组,分组结果BY分期维度
        Map<String, List<RepaymentStagePlanV3>> repayTrailStagePlanV3Map = Maps.newHashMap();
        for (Map.Entry<String, List<RepaymentOrderV3>> entry : repayTrailStageOrderV3Map.entrySet()) {
            String key = entry.getKey();
            List<RepaymentOrderV3> value = entry.getValue();
            repayTrailStagePlanV3Map.put(key, value.stream().map(RepaymentOrderV3::getRepayStagePlanList).flatMap(Collection::stream).collect(Collectors.toList()));
        }

        //分期信息结构转换
        repayTrailStagePlanV3Map.forEach((k, v) -> {
            //获取待处理订单的随机的一个分期号
            String anyStagePlanNo = v.stream().findAny().orElse(RepaymentStagePlanV3.builder().build()).getStagePlanNo();
            //通过分期号规则截取订单总期数
            int totalStage = Integer.parseInt(anyStagePlanNo.substring(anyStagePlanNo.length() - 4, anyStagePlanNo.length() - 2));
            //转换分期信息结构
            List<RepaymentPlanResult> repaymentPlanResultList = convert2OriginStagePlanListByRepayTrialOrderRequest(k, v);
            RepaymentOrderResult repaymentOrderResult = RepaymentOrderResult.builder()
                    .orderNo(k)
                    .totalStage(totalStage)
                    .earlySettleType(v.size() == totalStage ? EarlySettleTypeEnum.ALL_EARLY_SETTLE : EarlySettleTypeEnum.NOT_EARLY_SETTLE)
                    .repaymentPlanResults(repaymentPlanResultList)
                    .repayAmount(repaymentPlanResultList.stream().mapToInt(RepaymentPlanResult::getRepayAmount).sum())
                    .couponReduceValue(0)
                    .build();
            originStageOrderMap.put(k, repaymentOrderResult);
        });
        return originStageOrderMap;
    }

    /**
     * 构造BY分期维度的试算信息
     *
     * @param stageOrderNo             订单号
     * @param repaymentStagePlanV3List 需要试算的分期信息列表
     */
    private static List<RepaymentPlanResult> convert2OriginStagePlanListByRepayTrialOrderRequest(String stageOrderNo, List<RepaymentStagePlanV3> repaymentStagePlanV3List) {
        List<RepaymentPlanResult> originStagePlanList = Lists.newArrayList();

        OrdersInfo ordersInfo = DataStoreUtil.getOrdersInfoByStageOrderNo(stageOrderNo);
        repaymentStagePlanV3List.forEach(repaymentStagePlanV3 -> {
            OrdersInfo.PlanInfo stagePlanInfo = getStagePlanInfoByStagePlanNo(ordersInfo, repaymentStagePlanV3.getStagePlanNo());
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();
            AdjustAmountInfoBo amountAdjustAmountInfoBo = AdjustAmountInfoBo.builder().changeValue(stagePlanInfo.getLeftAmount()).preLeftValue(stagePlanInfo.getLeftAmount()).postLeftValue(0).build();
            adjustAmountInfoBoMap.put(ComponentsEnum.AMOUNT, amountAdjustAmountInfoBo);
            RepaymentPlanResult repaymentPlanResult = RepaymentPlanResult.builder()
                    .stagePlanNo(repaymentStagePlanV3.getStagePlanNo())
                    .stageNo(repaymentStagePlanV3.getStageNo())
                    .amount(stagePlanInfo.getLeftAmount())
                    .leftAmount(stagePlanInfo.getLeftAmount())
                    .repayAmount(stagePlanInfo.getLeftAmount())
                    .stmtNo(stageOrderNo)
                    .planStatus(PlanStatusEnum.LENDING)
                    .adjustAmountInfoBo(adjustAmountInfoBoMap)
                    .build();
            originStagePlanList.add(repaymentPlanResult);
        });
        return originStagePlanList;
    }


    private static RepaymentDetailByDeduct buildRepaymentDetailByDeduct(IncomeOrderTrialFeign incomeOrderTrialFeign, RepaymentOrderResult repayStageOrder, TrialDeductTypeEnum trialDeductTypeEnum) {
        return RepaymentDetailByDeduct.builder()
                .bizSerial(UUID.randomUUID().toString())
                .couponUseAmount(repayStageOrder.getCouponReduceValue())
                .incomeOrder(new Random(100).nextInt(10))
                .type(trialDeductTypeEnum)
                .repaymentOrderInfos(Lists.newArrayList(incomeOrderTrialFeign))
                .build();
    }

    private static IncomeOrderTrialFeign buildIncomeOrderTrialFeign(RepaymentOrderResult repaymentOrderResultItem) {
        IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo(repaymentOrderResultItem.getOrderNo());
        incomeOrderTrialFeign.setStmtNo("202104");
        incomeOrderTrialFeign.setAmount(repaymentOrderResultItem.getRepayAmount());
        incomeOrderTrialFeign.setRepayAmount(repaymentOrderResultItem.getRepayAmount());
        incomeOrderTrialFeign.setEarlySettleAmount(0);
        incomeOrderTrialFeign.setLeftAmount(repaymentOrderResultItem.getRepayAmount());
        incomeOrderTrialFeign.setIncomePlanTrialList(buildIncomePlanTrialList(repaymentOrderResultItem));
        return incomeOrderTrialFeign;
    }


    private static List<IncomePlanTrialFeign> buildIncomePlanTrialList(RepaymentOrderResult repayOrderResult) {
        List<IncomePlanTrialFeign> incomePlanTrialFeignList = Lists.newArrayList();
        repayOrderResult.getRepaymentPlanResults().forEach(repaymentPlanResult -> {
            IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
            incomePlanTrialFeign.setTermId(repaymentPlanResult.getStagePlanNo());
            incomePlanTrialFeign.setTermNo(String.valueOf(repaymentPlanResult.getStageNo()));
            incomePlanTrialFeign.setStmtNo("202104");
            incomePlanTrialFeign.setLeftAmount(repaymentPlanResult.getLeftAmount());
            incomePlanTrialFeign.setRepayAmount(repaymentPlanResult.getRepayAmount());
            incomePlanTrialFeign.setAmount(repaymentPlanResult.getAmount());
            Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap = Maps.newHashMap();
            repaymentPlanResult.getAdjustAmountInfoBo().forEach((k, v) -> {
                AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = new AdjustAmountInfoBoFeign();
                BeanUtils.copyProperties(v, adjustAmountInfoBoFeign);
                adjustAmountInfoMap.put(k.name(), adjustAmountInfoBoFeign);
            });
            incomePlanTrialFeign.setAdjustAmountInfoMap(adjustAmountInfoMap);
            incomePlanTrialFeignList.add(incomePlanTrialFeign);
        });
        return incomePlanTrialFeignList;
    }


    private static OrdersInfo.PlanInfo getStagePlanInfoByStagePlanNo(OrdersInfo ordersInfo, String stagePlanNo) {
        return ordersInfo.getPlanInfoList().stream()
                .filter(planInfo -> stagePlanNo.equals(planInfo.getStagePlanNo()))
                .findFirst().orElse(OrdersInfo.PlanInfo.builder().leftAmount(ordersInfo.getOrderLeftAmount()).build());

    }
}
