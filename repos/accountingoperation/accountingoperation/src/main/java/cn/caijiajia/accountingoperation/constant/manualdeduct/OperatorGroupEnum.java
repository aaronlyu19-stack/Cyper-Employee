package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @program: accountingoperation-parent
 * @description: 操作人员所属组
 * @author: moruihai
 * @create: 2021-08-11 15:24
 **/
@Getter
@AllArgsConstructor
public enum OperatorGroupEnum {
    customer("客服","客户服务部", ""),
    collection("催收","资产管理中心", "风险管理中心"),
    other("其他","",""),
    operate("运营","信贷运营产品部",""),
    ;

    /**
     * 所属组
     */
    private String dedc;

    /**
     * 匹配的部门名称1
     */
    private String departmentName;

    /**
     * 匹配的部门名称2（2选1）
     */
    private String departmentName2;

}
