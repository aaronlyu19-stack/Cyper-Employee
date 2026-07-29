package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 信贷账户开户请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("信贷账户开户请求对象")
@Accessors(chain = true)
public class AccountOpenReq {

    /**
     * 请求流水号
     */
    @ApiModelProperty(value = "请求流水号")
    @NotBlank(message = "请求流水号不能为空")
    @JsonProperty
    private String reqSerial;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @NotBlank(message = "用户uid不能为空")
    @JsonProperty
    private String uid;
    /**
     * 客户号
     */
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    @JsonProperty
    private String customerNo;
    /**
     * 产品
     */
    @ApiModelProperty(value = "产品")
    @NotBlank(message = "产品不能为空")
    @JsonProperty
    private String productCd;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    @JsonProperty
    private String assetId;
    /**
     * 渠道
     */
    @ApiModelProperty(value = "渠道")
    @JsonProperty
    private String channel;
    /**
     * 默认期数
     */
    @ApiModelProperty(value = "默认期数")
    @JsonProperty
    private Integer defaultTerm;
}
