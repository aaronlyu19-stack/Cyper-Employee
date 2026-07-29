package cn.caijiajia.fundcore.bo.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author huchen
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplementaryFileReq {

    @ApiModelProperty(value = "资方")
    private String bank;

    @ApiModelProperty(value = "订单号")
    private List<String> orderList;

    @ApiModelProperty(value = "业务类型")
    private String bizSupport;

    @ApiModelProperty(value = "时间阶段")
    private String timePhase;

    @ApiModelProperty(value = "OSS路径")
    private String ossPath;

    @ApiModelProperty(value = "是否上传协议")
    private boolean isUploadContract;

    @ApiModelProperty(value = "是否上传影像")
    private boolean isUploadImage;

    @ApiModelProperty(value = "是否不重新生成协议")
    private boolean notGenerateContract;

    @ApiModelProperty(value = "操作",example = "上传、回盘")
    private String operation;

    @ApiModelProperty("是否批量操作")
    private boolean isMultiOperation;

    @ApiModelProperty("桶名")
    private String ossBucket;
}
