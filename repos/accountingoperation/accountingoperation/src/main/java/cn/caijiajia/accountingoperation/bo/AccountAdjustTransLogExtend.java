package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author maxinyu
 * @description:
 * @date 2023-08-16 10:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountAdjustTransLogExtend {

    /**
     * 分期逾期状态
     */
    private String exceedStatus;

    /**
     * 获取标
     */
    private String obtainedLabel;

    /**
     * 保1,内保费
     */
    private Integer warrantyFeeIn;

    /**
     * 保2,外保费
     */
    private Integer warrantyFeeOut;

}
