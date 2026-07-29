package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.hbloandeal.common.bo.repay.ButtonInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleResultBanner;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还享花还款成功
 * @author wangtingting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubmitResp {

    @ApiModelProperty("还款状态")
    private String status;

    @ApiModelProperty("老版本还款标题")
    String title;

    @ApiModelProperty("还款结果页文案展示")
    String describe;

    @ApiModelProperty("新版本还款标题")
    private String statusTitle;

    @ApiModelProperty("返回首页按钮")
    private ButtonInfo buttonInfo;

    @ApiModelProperty("处理中状态banner")
    private EarlySettleResultBanner processingDeductInfo;

    @ApiModelProperty("还款成功banner")
    private EarlySettleResultBanner successDeductInfo;

    @ApiModelProperty("明细")
    private RepayResultInfo repayResultInfo;
}

