package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("企业信息")
public class CompanyInfoReq {

    @ApiModelProperty("申请人姓名")
    private String applyUserName;

    @ApiModelProperty("企业名称")
    private String entName;

    @ApiModelProperty("企业代码")
    private String creditCode;

    @ApiModelProperty("ocr识别的企业名称")
    private String entNameOcr;

    @ApiModelProperty("ocr识别的社会信用统一代码")
    private String creditCodeOcr;
}
