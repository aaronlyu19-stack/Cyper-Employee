package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * Date:2018/11/20
 * Time:下午4:30
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManualChargeOffReq {
    /*
     * 工单号
     * */
    private String workNo;
    /*
     * 销账类型 （线下缴款、退款）
     * */
    @NotEmpty
    private String chargeOffType;
    /*
     * 销账金额 （默认为工单内金额）
     * */
    private Integer chargeOffAmount;
    /*
     * 银行流水号
     * */
    @NotEmpty
    private String bankSerial;
    /*
     * 溢缴款金额
     * */
    private Integer overFlowAmount;
}
