package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 凭证记录保存请求
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@ApiModel("凭证记录保存请求")
@Accessors(chain = true)
public class CertificateRecordSaveReq {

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
    @ApiModelProperty(value = "订单号", required = true)
    @NotBlank(message = "订单号不能为空")
    @JsonProperty
    private String billNo;

    /**
     * 资方
     */
    @ApiModelProperty(value = "资方", required = true)
    @NotBlank(message = "资方不能为空")
    @JsonProperty
    private String bank;

    /**
     * 凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证
     */
    @ApiModelProperty(value = "凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证", required = true)
    @NotBlank(message = "凭证类型不能为空")
    @JsonProperty
    private String certType;

    /**
     * 凭证文件OSS路径
     */
    @ApiModelProperty(value = "凭证文件OSS路径", required = true)
    @NotBlank(message = "凭证文件OSS路径不能为空")
    @JsonProperty
    private String filePath;
}
