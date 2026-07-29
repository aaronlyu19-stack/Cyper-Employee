package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.dto.OnlineBankingRecordDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "网银文件上传记录查询返回参数")
public class OnlineBankStatementQueryResp {

    @ApiModelProperty("网银文件上传记录")
    List<OnlineBankingRecordDto> onlineBankingRecordDtos;

    @ApiModelProperty("导入的总条数")
    private long totalCount;
    @ApiModelProperty("总页数")
    private int totalPages;
    @ApiModelProperty("错误条数")
    private int errorCount;

}
