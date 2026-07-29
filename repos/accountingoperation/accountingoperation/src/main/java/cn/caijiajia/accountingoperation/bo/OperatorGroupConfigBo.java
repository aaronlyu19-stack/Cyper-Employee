package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

import java.util.List;

/**
 * 操作人部门配置
 */
@Data
public class OperatorGroupConfigBo {

    /**
     * 部门
     */
    private String group;

    /**
     * 简称
     */
    private String desc;

    /**
     * 匹配部门
     */
    private List<String> departmentName;

}
