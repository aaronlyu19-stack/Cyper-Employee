package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultButton;
import cn.caijiajia.hbloandeal.common.constant.RepaymentResultType;
import cn.caijiajia.hbloandeal.repay.bo.PendingRepayResultInfo;
import cn.caijiajia.hbloandeal.repay.bo.RepayResultWaitingTimeInfo;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.req
 * @date:2020/8/26
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页-还款提交返回参数")
public class PendingRepaySubmitResp {
    @ApiModelProperty("支付结果")
    private RepaymentResultType status;

    @ApiModelProperty("微信payParam")
    private JSONObject payParam;

    @ApiModelProperty("还款结果页文案展示")
    private String describe;

    @ApiModelProperty("微信还款结果页弹窗主标题")
    private String primaryTitleMarkDown;

    @ApiModelProperty("提前结清微信弹窗副标题")
    private String secondaryTitleMarkDown;

    @ApiModelProperty("还款结果banner")
    private EarlySettleResultBanner repayResultBannerInfo;

    @ApiModelProperty("明细")
    private PendingRepayResultInfo repayResultInfo;

    @ApiModelProperty("微信是否展示弹框")
    private Boolean weChatShowTip = false;

    @ApiModelProperty("搭售序列号")
    private String tyingSerial;

    @ApiModelProperty("是否是提前结清")
    private Boolean earlySettle = false;

    @ApiModelProperty("还款流水号")
    private String repayLogId;

    @ApiModelProperty("倒计时相关信息")
    private RepayResultWaitingTimeInfo repayResultWaitingTimeInfo;

    @ApiModelProperty("返回首页按钮")
    private List<RepayResultButton> buttonInfo;

    @ApiModelProperty("还款token")
    private String repayToken;

    @ApiModelProperty("继续待还，在借一笔描述区域")
    private RepayResultResp.TipBarComponent tipBarComponent;

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("是否需要后置验码。true=资方要求增验，前端弹出验码弹窗")
    private Boolean needPostVcode;

    @ApiModelProperty("脱敏手机号，用于前端展示验码发送到哪个手机")
    private String maskedMobile;

    @ApiModelProperty("后置验码超时时间（秒）")
    private Integer postVcodeTimeout;

    @ApiModelProperty("是否展示会员搭售资源位")
    private Boolean showVipTying;

    @ApiModelProperty("是否展示保险搭售资源位")
    private Boolean showInsuranceTying;
}
