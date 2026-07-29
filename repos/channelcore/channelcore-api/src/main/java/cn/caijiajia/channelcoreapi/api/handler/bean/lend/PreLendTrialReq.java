package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 预借款试算请求
 *
 * @author liuchenglong
 * @date 2025-07-02 20:07
 */
@Getter
@Setter
@Accessors(chain = true)
public class PreLendTrialReq extends LendTrialReq {

    private static final long serialVersionUID = -7944084303965948215L;

    /**
     * 年化利率
     */
    @NotNull(message = "年化利率不能为空")
    @Positive(message = "年化利率必须大于0")
    private BigDecimal annualFeeRate;
}
