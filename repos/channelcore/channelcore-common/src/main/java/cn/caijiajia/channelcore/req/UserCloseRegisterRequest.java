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
@ApiModel("用户注销")
public class UserCloseRegisterRequest {

    @ApiModelProperty("指定用户uid")
    @NotBlank(message = "uid(用户uid)不能为空")
    private String uid;

    @ApiModelProperty("流水号")
    private String serialNo;

}


