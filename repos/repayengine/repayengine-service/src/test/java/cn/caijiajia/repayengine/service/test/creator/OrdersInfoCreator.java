package cn.caijiajia.repayengine.service.test.creator;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.service.test.entity.TestStageOrderInfo;
import cn.caijiajia.repayengine.service.test.utils.NumberUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

import static cn.caijiajia.repayengine.util.NumberUtils.intValue;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
public class OrdersInfoCreator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");


    /**
     * 创建 loancore 订单对象入口
     */
    public static OrdersInfo createStageOrder(TestStageOrderInfo stageOrderInfo) {
        StageOrderItem stageOrderItem = StageOrderItem.builder()
                .uid(stageOrderInfo.getUserInfo().getUid())
                .totalStage(stageOrderInfo.getTotalStage())
                .stageOrderNo(genStageOrderNo(ObjectUtils.defaultIfNull(stageOrderInfo.getStagePrefix(), "BT")))
                .assetBank(stageOrderInfo.getAssetBank())
                .assetId(stageOrderInfo.getAssetId())
                .excludeWarrantyFee(stageOrderInfo.isExcludeWarrantyFee())
                .build();
        return createOrdersInfo(stageOrderItem);
    }

    /**
     * 构建订单信息
     *
     * @param stageOrderItem
     * @return
     */
    private static OrdersInfo createOrdersInfo(StageOrderItem stageOrderItem) {
        List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();
        for (int stageNo = 1; stageNo <= stageOrderItem.getTotalStage(); stageNo++) {
            planInfoList.add(createPlanInfo(stageNo, stageOrderItem));
        }

        return OrdersInfo.builder()
                .exceedStatus("M0")
                .annualFeeRate(new BigDecimal("23.99"))
                .uid(stageOrderItem.getUid())
                .orderNo(stageOrderItem.getStageOrderNo())
                .stage(stageOrderItem.getTotalStage())
                .principal(planInfoList.stream().mapToInt(OrdersInfo.PlanInfo::getPrincipal).sum())
                .orderAmount(planInfoList.stream().mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum())
                .firstInterestDate(new Date())
                .product(ProductEnum.ANY_REPAY.name())
                .businessType(BusinessTypeEnum.BALANCE_TRANSFER.name())
                .bank(stageOrderItem.getAssetBank().name())
                .assetId(stageOrderItem.getAssetId())
                .channel("APP")
                .planInfoList(planInfoList)
                .accountNo(IDUtils.genUUID())
                .build();
    }

    /**
     * 构建分期信息
     *
     * @param stageNo
     * @param stageOrderItem
     * @return
     */
    private static OrdersInfo.PlanInfo createPlanInfo(int stageNo, StageOrderItem stageOrderItem) {
        Map<ComponentsEnum, RepayComponentInfo> componentMap = genRepayComponentInfo(100000, stageOrderItem.isExcludeWarrantyFee());
        OrdersInfo.PlanInfo planInfo = OrdersInfo.PlanInfo.builder()
                .exceedStatus("M0")
                .stagePlanNo(stageOrderItem.getStageOrderNo() + NumberUtil.toStringWithLength(stageOrderItem.getTotalStage(), 2) + NumberUtil.toStringWithLength(stageNo, 2))
                .stageNo(stageNo)
                .repaymentDate(DateUtils.addDays(new Date(), stageNo * 30 + 5))
                .build();
        planInfo.setPrincipal(calcPlanComponentInfo(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setFee(calcPlanComponentInfo(ComponentsEnum.FEE, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setWarrantyFee(calcPlanComponentInfo(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setLateFee(calcPlanComponentInfo(ComponentsEnum.LATE_FEE, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setInterest(calcPlanComponentInfo(ComponentsEnum.INTEREST, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setPrepaymentFee(calcPlanComponentInfo(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getTotalAmount, componentMap));
        planInfo.setCompoundInterest(calcPlanComponentInfo(ComponentsEnum.COMPOUND_INTEREST, RepayComponentInfo::getTotalAmount, componentMap));

        planInfo.setLeftPrincipal(calcPlanComponentInfo(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftFee(calcPlanComponentInfo(ComponentsEnum.FEE, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftWarrantyFee(calcPlanComponentInfo(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftLateFee(calcPlanComponentInfo(ComponentsEnum.LATE_FEE, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftInterest(calcPlanComponentInfo(ComponentsEnum.INTEREST, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftPrepaymentFee(calcPlanComponentInfo(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setLeftCompoundInterest(calcPlanComponentInfo(ComponentsEnum.COMPOUND_INTEREST, RepayComponentInfo::getLeftAmount, componentMap));
        planInfo.setAmount(componentMap.values().stream()
                .filter(item -> item.getComponentsEnum() != ComponentsEnum.AMOUNT)
                .mapToInt(RepayComponentInfo::getTotalAmount)
                .sum());
        planInfo.setLeftAmount(componentMap.values().stream()
                .filter(item -> item.getComponentsEnum() != ComponentsEnum.AMOUNT)
                .mapToInt(RepayComponentInfo::getLeftAmount)
                .sum());
        return planInfo;
    }

    /**
     * 随机生成订单的各个成分信息
     */
    private static void genRepayComponentInfo(ComponentsEnum componentsEnum, int amount, Map<ComponentsEnum, RepayComponentInfo> map) {
        switch (componentsEnum) {
            case MERCHANT_FEE:
            case AMOUNT:
                return;
            default:
                map.put(componentsEnum, genRepayComponentInfo(componentsEnum, amount));
        }
    }

    /**
     * 随机生成订单的各个成分信息
     */
    private static RepayComponentInfo genRepayComponentInfo(ComponentsEnum componentsEnum, int amount) {
        if (componentsEnum == ComponentsEnum.PRINCIPAL) {
            return RepayComponentInfo.builder()
                    .componentsEnum(componentsEnum)
                    .totalAmount(amount)
                    .leftAmount(amount)
                    .build();
        }
        int subAmount = amount / 10;
        int bound = subAmount / 10;

        int targetAmount = ThreadLocalRandom.current().nextInt(subAmount - bound, subAmount + bound);
        return RepayComponentInfo.builder()
                .componentsEnum(componentsEnum)
                .totalAmount(targetAmount)
                .leftAmount(targetAmount)
                .build();
    }

    /**
     * 根据订单号前缀随机生成订单号
     */
    private static String genStageOrderNo(String stageOrderNoPrefix) {
        return stageOrderNoPrefix + DATE_TIME_FORMATTER.format(LocalDate.now()) + NumberUtil.toStringWithLength(ThreadLocalRandom.current().nextInt(9999), 6);
    }

    /**
     * 计算并生成分期各成分信息
     */
    private static int calcPlanComponentInfo(ComponentsEnum componentsEnum, Function<RepayComponentInfo, Integer> function, Map<ComponentsEnum, RepayComponentInfo> componentMap) {
        RepayComponentInfo componentInfo = componentMap.get(componentsEnum);
        if (componentInfo == null) {
            return 0;
        }
        return intValue(function.apply(componentInfo));
    }

    /**
     * 随机生成订单的各个成分信息
     */
    private static Map<ComponentsEnum, RepayComponentInfo> genRepayComponentInfo(int totalAmount, boolean excludeWarrantyFee) {
        Map<ComponentsEnum, RepayComponentInfo> map = Maps.newHashMap();
        Arrays.stream(ComponentsEnum.values()).forEach(component -> {
            if (component == ComponentsEnum.WARRANTY_FEE && excludeWarrantyFee) {
                return;
            }
            genRepayComponentInfo(component, totalAmount, map);
        });
        return map;
    }

    @Builder
    @Getter
    @Setter
    private static class StageOrderItem {
        private String uid;
        private String stageOrderNo;
        private int totalStage;
        private BankEnum assetBank;
        private String assetId;
        private boolean excludeWarrantyFee;
    }
}
