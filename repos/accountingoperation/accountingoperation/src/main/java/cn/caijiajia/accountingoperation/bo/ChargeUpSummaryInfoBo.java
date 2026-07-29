package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/29
 * Time:下午3:01
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChargeUpSummaryInfoBo {
    private Integer transCount;
    private Integer transAmount;

    private Integer chargeUpCount;
    private Integer chargeUpAmount;

    private Integer chargeOffRefundCount;
    private Integer chargeOffRefundAmount;

    private Integer chargeOffEnterAmount;
    private Integer chargeOffEnterCount;
}
