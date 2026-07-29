package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 24权益利率相关配置
 *
 * @author: 黄昊
 * @date: 2025/6/5 3:53 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityRateConfBo {

    /**
     * 权益利率
     */
    private String equityRate;

}
