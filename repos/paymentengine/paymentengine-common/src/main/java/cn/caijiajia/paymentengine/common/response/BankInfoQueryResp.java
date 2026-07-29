package cn.caijiajia.paymentengine.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:14
 **/

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankInfoQueryResp {

    @ApiModelProperty(value = "银行唯一编号，数禾体系内自定义且唯一", example = "01020344")
    private String bankId;

    @ApiModelProperty(value = "银行名称")
    private String bankName;

    @ApiModelProperty(value = "银行简称，如\"中国工商银行\"简称\"工商银行\"")
    private String bankShortName;

    @ApiModelProperty(value = "银行简称，如中国工商银行:ICBC")
    private String bankShortCode;

    @ApiModelProperty(value = "银行客服电话")
    private String bankPhone;

    @ApiModelProperty(value = "银行图标地址")
    private String bankIconUrl;


}
