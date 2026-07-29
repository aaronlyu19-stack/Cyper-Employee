package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.bo.BindCardBankInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@ApiModel(value = "绑卡银行卡列表响应")
public class BindCardSupportBankListResp {
    @ApiModelProperty(value = "标准code", example = "106030001")
    private Integer hbCode;

    @ApiModelProperty(value = "提示信息", example = "成功")
    private String message;

    @ApiModelProperty(value = "支持绑卡的银行信息")
    private List<BindCardBankInfo> bindCardBankInfoList;
}
