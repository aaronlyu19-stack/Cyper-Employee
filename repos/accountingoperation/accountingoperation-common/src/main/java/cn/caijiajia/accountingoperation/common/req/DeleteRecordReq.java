package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午1:48
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class DeleteRecordReq {
    /*
     * 银行流水
     * */
    @NotEmpty(message = "银行流水号不能为空")
    @ApiModelProperty("银行流水号")
    private List<String> bankSerials;
    /*
     * 批次号
     * */
    @NotBlank(message = "批次号不能为空！")
    @ApiModelProperty("批次号")
    private String bizSerial;
}
