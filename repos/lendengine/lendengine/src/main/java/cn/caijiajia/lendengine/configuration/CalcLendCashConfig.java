package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 返现金额 税率 、封顶金额配置
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalcLendCashConfig {

    private String taxRate;     //税率

    private Integer topAmount;    //封顶金额
}
