package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.dto.ReconciliationRecord;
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
@ApiModel(description = "对公挂帐流水对账查询返回参数")
public class ReconciliationRecordQueryResp {
    @ApiModelProperty("返回的数据")
    private List<ReconciliationRecord> reconciliationToPublicRecords;
    @ApiModelProperty("总条数")
    private long totalCount;
    @ApiModelProperty("总页数")
    private int totalPages;
}
