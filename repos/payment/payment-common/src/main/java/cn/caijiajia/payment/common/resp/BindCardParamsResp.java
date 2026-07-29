package cn.caijiajia.payment.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "获取绑卡申请参数响应")
public class BindCardParamsResp {
    @ApiModelProperty(value = "标准code", example = "106030001")
    private Integer hbCode;

    @ApiModelProperty(value = "提示信息", example = "成功")
    private String message;

    @ApiModelProperty(value = "和渠道方的交易流水号")
    private String merchSerial;

    @ApiModelProperty(value = "提交状态", example = "SUCCESS")
    private String submitStatus;

    @ApiModelProperty(value = "签约渠道申请地址")
    private String bankUrl;

    @ApiModelProperty(value = "一键绑卡申请地址参数")
    private String bankParams;

    @ApiModelProperty(value = "响应扩展域")
    private Map<String,Object> resExtInfo;

}
