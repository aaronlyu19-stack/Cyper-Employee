package cn.caijiajia.channelcoreapi.domain.file;


import cn.caijiajia.channelcoreapi.common.file.bean.FileHandleStatus;
import cn.caijiajia.channelcoreapi.common.file.bean.SceneEnum;
import cn.caijiajia.channelcoreapi.common.file.bean.SyncFileTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>文件同步对象</strong>
 *
 * @author xiayu
 */
@ApiModel("授信申请请求对象")
@Setter
@Getter
public class FileSyncBO {

    @ApiModelProperty("请求流水号")
    private String requestSerial;

    @ApiModelProperty("业务流水号")
    private String bizSerialNo;

    @ApiModelProperty("用户lawId")
    private String lawId;

    @ApiModelProperty("场景： APPLY, LOAN_APPLY, LEND_SUCCESS, LEND_FAILED, LOAN_FBP")
    private SceneEnum scene;

    @ApiModelProperty("资信场景，透传字段")
    private String creditType;

    @ApiModelProperty("文件类型：NORMAL,SNAPSHOT")
    private SyncFileTypeEnum fileType = SyncFileTypeEnum.NORMAL;

    @ApiModelProperty("进件信息")
    private List<FileInfoBo> fileInfoList;

    @ApiModelProperty("外部用户id")
    private String cuid;

    private String uid;

    private String channel;

    private FileHandleStatus syncStatus;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;
}


