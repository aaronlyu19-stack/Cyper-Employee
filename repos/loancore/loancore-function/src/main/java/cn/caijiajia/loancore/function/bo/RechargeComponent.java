package cn.caijiajia.loancore.function.bo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class RechargeComponent {
    /**
     * 应还
     */
    private Integer schdAmount;
    /**
     * 未还
     */

    private Integer unpaidAmount;
    /**
     * 调整
     */
    private Integer adjustAmount;

}
