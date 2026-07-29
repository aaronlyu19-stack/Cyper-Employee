package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.print.DocFlavor;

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
public class BpmHierarchyRepaymentBo {
    /**
     * id
     */
    private String id;
    /**
     * 还款入账顺序代码
     */
    private String hierarchyRepaymentEntryCode;

    /**
     * 还款入账顺序名称
     */
    private String hierarchyRepaymentEntryName;

    /**
     * 描述
     */
    private String hierarchyRepaymentEntryDesciption;

    /**
     * 还款入账顺序
     */
    private String hierarchyRepaymentEntryOrder;
}
