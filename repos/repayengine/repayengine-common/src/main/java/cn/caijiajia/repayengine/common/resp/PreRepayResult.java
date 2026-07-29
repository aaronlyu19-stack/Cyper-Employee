package cn.caijiajia.repayengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreRepayResult {

    /**
     * 是否可以还款
     */
    private Boolean canRepay;

    /**
     * 是否可拆单
     */
    private Boolean canSplit;

    /**
     * 扣款渠道
     */
    private String repayChannel;

}
