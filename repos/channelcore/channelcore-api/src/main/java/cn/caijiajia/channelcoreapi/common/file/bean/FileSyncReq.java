package cn.caijiajia.channelcoreapi.common.file.bean;


import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>文件请求对象</strong>
 *
 * @author xiayu
 */
@ApiModel("文件请求对象")
@Setter
@Getter
public class FileSyncReq extends BaseReq {

    private static final long serialVersionUID = 2337639030210893581L;

    /**
     * 请求流水号
     */
    private String requestSerial;

    @ApiModelProperty("业务流水号")
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerialNo;

    @ApiModelProperty("资信场景，透传字段")
    private String creditType;

    @ApiModelProperty("场景： APPLY, LOAN_APPLY, LEND_SUCCESS, LEND_FAILED, LOAN_FBP")
    @NotNull(message = "场景不能为空")
    private SceneEnum scene;

    @ApiModelProperty("文件类型：NORMAL,SNAPSHOT")
    @NotNull(message = "文件类型不能为空")
    private SyncFileTypeEnum fileType;

    @Valid
    @ApiModelProperty("进件信息")
    private List<FileInfoVo> fileInfoList;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;
}


