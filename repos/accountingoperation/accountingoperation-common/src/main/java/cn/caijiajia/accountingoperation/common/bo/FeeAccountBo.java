package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.AccountAdjustFeeTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/7/15
 * time 上午11:47
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeeAccountBo {

    /**
     * 调整费用类型
     */
    private AccountAdjustFeeTypeEnum accountAdjustFeeTypeEnum;

    /**
     * 调整方向
     */
    private String direction;

    /**
     * 调整金额
     */
    private int amount;
}
