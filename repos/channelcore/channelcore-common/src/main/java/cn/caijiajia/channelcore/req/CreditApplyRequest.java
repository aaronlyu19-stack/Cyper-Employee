package cn.caijiajia.channelcore.req;


import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.vo.UserApplyInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("授信申请请求对象")
public class CreditApplyRequest implements Serializable {
    private static final long serialVersionUID = 1226429091403009998L;

    @ApiModelProperty("授信申请号")
    @NotBlank(message = "授信申请号不能为空")
    private String applyNo;

    @ApiModelProperty("外部用户id")
    @NotBlank(message = "外部用户id不能为空")
    private String openId;

    @ApiModelProperty("指定用户uid")
    private String uid;

    @ApiModelProperty("渠道，默认:SHHB")
    @NotBlank(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("入口场景")
    @NotNull(message = "入口场景不能为空")
    private BizSceneEnum entryScene;

    @ApiModelProperty("申请渠道方场景")
    private String applyScene;


    @Valid
    @ApiModelProperty("进件信息")
    @NotNull(message = "进件信息不能为空")
    private UserApplyInfoVo applyInfo;


}


