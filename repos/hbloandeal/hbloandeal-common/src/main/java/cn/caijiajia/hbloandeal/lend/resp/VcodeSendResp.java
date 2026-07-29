package cn.caijiajia.hbloandeal.lend.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 动码
 *
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "动码发送结果")
public class VcodeSendResp {

    /**
     * 是否需要验证动码
     */
    private Boolean needVerifyCode;

    /**
     * 动码 token<br/>
     */
    private String seqNo;

    /**
     * 话术提示
     */
    private String tips;

    /**
     * 动码发送手机号
     */
    private String mobile;

    /**
     * 动码描述，支持富文本
     */
    private String vcodeDesc;

    /**
     * 银行token
     */
    private String bankInfoToken;

    private DetentionInfo detentionInfo;

    /**
     * 修改手机号
     */
    private Boolean changeMobile;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @Setter
 @Getter
    @Builder
    public static class DetentionInfo {
        /**
         * 描述
         */
        private String detentionDesc;

        /**
         * 动码标题
         */
        private String negativeMsg;

        /**
         * 动码标题
         */
        private String positiveMsg;
    }

}
