package cn.caijiajia.lendengine.common.bo;

/**
 * @author liMingLiang
 * @date 2018/10/30
 * @description
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 额度组件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitComponent {
    /**
     * 可用额度
     */
    private Integer availableLimit;
    /**
     * 总额度
     */
    private Integer limit;
}
