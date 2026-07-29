package cn.caijiajia.accountingoperation.common.constants;

import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;
import org.assertj.core.util.Lists;

import java.util.*;

@Getter
@AllArgsConstructor
/**
 * 线下还款FINISHED表示入账成功
 * 调账工单APPROVED表示工单结案，FINISHED表示调账成功
 */
public enum WorkOrderStatusEnum {
    PENDING("001", "初始状态", "PENDING"), // 工单的初始状态，此时的分期已经上锁try
    APPROVING("002", "审核中状态", "APPROVING"),
    HALTED("003", "", "HALTED"), // 因为分期计划是 third paying 而被暂停
    FINISHED("004", "工单结案后续操作成功状态", "FINISHED"), // 工单入账成功
    REJECTED("005", "工单踢退状态", "REJECTED"), // 新工单系统踢退即是结案
    CLOSED("006", "工单关闭状态", "CLOSED"), // 工单关闭(踢退关闭，逾期关闭等其他异常关闭)，此时分期已经解锁cancel
    EXPIRED("007", "工单过期状态", "EXPIRED"), // 工单过期状态
    EXCEPTION("008", "工单操作异常状态", "EXCEPTION"), // 入账失败状态，发单失败，工单校验失败
    SUCCESS("009", "工单结案状态", "SUCCESS"), // 工单结案状态可以入账
    PART_FINISHED("010", "工单结案后续操作部分成功", "PART_FINISHED"), // 工单结案状态可以入账
    APPROVED("011","已经审批","APPROVED"),
    // 失败状态，这里预约线下还款对提交RE失败后，对工单置为FAIL状态（积分工单也会用到该状态）
    FAIL("012","失败","FAIL"),
    ;
    private String code;
    private String name;
    private String bizName;

    public static Set<String> SUCCESS_SET = Sets.newHashSet(WorkOrderStatusEnum.SUCCESS.name(),WorkOrderStatusEnum.FINISHED.name());
    public static Set<String> FAIL_SET = Sets.newHashSet(WorkOrderStatusEnum.REJECTED.name(),WorkOrderStatusEnum.CLOSED.name(),
            WorkOrderStatusEnum.EXPIRED.name(),WorkOrderStatusEnum.EXCEPTION.name());

    public static List<String> PROCESS_SET = Lists.newArrayList(WorkOrderStatusEnum.PENDING.name(),
            WorkOrderStatusEnum.APPROVING.name(), WorkOrderStatusEnum.HALTED.name(),
            WorkOrderStatusEnum.SUCCESS.name(),WorkOrderStatusEnum.APPROVED.name());

    /**
     * 积分工单使用到的状态-下拉框
     */
    public static Map<String, String> POINT_STATUS_OPTION = new HashMap<>();
    /**
     * 积分工单不使用到的状态
     */
    public static List<String> NO_POINT_STATUS_OPTION = Lists.newArrayList(WorkOrderStatusEnum.HALTED.name(),
            WorkOrderStatusEnum.CLOSED.name(), WorkOrderStatusEnum.APPROVED.name());

    /**
     * 客户纬度调账-使用中额度-状态
     */
    public static List<String> CUSTOMER_STATUS_LIST = Lists.newArrayList(APPROVING.getBizName(), FINISHED.getBizName(), PART_FINISHED.getBizName());

    /**
     * 客户纬度调账-已使用额度-状态
     */
    public static List<String> CUSTOMER_USED_STATUS_LIST = Lists.newArrayList(FINISHED.getBizName(), PART_FINISHED.getBizName());

    /**
     * 调账成功终态
     */
    public static List<String> SUCCESS_STATUS = Lists.newArrayList(FINISHED.getBizName(), PART_FINISHED.getBizName());

    static {
        Arrays.stream(WorkOrderStatusEnum.values())
                .filter(workOrderStatusEnum ->  !NO_POINT_STATUS_OPTION.contains(workOrderStatusEnum.name()))
                .forEach(demoEnum -> POINT_STATUS_OPTION.put(demoEnum.name(), demoEnum.getName()));
    }



    public static WorkOrderStatusEnum getEnumByBizName(String bizName) {
        List<WorkOrderStatusEnum> enumList = EnumUtils.getEnumList(WorkOrderStatusEnum.class);
        for (WorkOrderStatusEnum workOrderStatusEnum : enumList) {
            if (workOrderStatusEnum.getBizName().equals(bizName)) {
                return workOrderStatusEnum;
            }
        }

        return null;
    }
}
