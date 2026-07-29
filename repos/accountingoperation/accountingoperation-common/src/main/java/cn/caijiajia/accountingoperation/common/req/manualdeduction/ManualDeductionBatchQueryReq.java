package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.guardplus.common.page.PageQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 批量人工扣款查询
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款批量查询请求")
public class ManualDeductionBatchQueryReq extends PageQueryReq {

    @ApiModelProperty("批扣批次号")
    @NotBlank
    private String bizSerial;

    @ApiModelProperty("批扣日期")
    @NotNull
    private Date bizDate;

    @ApiModelProperty("批扣发起人")
    private String operatorId;

}
