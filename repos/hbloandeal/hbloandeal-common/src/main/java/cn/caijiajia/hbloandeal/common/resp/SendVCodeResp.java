package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 动码
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "动码发送结果")
public class SendVCodeResp {

    /** 是否需要验证动码*/
    @ApiModelProperty("是否需要验证动码")
    private boolean needVerifyCode;

    /**
     * 动码 token<br/>
     */
    @ApiModelProperty("动码token")
    private String seqNo;

    /**
     * 话术提示
     */
    @ApiModelProperty("话术提示")
    private String tip;

    /**
     * 动码发送手机号
     */
    @ApiModelProperty("动码发送手机号")
    private String mobile;
}
