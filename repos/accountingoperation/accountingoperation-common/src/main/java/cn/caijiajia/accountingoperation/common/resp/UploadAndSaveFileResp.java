package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/20
 * Time:下午1:45
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class UploadAndSaveFileResp {
    /*
    * 批次号
    * */
    @ApiModelProperty("批次号")
    private String bizSerial;

    @ApiModelProperty("提示信息")
    private String promptMessage;
}
