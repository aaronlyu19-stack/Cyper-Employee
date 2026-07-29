
package cn.caijiajia.channelcoreapi.domain.pricing;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <pre>
 * 算费业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class StagePricingBO {

    /**
     * 期数
     */
    private Integer stageNo;
    /**
     * 费率类型
     */
    private String feeType;
    /**
     * 费率定价
     */
    private BigDecimal feeValue;
}
