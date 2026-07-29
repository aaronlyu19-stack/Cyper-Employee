package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 预借款试算申请业务对象
 *
 * @author liuchenglong
 * @date 2025-07-02 20:18
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class PreLendTrialApplyBO extends LendTrialApplyBO {


    /**
     * 年化利率
     */
    private BigDecimal annualFeeRate;
}
