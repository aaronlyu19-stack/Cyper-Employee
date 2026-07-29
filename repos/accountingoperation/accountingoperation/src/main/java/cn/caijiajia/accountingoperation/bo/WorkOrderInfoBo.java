package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/29
 * Time:上午12:01
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInfoBo {
    private String workOrderNo;
    private Integer repayAmount;
}
