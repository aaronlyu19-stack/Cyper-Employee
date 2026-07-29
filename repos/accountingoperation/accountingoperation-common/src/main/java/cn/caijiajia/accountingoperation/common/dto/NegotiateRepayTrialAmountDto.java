package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.models.auth.In;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 协商还款试算结果
 * @Date:Create: in 2023/11/16 13:36
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateRepayTrialAmountDto {
    /**
     * 订单剩余未还总金额
     */
    private Integer leftAmount;

    /**
     * 最小订单可协商金额
     */
    private Integer minNegotiateAmount;

    /**
     * 最大订单可协商金额
     */
    private Integer maxNegotiateAmount;

    /**
     * 协商可还款期数
     */
    private List<Integer> negotiateStages;

    /**
     * 首次还款日期
     */
    private Date firstRepaymentDate;



}
