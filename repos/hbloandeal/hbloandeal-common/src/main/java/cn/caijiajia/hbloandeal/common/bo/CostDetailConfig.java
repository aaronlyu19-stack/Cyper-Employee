package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 息费明细配置 BO（REQ-34839）
 * <p>
 * 配置编码: hbloandeal_cost_detail_config
 * 格式: {"lenderCount":3, "gray":1}
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CostDetailConfig {

    /**
     * 外露展示资方数量
     */
    private int lenderCount;

    /**
     * 灰度开关（0=关闭，1=开启）
     */
    private int gray;

    /**
     * 判断灰度开关是否开启
     */
    public boolean isGrayEnabled() {
        return gray == 1;
    }
}
