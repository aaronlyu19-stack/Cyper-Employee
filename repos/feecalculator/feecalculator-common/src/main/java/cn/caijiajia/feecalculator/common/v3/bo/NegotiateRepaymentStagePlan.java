package cn.caijiajia.feecalculator.common.v3.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @author 1+7
 * @date 2023/11/28 下午8:25
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegotiateRepaymentStagePlan {

    @ApiModelProperty("当前期数")
    private Integer termNo;

    @ApiModelProperty("期供状态 U|未到期 O|已逾期 C|已代偿 S|已还款 X|未到期还款 A|退货结清")
    private String termStatus;

    @ApiModelProperty("到期还款日")
    private Date pmtDueDate;

    @ApiModelProperty("已还金额")
    private Integer paidAmt;

    @ApiModelProperty("剩余未还金额")
    private Integer unPaidAmt;

    @ApiModelProperty("结清时间")
    private Date paidOutTime;

    @ApiModelProperty("应还总金额")
    private Integer schdTotalAmt;

}
