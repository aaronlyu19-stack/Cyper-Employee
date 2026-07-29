package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/12 19:23
 */
@Getter
@Setter
@ApiModel("授信申请响应对象")
public class UserRegisterResponse extends BaseResp {


    @ApiModelProperty("小贷uid")
    private String uid;

}
