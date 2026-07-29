package cn.caijiajia.hbloandeal.common.constants;

/**
 * @ClassName RepaymentErrorResponseConstants
 * @Description 还款对应错误响应
 * @Author wangzhenbin
 * @Date 2019/7/9 3:24 PM
 * @Version 1.0
 **/
public class RepaymentErrorResponseConstants {

    public static final int REPAY_NOT_IN_TERM_CODE = 8001;
    public static final String REPAY_NOT_IN_TERM_MSG = "请按顺序还款，如有分期计划在还款中状态，请稍后再试。";

    public static final int REPAY_GET_TRIAL_RESULT_FAILED_CODE = 8002;
    public static final String REPAY_GET_TRIAL_RESULT_FAILED_MSG = "获取还款试算结果失败";

    public static final int REPAY_CHECK_FAILED_CODE = 8003;
    public static final String REPAY_CHECK_FAILED_MSG = "还款校验不通过";

    public static final int STAGE_ORDER_NOT_EXIST_CODE = 8965;
    public static final String STAGE_ORDER_NOT_EXIST_MSG = "订单不存在";

    public static final Integer CONTROL_TRANSLOG_OPEN = 1;


}
