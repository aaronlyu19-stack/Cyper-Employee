package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 借款利率试算响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款利率试算响应对象")
public class LendRateTrialResp extends BaseResp {

    /**
     * 请求流水号
     */
    @ApiModelProperty("请求流水号")
    @JsonProperty
    private String reqSerial;

    /**
     * 订单年化利率(通过核心接口获取最终定价)
     */
    private BigDecimal interestRate;
    /**
     * APR口径年化利率(名义年化)
     */
    private BigDecimal aprIntRate;
}
