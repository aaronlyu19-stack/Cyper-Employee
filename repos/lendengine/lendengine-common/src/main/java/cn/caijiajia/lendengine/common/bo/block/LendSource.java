package cn.caijiajia.lendengine.common.bo.block;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2018/8/21
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendSource {
    /**
     * 借款源内部值
     */
    private String name;
    /**
     * 借款源的描述，用于外部显示
     */
    private String desc;
}
