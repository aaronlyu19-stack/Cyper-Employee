package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.List;

/**
 * desc:
 * 金额类型
 * @author 1+7
 * @date 2024/8/18 6:25 PM
 */
@Getter
public enum ComponentAmountType {
    ORIG("原始"),
    SCHD("应还"),
    PAID("实还"),
    UNPAID("未还"),
    ADJUST("调整"),
    COUPON("优惠"),
    RETURN("退货"),
    OVER_PAY("溢缴"),
    /*
    * 应结
     */
    SCHD_ACL("应结"),
    /*
    * 返现
     */
    ORIG_REBATE("原始应返现"),
    SCHD_REBATE("应返现"),
    REBATED("实返现"),
    UNCHECK("不区分"),

    REFUND("应退"),
    REFUNDED("实退")
    ;

    private final String desc;

    ComponentAmountType(String desc) {
        this.desc = desc;
    }


    public static final List<ComponentAmountType> PAID_INCOME_TYPES = Lists.newArrayList(PAID, UNPAID);

}
