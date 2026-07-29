package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.userauth.common.constants.SceneEnum;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: hbloandeal
 * @description: 验证交易密码 bo
 * @author: chenxinxin
 * @create: 2020-08-24 10:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOtpBo {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("otp")
    private String otp;

    @ApiModelProperty("场景")
    private SceneEnum scene;

    @ApiModelProperty("交易密码使用子场景")
    private UsageSubScene subScene;

    @ApiModelProperty("借款交易标识")
    private String loanLifeToken;

    @ApiModelProperty("资方")
    private String bank;
}
