package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款发动码返回
 *
 * @author hh～～
 * @date 2022/3/1 下午6:15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendSendVCodeResp {

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("是否需要验证动码")
    private Boolean needVerifyCode;

    @ApiModelProperty("动码流水号")
    private String seqNo;

    @ApiModelProperty("话术提示")
    private String tips;

    @ApiModelProperty("动码发送手机号")
    private String mobile;

    @ApiModelProperty("错误信息")
    private String errorMsg;

}
