package cn.caijiajia.channelcore.req;


import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcore.vo.UserSupplementInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ApiModel("授信申请请求对象")
public class CreditSupplementRequest  {


    @ApiModelProperty("指定用户uid")
    private String uid;

    /**
     * 业务流水号
     */
    @NotBlank(message = "业务流水号不能为空")
    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("入口场景")
    @NotNull(message = "入口场景不能为空")
    private SupplementSceneEnum supplementSceneEnum;

    @Valid
    @ApiModelProperty("进件信息")
    @NotNull(message = "进件信息不能为空")
    private UserSupplementInfoVo supplementInfo;


}


