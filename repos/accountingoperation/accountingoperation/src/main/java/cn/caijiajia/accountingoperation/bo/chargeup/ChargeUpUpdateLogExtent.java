package cn.caijiajia.accountingoperation.bo.chargeup;

import lombok.Getter;
import lombok.Setter;

/**
 * 挂帐修改日志扩展字段
 * @author xiayu
 */
@Setter
@Getter
public class ChargeUpUpdateLogExtent {

    /**
     * 工单号
     */
    private String workOrderNo;
    /**
     * 组织部门
     */
    private String department;
}
