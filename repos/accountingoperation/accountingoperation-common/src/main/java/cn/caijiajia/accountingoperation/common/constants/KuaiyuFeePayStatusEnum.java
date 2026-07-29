package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/11/8
 * time 下午5:42
 *
 * @author lilongsheng
 */

@Getter
@AllArgsConstructor
public enum KuaiyuFeePayStatusEnum {
    //      * 扣费状态 1-服务费初始化，2-服务费扣费中，3-服务费扣费成功，4-服务费扣费失败，5-当天扣费失败，6-线下还款成功，7-扣费处理中
    INIT("001", "服务费初始化", "INIT"),
    PAYING_SERVICE("002", "服务费扣费中", "PAYING_SERVICE"),
    SUCCESS("003", "服务费扣费成功", "SUCCESS"),
    FAIL("004", "当天扣费失败", "FAIL"),
    FAIL_TODAY("005", "快鱼服务费", "FAIL_TODAY"),
    SUCCESS_OFFLINE("006", "线下还款成功", "SUCCESS_OFFLINE"),
    PAYING_FEE("007", "扣费处理中", "PAYING_FEE"),
    OTHER("008", "其他未标注状态", "OTHER");

    private String code;
    private String name;
    private String bizName;
}
