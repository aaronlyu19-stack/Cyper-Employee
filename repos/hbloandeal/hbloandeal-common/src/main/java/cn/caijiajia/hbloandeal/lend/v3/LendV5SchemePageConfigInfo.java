package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendV5SchemePageConfigInfo {

    @ApiModelProperty("怎么还-外层-还款方式下方描述: 适用于轻重预")
    private String repayPlanText = "首期<bold>%s</bold>，应还<font color='#FF673F'><bold>¥%s</bold></font>";

    @ApiModelProperty("卡栏位-同卡进出时提示话术")
    private String onlyUseDebitCardMsg = "正常<span style='font-weight: 600'>30</span>分钟（<span style='font-weight: 600'>%s</span>前）内到账";

    @ApiModelProperty("还款计划-息费总计后面的金额")
    private String feeAmount = "<span style='font-weight: 600'> %s </span>元";

    @ApiModelProperty("还款计划-每期优惠文案")
    private String favorableText = "<font size='12' color='FF673F' >优惠节省<bold> ¥%s</bold></font>";

    @ApiModelProperty("还款计划-每期本金，利息，保费等数字周围文案")
    private String principalText = "<span style='font-weight: 600'>¥%s</span>";

    @ApiModelProperty("马上消费-排队借款文案")
    private String mSXFText = "承诺本人非学生且有固定收入，同意授权贷款平台将您本人提供的身份证影像信息用于借款审批，同意接受委托担保服务以增加您本人的信用，提高借款成功率。借还款信息将报送金融信用信息基础数据库(人行征信系统)。";

    @ApiModelProperty("预借款结果页-金额栏位展示样式")
    private String preResultAmountText = "¥ %s";

    @ApiModelProperty("卡栏位是否放在固定区")
    private boolean cardItemFixed = false;

    @ApiModelProperty("优惠券、优惠总计栏位是否独立展示")
    private boolean couponItemIndependent = false;

    @ApiModelProperty("预借款卡栏位是否放在固定区")
    private boolean preCardItemFixed = false;
}
