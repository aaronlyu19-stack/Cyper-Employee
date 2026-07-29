package cn.caijiajia.hbloandeal.common.bo.repay;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarlyDeductAmountInfo {

    private Integer totalAmount;

    private Integer rebateAmount;

    private Integer deductAmount;

    private Integer actualAmount;

}
