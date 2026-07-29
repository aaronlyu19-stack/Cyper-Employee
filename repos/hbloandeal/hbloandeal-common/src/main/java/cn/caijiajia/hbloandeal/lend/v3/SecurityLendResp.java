package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.common.enums.ConfirmLendNextStep;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.userauth.common.constants.UsageSubScene;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ConfirmLendV2Resp - confirmLendResp
 *
 * @author: huang_jiangling
 * @date: 2019/11/7
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SecurityLendResp {

    @ApiModelProperty("借款确认下一步动作")
    private ConfirmLendNextStep nextStepInfo;

    @ApiModelProperty("交易密码场景")
    private UsageSubScene tradeScene;

    @ApiModelProperty("弹窗")
    private ConfirmInfo confirmInfo;

    @ApiModelProperty("人脸验证当前流程连续错误上限次数")
    private Integer faceErrorCount;

    @ApiModelProperty("快捷交易当前流程连续错误上限次数")
    private Integer fastPayErrorCount;

    @ApiModelProperty("人脸日志流水号")
    private String faceAuthLogSerialNo;

    @ApiModelProperty("异步绑卡验证动码返回")
    private VerifyVCodeResp verifyVCodeResp;

}
