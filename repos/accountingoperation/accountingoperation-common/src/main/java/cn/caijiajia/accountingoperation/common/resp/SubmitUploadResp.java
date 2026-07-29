package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "确认上传网银文件返回值")
public class SubmitUploadResp {

    @ApiModelProperty("上传的数据是否通过")
    private boolean isPass;
    @ApiModelProperty("错误消息")
    private String msg;

}
