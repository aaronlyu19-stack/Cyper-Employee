package cn.caijiajia.channelcore.components.domain.file;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.SceneEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * <strong>文件同步对象</strong>
 *
 * @author xiayu
 */
@ApiModel("授信申请请求对象")
@Setter
@Getter
public class FileSyncBO extends BaseInfoBo {

    @ApiModelProperty("业务流水号")
    private String bizSerialNo;

    @ApiModelProperty("用户lawId")
    private String lawId;

    @ApiModelProperty("场景： APPLY, LOAN_APPLY, LEND_SUCCESS, LEND_FAILED, LOAN_FBP")
    private SceneEnum scene;

    @ApiModelProperty("资信场景，透传字段")
    private String creditType;

    @ApiModelProperty("进件信息")
    private List<FileInfoBo> fileInfoList;

    private Long id;
}


