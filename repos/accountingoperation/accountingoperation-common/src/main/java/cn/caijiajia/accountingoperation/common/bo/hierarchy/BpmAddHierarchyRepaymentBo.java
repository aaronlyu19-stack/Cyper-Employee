package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-30
 * Time: 3:17 下午
 *
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BpmAddHierarchyRepaymentBo {
    /**
     * 还款入账顺序代码
     */
    private String hierarchy_Repayment_Code;

    /**
     * 还款入账顺序名称
     */
    private String hierarchy_Repayment_Name;

    /**
     * 描述
     */
    private String hierarchy_Repayment_Desciption;

    /**
     * 还款入账顺序
     */
    private String hierarchy_Repayment_Order;
    /**
     * 修改人
     */
    private String updateBy;
    /**
     * 状态
     */
    private String start;
}
