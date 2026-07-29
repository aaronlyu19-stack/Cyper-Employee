package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Date:2018/11/24
 * Time:下午3:58
 *
 * @author:lilongsheng
 */

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ConfirmChargeOffReq {
    /*
     * 销账流水号
     * */
    @NotEmpty
    private String transSerial;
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
     * 销账日期
     * */
    private String chargeOffDate;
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
    /*
     * 工单原有金额
     * */
    private Integer amount;

    /**
     * 备注
     */
    private String remark;

    private String chargeOffId;

    @ApiModelProperty("文件编号")
    private List<String> attachmentNos;
}
