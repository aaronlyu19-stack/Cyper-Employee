package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.bo.repay.ButtonInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultInfo;
import cn.caijiajia.hbloandeal.common.constant.RepaymentResultType;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @ClassName RepaymentResult
 * @Author wangzhenbin
 * @Date 2019/7/9 2:01 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款确认返回参数")
public class RepaymentResult {

    @ApiModelProperty("支付结果")
    private RepaymentResultType status;

    @ApiModelProperty("异常码")
    private Integer code;

    @ApiModelProperty("异常原因")
    private String message;

    @ApiModelProperty("支持的第三方支付类型")
    private List<String> availableThirdType;

    @ApiModelProperty("交易编号")
    private String transSerial;

    @ApiModelProperty("资产卡号")
    private String assetId;

    @ApiModelProperty("按钮跳转链接")
    private String buttonUrl;

    @ApiModelProperty("按钮文案")
    private String buttonText;

    @ApiModelProperty("额度恢复")
    private List<String> limitRecover;

    private Boolean hasEnoughCredit=false;

    @ApiModelProperty("微信payParam")
    private JSONObject payParam;

    @ApiModelProperty("打包还款parentTransLogId,发神策消息用，不返给客户端")
    private String transLogId;

    @ApiModelProperty("还款结果页文案展示，limitrecover转换来")
    private String describe;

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

    @ApiModelProperty("搭售序列号")
    private String tyingSerial;

}
