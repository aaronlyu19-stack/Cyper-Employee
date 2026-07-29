package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/6/11
 * time 下午7:18
 *
 * @author lilongsheng
 */
@Getter
@AllArgsConstructor
public enum AccountAdjustReasonEnum {
    COMPLAINT("001", "客户抱怨", "COMPLAINT"),
    CONSULTATION("002", "催收协商", "CONSULTATION"),
    REDUCTION("003", "员工减免", "REDUCTION"),
    TEST("004", "员工测试", "TEST");

    private String code;
    private String name;
    private String bizName;
}
