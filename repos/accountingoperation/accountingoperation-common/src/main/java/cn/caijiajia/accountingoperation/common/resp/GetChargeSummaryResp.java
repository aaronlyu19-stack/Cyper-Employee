package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/20
 * Time:下午4:53
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetChargeSummaryResp {
    /*
     * 转账笔数
     * */
    private Integer transNumTotal;
    /*
     * 转账金额
     * */
    private Long transAmountTotal;
    /*
     * 挂账次数
     * */
    private Integer chargeUpNumTotal;
    /*
     * 溢缴款金额
     * */
    private Long chargeUpAmountTotal;
    /*
     * 入账次数
     * */
    private Integer enterAccountNumTotal;
    /*
     * 入账金额
     * */
    private Long enterAccountAmountTotal;
    /*
     * 退款次数
     * */
    private Integer refundAccountNumTotal;
    /*
     * 退款金额
     * */
    private Long refundAccountAmountTotal;
}
