package cn.caijiajia.fundcore.enums.monitor;

import cn.caijiajia.fundcore.util.LogMonitorUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @author MJC
 * @create 2022/3/17
 * @desc 日志 监控常量
 **/
@Getter
@AllArgsConstructor
public enum LogMonitorEnum {

    /**
     * 绑卡异常监控
     */
    BIND_CARD_FAIL("fundcore_log_monitor_bind_card_fail", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bank", getVal(objects, 0));
        map.put("failType", getVal(objects, 1));
        map.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
        return map;
    }),
    CREDIT_CHECK_WARN("fundcore_log_monitor_credit_warn", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        // uid，订单号，流水号，资方，场景，异常位
        map.put("uid", getVal(objects, 0));
        map.put("orderNO", getVal(objects, 1));
        map.put("bizSerial", getVal(objects, 2));
        map.put("bank", getVal(objects, 3));
        map.put("scene", getVal(objects, 4));
        map.put("sceneCode", getVal(objects, 5));
        map.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
        return map;
    }),

    /**
     * 小贷贷前查询风控审批结果日志监控
     */
    FOCUS_LOAN_XD_LOAN_FRONT("fundcore_log_monitor_focusLoanXd_loan_front", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", getVal(objects, 0));
        map.put("lawId", getVal(objects, 1));
        map.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
        return map;
    }),


    /**
     * 贷前审核结果通知小贷失败
     */
    FOCUS_LOAN_XD_CREDIT_NOTIFY_XD_FAIL("xd_credit_notify_xd_fail", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", getVal(objects, 0));
        map.put("creditScreen", getVal(objects, 1));
        return map;
    }),

    /**
     * 贷中审核结果通知小贷失败
     */
    FOCUS_LOAN_XD_LEND_NOTIFY_XD_FAIL("xd_lend_notify_xd_fail", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", getVal(objects, 0));
        return map;
    }),


    /**
     * 调额审核结果通知小贷失败
     */
    FOCUS_LOAN_XD_CREDIT_LIMIT_ADJUST_NOTIFY_XD_FAIL("xd_credit_limit_adjust_notify_fail", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", getVal(objects, 0));
        return map;
    }),

    /**
     * 小贷文件上传失败
     */
    FOCUS_LOAN_XD_FILE_UPLOAD_FAIL("xd_file_upload_fail", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", getVal(objects, 0));
        return map;
    }),

    /**
     * 小贷协议缺失
     */
    FOCUS_LOAN_XD_MISS_CONTRACT("xd_miss_contract", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", getVal(objects, 0));
        return map;
    }),

    /**
     * 放款结果与实际不一致，目前用于小贷与payment状态核对
     */
    FOCUS_LOAN_XD_LEND_RESULT_DISCREPANCY_BY_PAYMENT("xd_lend_result_discrepancy_by_payment", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", getVal(objects, 0));
        return map;
    }),

    /**
     * 还款结果与实际不一致，目前用于小贷与payment状态核对
     */
    FOCUS_LOAN_XD_REPAY_RESULT_DISCREPANCY_BY_PAYMENT("xd_repay_result_discrepancy_by_payment", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bizSerial", getVal(objects, 0));
        return map;
    }),

    /**
     * 联合贷放款试算异常告警
     */
    JOINT_LOAN_LEND_TRIAL_ERROR("joint_loan_lend_trial_error", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bizSerial", getVal(objects, 0));
        return map;
    }),

    /**
     * 联合贷放款试算异常告警
     */
    JOINT_LOAN_LEND_TRIAL_FAILED("joint_loan_lend_trial_failed", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bizSerial", getVal(objects, 0));
        return map;
    }),

    /**
     * 联合贷还款计划异常告警
     */
    JOINT_LOAN_REPAY_PLAN_ERROR("joint_loan_repay_plan_error", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bizSerial", getVal(objects, 0));
        return map;
    }),

    /**
     * 小贷真实放款调额失败
     */
    XD_LEND_ADJUST_LIMIT_ERROR("xd_lend_adjust_limit_error", (objects) -> {
        Map<String, Object> map = new HashMap<>();
        map.put("bizSerial", getVal(objects, 0));
        return map;
    }),

    ;

    private static String getVal(List<String> objects, int i) {
        if (objects.size() > i) {
            return objects.get(i);
        }
        return null;
    }

    private String bizKey;

    private Function<List<String>, Map<String, Object>> function;


}
