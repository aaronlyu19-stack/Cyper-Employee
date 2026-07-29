package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.StageOrderReq;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/9
 */
@Slf4j
public class ComponentsEnumConverter {

    private static final RELog RE_LOG = RELog.of(log);

    private ComponentsEnumConverter() {
    }

    /**
     * 对于大地保险，此项填写完整
     * 注：大地保险无EARLY_SETTLE_FEE，传此值只为置为空
     */
    public static void assembleDeductBillExtInfo(DeductBillExtInfo extInfo, List<StagePlanRepayComponent> componentsEnumMap) {
        Map<ComponentsEnum, Integer> map = componentsEnumMap.stream()
                .map(StagePlanRepayComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(RepayComponentInfo::getComponentsEnum, Collectors.summingInt(RepayComponentInfo::getRepayAmount)));
        extInfo.setPrincipalAmount(intValue(map.get(ComponentsEnum.PRINCIPAL)));
        extInfo.setFeeAmount(intValue(map.get(ComponentsEnum.FEE)));
        extInfo.setWarrantyFeeAmount(intValue(map.get(ComponentsEnum.WARRANTY_FEE)));
        extInfo.setLateFeeAmount(intValue(map.get(ComponentsEnum.LATE_FEE)));
        extInfo.setInterestAmount(intValue(map.get(ComponentsEnum.INTEREST)));
        extInfo.setEarlySettleFee(intValue(map.get(ComponentsEnum.EARLY_SETTLE_FEE)));
        extInfo.setCompoundInterestAmount(intValue(map.get(ComponentsEnum.COMPOUND_INTEREST)));
    }

    public static Map<ComponentsEnum, Integer> parse(StageOrderReq req) {
        Map<ComponentsEnum, Integer> map = Maps.newHashMap();
        map.put(ComponentsEnum.PRINCIPAL, intValue(req.getPrincipal()));
        map.put(ComponentsEnum.FEE, intValue(req.getFee()));
        map.put(ComponentsEnum.WARRANTY_FEE, intValue(req.getWarrantyFee()));
        map.put(ComponentsEnum.LATE_FEE, intValue(req.getLateFee()));
        map.put(ComponentsEnum.INTEREST, intValue(req.getInterest()));
        map.put(ComponentsEnum.EARLY_SETTLE_FEE, intValue(req.getPrepaymentFee()));
        map.put(ComponentsEnum.COMPOUND_INTEREST, intValue(req.getCompoundInterest()));
        return map;
    }

    public static Map<ComponentsEnum, Integer> parse(RepayDetailBo.RepayDetailPlan req) {
        Map<ComponentsEnum, Integer> map = Maps.newHashMap();
        map.put(ComponentsEnum.PRINCIPAL, intValue(req.getPrinciple()));
        map.put(ComponentsEnum.FEE, intValue(req.getFee()));
        map.put(ComponentsEnum.WARRANTY_FEE, intValue(req.getWarrantyFee()));
        map.put(ComponentsEnum.LATE_FEE, intValue(req.getLateFee()));
        map.put(ComponentsEnum.INTEREST, intValue(req.getInterest()));
        map.put(ComponentsEnum.EARLY_SETTLE_FEE, intValue(req.getPrepaymentFee()));
        map.put(ComponentsEnum.COMPOUND_INTEREST, intValue(req.getCompoundInterest()));
        return map;
    }

    public static Map<ComponentsEnum, Integer> parse(DeductBillExtInfo req) {
        Map<ComponentsEnum, Integer> map = Maps.newHashMap();
        map.put(ComponentsEnum.PRINCIPAL, intValue(req.getPrincipalAmount()));
        map.put(ComponentsEnum.FEE, intValue(req.getFeeAmount()));
        map.put(ComponentsEnum.WARRANTY_FEE, intValue(req.getWarrantyFeeAmount()));
        map.put(ComponentsEnum.LATE_FEE, intValue(req.getLateFeeAmount()));
        map.put(ComponentsEnum.INTEREST, intValue(req.getInterestAmount()));
        map.put(ComponentsEnum.EARLY_SETTLE_FEE, intValue(req.getEarlySettleFee()));
        map.put(ComponentsEnum.COMPOUND_INTEREST, intValue(req.getCompoundInterestAmount()));
        return map;
    }

    public static void assemble(DeductBillExtInfo source, StageOrderReq target) {
        target.setPrincipal(source.getPrincipalAmount());
        target.setFee(source.getFeeAmount());
        target.setPrepaymentFee(source.getEarlySettleFee());
        target.setInterest(source.getInterestAmount());
        target.setLateFee(source.getLateFeeAmount());
        target.setWarrantyFee(source.getWarrantyFeeAmount());
        target.setCompoundInterest(source.getCompoundInterestAmount());
    }


    public static Map<ComponentsEnum, RepayComponentInfo> assembleDetailAmount(OrdersInfo.PlanInfo planInfo) {
        Map<ComponentsEnum, RepayComponentInfo> map = Maps.newHashMap();

        assembleTotalAmount(map, ComponentsEnum.AMOUNT, planInfo.getAmount());
        assembleTotalAmount(map, ComponentsEnum.PRINCIPAL, planInfo.getPrincipal());
        assembleTotalAmount(map, ComponentsEnum.FEE, planInfo.getFee());
        assembleTotalAmount(map, ComponentsEnum.WARRANTY_FEE, planInfo.getWarrantyFee());
        assembleTotalAmount(map, ComponentsEnum.LATE_FEE, planInfo.getLateFee());
        assembleTotalAmount(map, ComponentsEnum.INTEREST, planInfo.getInterest());
        assembleTotalAmount(map, ComponentsEnum.EARLY_SETTLE_FEE, planInfo.getPrepaymentFee());
        assembleTotalAmount(map, ComponentsEnum.COMPOUND_INTEREST, planInfo.getCompoundInterest());

        assembleLeftAmount(map, ComponentsEnum.AMOUNT, planInfo.getLeftAmount());
        assembleLeftAmount(map, ComponentsEnum.PRINCIPAL, planInfo.getLeftPrincipal());
        assembleLeftAmount(map, ComponentsEnum.FEE, planInfo.getLeftFee());
        assembleLeftAmount(map, ComponentsEnum.WARRANTY_FEE, planInfo.getLeftWarrantyFee());
        assembleLeftAmount(map, ComponentsEnum.LATE_FEE, planInfo.getLeftLateFee());
        assembleLeftAmount(map, ComponentsEnum.INTEREST, planInfo.getLeftInterest());
        assembleLeftAmount(map, ComponentsEnum.EARLY_SETTLE_FEE, planInfo.getLeftPrepaymentFee());
        assembleLeftAmount(map, ComponentsEnum.COMPOUND_INTEREST, planInfo.getLeftCompoundInterest());

        return map;
    }

    public static int intValue(Number value) {
        return NumberUtils.intValue(value);
    }

    private static void assembleTotalAmount(Map<ComponentsEnum, RepayComponentInfo> map, ComponentsEnum componentsEnum, Integer amount) {
        map.computeIfAbsent(componentsEnum, enumItem -> RepayComponentInfo.builder().componentsEnum(enumItem).totalAmount(amount).build());
        map.get(componentsEnum).setTotalAmount(NumberUtils.intValue(amount));
    }

    private static void assembleLeftAmount(Map<ComponentsEnum, RepayComponentInfo> map, ComponentsEnum componentsEnum, Integer amount) {
        map.computeIfAbsent(componentsEnum, enumItem -> RepayComponentInfo.builder().componentsEnum(enumItem).leftAmount(amount).build());
        map.get(componentsEnum).setLeftAmount(NumberUtils.intValue(amount));
    }
}
