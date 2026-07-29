package cn.caijiajia.feecalculator.common.v2.bo;

import lombok.*;

import java.util.Date;

/**
 * @author 1+7
 * @date 2023/11/23 下午3:46
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateStagePlan {

    private Integer stageNo;

    private Integer totalAmount;

    private Integer leftAmount;

    private Date repaymentDate;

}
