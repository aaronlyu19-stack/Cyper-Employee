package cn.caijiajia.accountingoperation.common.resp.accountadjust;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * date 2019/6/12
 * time 上午11:55
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用户信息响应参数")
public class CustomerInfoResp {
    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("身份证号")
    private String identificationNo;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;
}
