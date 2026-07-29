package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 凭证记录查询请求
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@ApiModel("凭证记录查询请求")
@Accessors(chain = true)
public class CertificateRecordQueryReq {

    /**
     * 用户UID
     */
    @ApiModelProperty(value = "用户UID", required = true)
    @NotBlank(message = "用户UID不能为空")
    @JsonProperty
    private String uid;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    @JsonProperty
    private List<String> billNos;

    /**
     * 凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证
     */
    @ApiModelProperty(value = "凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证")
    @JsonProperty
    private String certificateType;
}
