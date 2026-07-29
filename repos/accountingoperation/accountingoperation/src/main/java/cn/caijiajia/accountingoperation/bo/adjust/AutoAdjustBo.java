package cn.caijiajia.accountingoperation.bo.adjust;

import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-11-14 8:07 下午
 */
@Data
public class AutoAdjustBo {

    /**
     * 工单里已经调减的分期
     */
    private List<String> downPlanList;

    /**
     * 约定期内还款成功的分期
     */
    private List<String> repaySuccessList;

    /**
     * 系统自动调增成功的分期
     */
    private List<String> adjustSuccessList;

    /**
     * 系统自动调增失败的分期
     */
    private List<String> failList;

    /**
     * 调增失败原因
     */
    private String errorMsg;


}
