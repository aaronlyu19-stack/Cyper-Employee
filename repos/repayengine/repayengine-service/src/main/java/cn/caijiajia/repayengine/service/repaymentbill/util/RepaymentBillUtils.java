package cn.caijiajia.repayengine.service.repaymentbill.util;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/12/11
 */
public class RepaymentBillUtils {

    private RepaymentBillUtils() {
    }

    public static BaseRepaymentBill safetyBaseRepaymentBill(String targetRepaymentBillNo, List<BaseRepaymentBill> baseRepaymentBillList) {
        return baseRepaymentBillList.stream()
                .filter(item -> StringUtils.equals(targetRepaymentBillNo, item.getRepaymentBillNo()))
                .findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, targetRepaymentBillNo));
    }

    public static List<BaseRepaymentBill> getRepaymentBillListByBaseNo(String baseRepaymentBillNo, List<BaseRepaymentBill> baseRepaymentBillList) {
        return baseRepaymentBillList.stream()
                .filter(item -> StringUtils.equals(baseRepaymentBillNo, item.getRepaymentBillBaseNo()))
                .collect(Collectors.toList());
    }

    /**
     * 获取还款单下所有分期计划
     *
     * @param targetRepaymentBillNo
     * @param baseRepaymentBillList
     * @return
     */
    public static List<StagePlanItem> safetyBaseRepaymentBillStagePlanInfoList(String targetRepaymentBillNo, List<BaseRepaymentBill> baseRepaymentBillList) {
        BaseRepaymentBill baseRepaymentBill = baseRepaymentBillList.stream()
                .filter(item -> StringUtils.equals(targetRepaymentBillNo, item.getRepaymentBillNo()))
                .findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, targetRepaymentBillNo));

        List<StageOrderItem> stageOrderItemList = baseRepaymentBill.getStageOrderItemList();
        if (CollectionUtils.isEmpty(stageOrderItemList)) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }

        List<StagePlanItem> stagePlanItemList = stageOrderItemList.stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stagePlanItemList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND);
        }
        return stagePlanItemList;
    }

    /**
     * 获取当前基础还款单元数据对象
     * @param baseRepaymentBillNo
     * @param repaymentBillHandleList
     * @return
     */
    public static RepaymentBillHandleForDcp safetyBaseRepaymentBillHandle(String baseRepaymentBillNo, List<RepaymentBillHandleForDcp> repaymentBillHandleList) {
        return repaymentBillHandleList.stream()
                .filter(item -> StringUtils.equals(baseRepaymentBillNo, item.getRepaymentBillBaseNo()))
                .findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, baseRepaymentBillNo));
    }

    /**
     * 获取当前基础还款单元数据对象
     * @return
     */
    public static RepaymentBillHandleForDcp safetyRepaymentBillHandle(String repaymentBillNo, List<RepaymentBillHandleForDcp> repaymentBillHandleList) {
        return repaymentBillHandleList.stream()
                .filter(item -> StringUtils.equals(repaymentBillNo, item.getRepaymentBillNo()))
                .findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, repaymentBillNo));
    }
}
