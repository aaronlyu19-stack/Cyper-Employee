package cn.caijiajia.channelcore.req;


import cn.caijiajia.channelcore.constants.enums.SceneEnum;
import cn.caijiajia.channelcore.vo.FileInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 *
 * @author xiayu
 */
@ApiModel("授信申请请求对象")
@Setter
@Getter
public class FileSyncReq {

    @ApiModelProperty("业务流水号")
    @NotBlank(message = "授信申请号不能为空")
    private String bizSerialNo;

    @ApiModelProperty("外部用户id")
    @NotBlank(message = "外部用户id不能为空")
    private String openId;

    @ApiModelProperty("资信场景，透传字段")
    private String creditType;

    @ApiModelProperty("场景： APPLY, LOAN_APPLY, LEND_SUCCESS, LEND_FAILED, LOAN_FBP")
    @NotNull(message = "场景不能为空")
    private SceneEnum scene;

    @Valid
    @ApiModelProperty("进件信息")
    @NotNull(message = "进件信息不能为空")
    private List<FileInfoVo> fileInfoList;


}


