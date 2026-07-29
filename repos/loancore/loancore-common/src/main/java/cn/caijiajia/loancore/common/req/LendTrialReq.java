package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 借款试算请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("借款试算请求对象")
@Accessors(chain = true)
public class LendTrialReq {

    /**
     * 请求流水号(并发控制)
     */
    @ApiModelProperty(value = "请求流水号(并发控制)", position = 1)
    @NotBlank(message = "请求流水号不能为空")
    @JsonProperty
    private String reqSerial;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id",position = 2)
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 借款时间
     */
    @ApiModelProperty(value = "借款时间",position = 3)
    @NotNull(message = "借款时间不能为空")
    @JsonProperty
    private Date lendDate;
    /**
     * 借款本金（分）
     */
    @ApiModelProperty(value = "借款本金（分）",position = 4)
    @NotNull(message = "借款本金不能为空")
    @JsonProperty
    private Integer loanPrincipal;
    /**
     * 借款期数
     */
    @ApiModelProperty(value = "借款期数",position = 5)
    @NotNull(message = "借款期数不能为空")
    @JsonProperty
    private Integer loanTerm;
    /**
     * 用户风险定价
     */
    @ApiModelProperty(value = "用户风险定价",position = 6)
    @NotNull(message = "用户风险定价不能为空")
    @JsonProperty
    private BigDecimal riskIntRate;
    /**
     * 产品
     */
    @ApiModelProperty(value = "产品",position = 7)
    @NotBlank(message = "产品不能为空")
    @JsonProperty
    private String productCd;
    /**
     * 还款方式
     */
    @ApiModelProperty("还款方式")
    @JsonProperty
    private String repayMethod;
    /**
     * 借款周期
     */
    @ApiModelProperty(value = "借款周期",position = 7)
    @JsonProperty
    private Integer cycleIntervalValue;
    /**
     * 银行
     */
    @ApiModelProperty(value = "银行",position = 8)
    @JsonProperty
    private String bank;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方",position = 9)
    @JsonProperty
    private String assetId;
    /**
     * 渠道
     */
    @ApiModelProperty(value = "渠道",position = 10)
    @JsonProperty
    private String channel;
    /**
     * 首期还款日
     */
    @ApiModelProperty("首期还款日")
    @JsonProperty
    private Date firstRepaymentDate;
    /**
     * 回灌还款计划列表
     */
    @Valid
    @ApiModelProperty("回灌还款计划列表")
    @JsonProperty
    private List<RechargeTerm> termRechargeList;
}
