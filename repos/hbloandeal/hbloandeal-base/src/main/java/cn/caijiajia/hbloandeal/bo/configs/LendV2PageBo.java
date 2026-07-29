package cn.caijiajia.hbloandeal.bo.configs;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author shehong
 * @date 2019/11/18
 * <p>
 * 借款2.0页面配置
 * 1，包括页面标题配置；
 * 2，包括标签标题配置；
 * 3，包括半壁弹窗公告配置；
 */
@Getter
@Setter
public class LendV2PageBo {


    //---------------------------------------------------------------------
    // tryLend 页面配置；
    //---------------------------------------------------------------------

    @ApiModelProperty("tryLend页面标题")
    private String title;

    @ApiModelProperty("借款金额占位符")
    private String lendAmountPlaceholder;

    @ApiModelProperty("还款方式标题")
    private String repaymentKey;

    @ApiModelProperty("分期标题")
    private String stageKey;

    @ApiModelProperty("猜您会借")
    private String recommendAmountKey;


    //---------------------------------------------------------------------
    // 试算页面配置；
    //---------------------------------------------------------------------

    @ApiModelProperty("优惠券标题")
    private String couponKey = "优惠券";

    @ApiModelProperty("优惠券公告")
    private String couponNotice;

    @ApiModelProperty("保险信息标题")
    private String insureKey = "保险信息";

    @ApiModelProperty("保险信息公告")
    private String insureNotice;

    @ApiModelProperty("只使用储蓄卡标题(借现金)")
    private String useDebitOnlyKey = "收款储蓄卡";

    @ApiModelProperty("只使用储蓄卡公告(借现金)")
    private String useDebitOnlyNotice;

    @ApiModelProperty("收款信用卡标题")
    private String lendCardKey = "收款信用卡";

    @ApiModelProperty("收款信用卡公告")
    private String repayCardNotice;

    @ApiModelProperty("还款储蓄卡标题")
    private String repayCardTitle = "还款储蓄卡";

    @ApiModelProperty("还款储蓄卡公告")
    private String lendCardNotice;

    @ApiModelProperty("借款用途标题")
    private String lendUseTypeKey = "借款用途";

    @ApiModelProperty("借款用途公告")
    private String lendUseTypeNotice;

    @ApiModelProperty("借款所在地")
    private String lendLocationKey="现居住/工作地";

    @ApiModelProperty("所在地公告")
    private String lendLocationNotice;

    @ApiModelProperty("每月还款标题")
    private String repayDetailKey = "每月还款";

    @ApiModelProperty("每月还款公告")
    private String repayDetailNotice;

    @ApiModelProperty("上海银行职业选择标题")
    private String userProfessionKey = "职业类型";

    @ApiModelProperty("上海银行职业选择公告")
    private String userProfessionNotice;
}
