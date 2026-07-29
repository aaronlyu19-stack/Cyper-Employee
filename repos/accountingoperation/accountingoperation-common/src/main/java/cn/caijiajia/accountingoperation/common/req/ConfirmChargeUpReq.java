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
 * Time:下午2:00
 *
 * @author:lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel
public class ConfirmChargeUpReq {
    /*
     * 还款渠道
     * */
    @NotBlank(message ="还款渠道不能为空")
    @ApiModelProperty("还款渠道")
    private String channel;
    /*
     * 批次号
     * */
    @NotBlank(message ="发单人的批次号不能为空")
    @ApiModelProperty("发单人的批次号")
    private String bizSerial;

    @ApiModelProperty("操作人员")
    private String operator;

    @ApiModelProperty("文件编号")
    private List<String> attachmentNos;

    private Long chargeUpTotalAmount;

    private Integer chargeUpCount;

}
