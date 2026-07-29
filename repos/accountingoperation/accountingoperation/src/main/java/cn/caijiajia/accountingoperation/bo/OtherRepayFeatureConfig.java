package cn.caijiajia.accountingoperation.bo;

import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/12 11:46 AM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OtherRepayFeatureConfig {
    private Integer orderLendDate = 30;
    private Integer orderSettleDate = 3;
    private Integer transDays = 3;
}
