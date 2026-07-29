package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <pre>
 * 借款利率试算请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款利率试算请求对象")
public class LendRateTrialReq {

    /**
     * 请求流水号
     */
    @ApiModelProperty(value = "请求流水号", position = 1)
    @NotBlank(message = "请求流水号不能为空")
    @JsonProperty
    private String reqSerial;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", position = 2)
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 借款期数
     */
    @ApiModelProperty(value = "借款期数", position = 5)
    @NotNull(message = "借款期数不能为空")
    @JsonProperty
    private Integer loanTerm;
    /**
     * 用户风险定价
     */
    @ApiModelProperty(value = "用户风险定价", position = 6)
    @NotNull(message = "用户风险定价不能为空")
    @JsonProperty
    private BigDecimal riskIntRate;
    /**
     * 产品
     */
    @ApiModelProperty(value = "产品", position = 7)
    @NotBlank(message = "产品不能为空")
    @JsonProperty
    private String productCd;
    /**
     * 银行
     */
    @ApiModelProperty(value = "银行", position = 8)
    @JsonProperty
    private String bank;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方", position = 9)
    @JsonProperty
    private String assetId;
    /**
     * 渠道
     */
    @ApiModelProperty(value = "渠道", position = 10)
    @JsonProperty
    private String channel;
}
