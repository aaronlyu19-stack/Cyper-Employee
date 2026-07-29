package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.hbloandeal.common.bo.repay.ButtonInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultInfo;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还享花 还款校验请求
 *
 * @author wangtingting
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCheckResp {
    /**
     * 是否发送动码
     */
    boolean sendVcodeFlag;

    /**
     * 微信还款参数
     */
    Object wechatParam;

    /**
     * 微信结果
     */
    WechatRepayResult wechatRepayResult;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WechatRepayResult {
        /**
         * 还款状态
         */
        String status;

        /**
         * 还款标题
         */
        String title;

        /**
         * 还款描述
         */
        String describe;
    }

    @ApiModelProperty("还款结果页文案展示")
    private String describe;

    @ApiModelProperty("还款标题")
    private String statusTitle;

    @ApiModelProperty("微信payParam")
    private JSONObject payParam;

    @ApiModelProperty("返回首页按钮")
    private ButtonInfo buttonInfo;

    @ApiModelProperty("微信还款结果页弹窗主标题")
    private String primaryTitleMarkDown;

    @ApiModelProperty("提前结清微信弹窗副标题")
    private String secondaryTitleMarkDown;

    @ApiModelProperty("处理中状态banner")
    private EarlySettleResultBanner processingDeductInfo;

    @ApiModelProperty("还款成功banner")
    private EarlySettleResultBanner successDeductInfo;

    @ApiModelProperty("明细")
    private RepayResultInfo repayResultInfo;

    @ApiModelProperty("微信是否展示弹框")
    private boolean weChatShowTip = false;

    /**
     * 信息采集behaviorId
     */
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;
}

