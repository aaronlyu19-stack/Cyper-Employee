package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.debitaccount.common.constant.OpenAccountStep;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "开户查询")
public class OpenAccountQueryInfoResp {

    @ApiModelProperty("二类户卡号")
    private String debitCardNo;

    @ApiModelProperty("二类户银行logo")
    private String bankLogo;

    @ApiModelProperty("二类户银行名字")
    private String bankName;

    @ApiModelProperty("用户名")
    private String name;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("关联的实体卡号")
    private String cardNo;

    @ApiModelProperty("有无身份证信息")
    private Boolean idInfoExisted;

    @ApiModelProperty("开户阶段:NONE,PROCESSING,DONE,FAILED,OCR_UPLOADED")
    private OpenAccountStep openAccountStep;
}
