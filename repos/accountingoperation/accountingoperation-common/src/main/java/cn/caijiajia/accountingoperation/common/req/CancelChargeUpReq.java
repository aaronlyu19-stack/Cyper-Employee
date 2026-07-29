package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

/**
 * Date:2018/11/20
 * Time:下午1:50
 *
 * @author:lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel
public class CancelChargeUpReq {
    /*
     * 批次号
     * */
    @NotBlank(message = "批次号不能为空！")
    @ApiModelProperty("批次号")
    private String bizSerial;
}
