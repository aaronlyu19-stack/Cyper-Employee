package cn.caijiajia.repayengine.domain.bo.dark;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Panyuanyuan
 * @date Created in 下午5:17 2018/1/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DarkPeriodBo {

    /**
     * 是否是黑暗期
     */
    private Boolean darkPeriod;

    /**
     * 返回话术
     */
    private String message;
}
