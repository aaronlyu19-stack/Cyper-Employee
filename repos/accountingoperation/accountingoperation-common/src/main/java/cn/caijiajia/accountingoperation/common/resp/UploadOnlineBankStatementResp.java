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
@ApiModel(description = "上传网银文件反正值")
public class UploadOnlineBankStatementResp {
    @ApiModelProperty("批次号")
    private String batchNo;
}
