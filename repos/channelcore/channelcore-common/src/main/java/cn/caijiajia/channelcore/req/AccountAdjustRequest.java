package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.constants.enums.LimitAdjustBizSceneEnum;
import cn.caijiajia.channelcore.vo.ContractVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@Getter
@Setter
public class AccountAdjustRequest  {


    @ApiModelProperty("授信申请号")
    @NotBlank(message = "授信申请号不能为空")
    private String applyNo;


    @ApiModelProperty("小贷uid")
    private String uid;

    /**
     * 调额场景
     */
    @ApiModelProperty("调额场景")
    @NotNull(message = "调额场景不能为空")
    private LimitAdjustBizSceneEnum adjustScene;

    @ApiModelProperty("调额流水号")
    @NotBlank(message = "调额流水号不能为空")
    private String bizSerial;


    /**
     * 协议信息列表
     */
    @ApiModelProperty("协议信息列表")
    @Valid
    private List<ContractVO> contractSnapshots;

}
