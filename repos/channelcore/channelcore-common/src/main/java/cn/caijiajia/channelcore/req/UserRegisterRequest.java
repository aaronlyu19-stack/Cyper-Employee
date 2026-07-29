package cn.caijiajia.channelcore.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ApiModel("授信申请请求对象")
public class UserRegisterRequest {

    @ApiModelProperty("外部用户id")
    @NotBlank(message = "外部用户id不能为空")
    private String openId;

    @ApiModelProperty("指定用户uid")
    private String uid;

    /**
     * 客户姓名
     */
    @NotBlank(message = "name(用户姓名)不能为空")
    @ApiModelProperty("用户姓名")
    private String name;


    /**
     * 手机号码
     */
    @NotBlank(message = "mobile(手机号码)不能为空")
    @Length(min = 11, max = 11, message = "mobile(手机号码)长度不符合要求")
    @ApiModelProperty("注册手机号码")
    private String mobile;

}


