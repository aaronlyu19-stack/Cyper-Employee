
package cn.caijiajia.accountingoperation.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * date 2020/1/16
 * time 下午7:10
 *
 * @author lilongsheng
 */
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OfflineRepayTrialBo {
    private String uid;
    private String stagePlanNo;
    private String status;
    private String orderNo;
    private String bankName;
    private Integer stageNo;
    private Integer leftAmount;
    private Date repaymentDate;
    private Boolean newTrialFlag = false;
    private Integer amount;

    /**
     * 分期应还总金额
     */
    private Integer planRepayAmount;

    /**
     * 应还本金
     */
    private Integer principal;

    /**
     * 应还手续费
     */
    private Integer fee;

    /**
     * 应还保费
     */
    private Integer warrantyFee;

    /**
     * 应还滞纳金
     */
    private Integer lateFee;

    /**
     * 应还罚息
     */
    private Integer interest;

    /**
     * 应还提前结清手续费
     */
    private Integer earlySettleFee;


    /**
     * 是否提前结清（新试算）
     */
    private Boolean earlySettleFlag;

}
