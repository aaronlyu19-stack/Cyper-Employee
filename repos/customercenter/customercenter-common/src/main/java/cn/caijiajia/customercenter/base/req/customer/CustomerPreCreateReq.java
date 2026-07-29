package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 非实名客户创建请求
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerPreCreateReq extends BaseReq {

    /**
     * 手机号码
     */
    @NotNull(message = "手机号码不能为空")
    @ApiModelProperty("手机号码")
    private String mobile;

    /**
     * 客户姓名
     */
    @ApiModelProperty("客户姓名")
    private String name;

    /**
     * 证件类型，身份证、护照
     */
    @ApiModelProperty("客户证件类型")
    private CertificateType certificateType;

    /**
     * 证件号码，身份证号码
     */
    @ApiModelProperty("客户证件号码")
    private String certificateNo;

}
