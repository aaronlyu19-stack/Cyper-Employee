package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/21
 * Time:下午12:11
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetWorkOrderResp {
    /**
     * 工单可利用金额
     */
    private Integer workAmount;
    /*
     * 工单原有金额
     * */
    private Integer amount;
}
