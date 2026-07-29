package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodBo {

    /**
     * 是否是黑暗期
     */
    private boolean darkPeriod;

    /**
     * 返回话术
     */
    private String message;

}
