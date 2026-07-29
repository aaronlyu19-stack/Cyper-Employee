package cn.caijiajia.repayengine.service.test.creator;

import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/22 11:24
 **/
public class BankStageOrderCreator {

    /**
     * 通过客户账订单信息转换为小贷+担保订单信息，含全部分期信息
     */
    public static BankStageOrderBo createBankStageOrderBo(OrdersInfo ordersInfo) {
        BankStageOrderBo bankStageOrderBo = createBankStageOrderBoWithOutStagePlanInfos(ordersInfo);
        bankStageOrderBo.setStagePlans(createBankStagePlanBoList(ordersInfo.getPlanInfoList()));
        return bankStageOrderBo;
    }

    /**
     * 通过客户账订单信息转换为小贷+担保订单信息，含指定分期信息
     */
    public static BankStageOrderBo createBankStageOrderBo(OrdersInfo ordersInfo, List<String> stagePlanNoList) {
        BankStageOrderBo bankStageOrderBo = createBankStageOrderBoWithOutStagePlanInfos(ordersInfo);
        bankStageOrderBo.setStagePlans(createBankStagePlanBoList(ordersInfo.getPlanInfoList(), stagePlanNoList));
        return bankStageOrderBo;
    }

    /**
     * 通过客户账订单信息转换为小贷+担保订单信息，不含分期信息
     */
    private static BankStageOrderBo createBankStageOrderBoWithOutStagePlanInfos(OrdersInfo ordersInfo) {
        BankStageOrderBo bankStageOrderBo = BankStageOrderBo.builder()
                .uid(ordersInfo.getUid())
                .orderNo(ordersInfo.getOrderNo())
                .build();
        return bankStageOrderBo;
    }

    /**
     * 通过客户账分期信息转换为小贷+担保分期信息，支持批量转换满足条件的分期
     */
    private static List<BankStagePlanBo> createBankStagePlanBoList(List<OrdersInfo.PlanInfo> planInfoList, List<String> stagePlanNoList) {
        List<BankStagePlanBo> bankStagePlanBoList = Lists.newArrayList();
        planInfoList.stream().filter(planInfo -> stagePlanNoList.contains(planInfo.getStagePlanNo()))
                .forEach(planInfo -> bankStagePlanBoList.add(createBankStagePlanBo(planInfo)));
        return bankStagePlanBoList;
    }

    /**
     * 通过客户账分期信息转换为小贷+担保分期信息，支持批量转换
     */
    private static List<BankStagePlanBo> createBankStagePlanBoList(List<OrdersInfo.PlanInfo> planInfoList) {
        List<BankStagePlanBo> bankStagePlanBoList = Lists.newArrayList();
        planInfoList.stream().forEach(planInfo -> {
            bankStagePlanBoList.add(createBankStagePlanBo(planInfo));
        });
        return bankStagePlanBoList;
    }


    /**
     * 通过客户账分期信息转换为小贷+担保分期信息
     */
    private static BankStagePlanBo createBankStagePlanBo(OrdersInfo.PlanInfo planInfo) {
        BankStagePlanBo bankStagePlanBo = BankStagePlanBo.builder()
                .stagePlanNo(planInfo.getStagePlanNo()).isClaim(Boolean.FALSE).build();
        return bankStagePlanBo;
    }

}
