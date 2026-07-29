package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/9/16
 * time 下午4:27
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum PaymentTypeEnum {
    OFFLINE("001", "线下主动缴款", "OFFLINE"),

    REJECTED("002", "系统入账踢退缴款", "REJECTED"),

    POLICE("003", "公安局执行款", "POLICE"),

    COURT("004", "法院执行款", "COURT"),

    UNION_PAY("005", "银联代扣差错缴款", "UNION_PAY");

    private String code;

    private String name;

    private String bizName;
}
