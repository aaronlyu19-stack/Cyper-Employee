package cn.caijiajia.accountingoperation.constant.log;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: log监控枚举配置
 * @author: xiajiyun
 * @createDate:
 */
public enum AoLogMonitorEnum implements IEnum<String> {


    OLD_OFFLINE_REPAY_SUBMIT_RE_FAIL("old_offline_repay_submit_re_fail", "线下还款工单-提交RE还款异常"),
    ACCOUNT_ADJUST_AUTO_PLAN("account_adjust_auto_plan", "约定期内未还款自动调增-异常"),
    PUSH_TAG_FAIL_ERROR("log_moniter_push_tag_fial", "打标推送失败"),
    CHARGE_UP_ACCOUNT("charge_up_account","挂帐金额超限"),
    CMB_ACCOUNT_EMPTY("cmb_account_empty","招行(0402)_数禾在规定时间内无出金记录"),
    CMB_BACK_UP_ACCOUNT_EMPTY("cmb_back_up_account_empty","招行(0109)_数禾在规定时间内无出金记录"),
    COMPENSATION_REFUND_RE_FAIL("compensation_refund_re_fail","补偿退款工单-提交RE退款失败")
    ;

    // key必须要小写
    private final String value;
    private final String desc;


    AoLogMonitorEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }


    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public String getValue() {
        return value;
    }


    @Override
    public boolean matches(String value) {
        if (null == value) {
            return false;
        }
        return Objects.equals(value, getValue());
    }

    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }


    private static Map<String, AoLogMonitorEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(AoLogMonitorEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static AoLogMonitorEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }



}
