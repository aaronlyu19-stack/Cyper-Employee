package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

import java.util.Date;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:40 2017/12/29
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanBo {

    private Integer amount;

    private Integer fee;

    private Integer leftLateFee;

    private String stagePlanNo;

    private String exceedStatus;

    private Integer principal;

    private Date repaidAt;

    private Integer leftFee;

    private Integer leftPrincipal;

    private Integer interest;

    private Date repaymentDate;

    private Integer lateFee;

    private Integer stageNo;

    private Integer leftAmount;

    private Integer leftInterest;

    private String lendStatus;
}
