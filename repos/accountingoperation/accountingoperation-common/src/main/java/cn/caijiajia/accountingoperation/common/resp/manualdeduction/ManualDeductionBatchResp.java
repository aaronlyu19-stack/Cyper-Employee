package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款批量扣款返回报文
 * @author: moruihai
 * @create: 2021-08-13 09:49
 **/

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel(description = "人工扣款批量扣款返回")
public class ManualDeductionBatchResp {

    @ApiModelProperty("扣款流水号")
    private String bizSerial;

    @ApiModelProperty("返回码，200-提交成功,500-提交失败")
    private String code;

    @ApiModelProperty("结果信息")
    private String respMsg;
}
