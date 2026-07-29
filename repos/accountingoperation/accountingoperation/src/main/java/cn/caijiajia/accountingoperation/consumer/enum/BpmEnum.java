package cn.caijiajia.accountingoperation.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-20
 * Time: 10:59 上午
 */

@AllArgsConstructor
@Getter
public enum BpmEnum {
    HierarchyRepaymentEntryCode("还款入账顺序代码"),
    HierarchyRepaymentEntryName("还款入账顺序名称"),
    HierarchyRepaymentEntryDesciption("描述"),
    HierarchyRepaymentEntryOrder("还款入账顺序");
    private String name;

}
