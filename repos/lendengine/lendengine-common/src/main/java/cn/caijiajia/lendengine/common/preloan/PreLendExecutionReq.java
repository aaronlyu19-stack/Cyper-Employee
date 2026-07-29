package cn.caijiajia.lendengine.common.preloan;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.HashMap;
import java.util.Map;

/**
 * 预借款确认请求
 *
 * @author gyk
 * @date 2024-04-15 15:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendExecutionReq {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    @ApiModelProperty("用户ID")
    private String uid;

    @NotBlank(message = "业务类型不能为空")
    @ApiModelProperty("业务类型")
    private String bizType;

    @NotEmpty(message = "金额不能为空")
    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("优惠券")
    private String couponId;

    @ApiModelProperty("借款用途")
    private Map<String, String> lendPurposeMap;

    @ApiModelProperty("借款用途")
    private String lendPurposeLabel;

    @ApiModelProperty("借款所在地")
    private Map<String, String> lendLocationMap;

    @ApiModelProperty("借款所在地")
    private String lendLocationLabel;

    @ApiModelProperty("借款卡ID")
    private String lendCardId;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @NotEmpty(message = "期限不能为空")
    @ApiModelProperty("期数")
    private Integer stage;

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    @NotBlank(message = "还款方式不能为空")
    @ApiModelProperty("还款方式")
    private String repaymentWayType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("全部借出标志")
    private boolean allLoanFlag = false;

    @ApiModelProperty("用户职业")
    private HashMap<String, String> userProfessionMap;

    @ApiModelProperty("是否已经设置快捷交易:是、否")
    private String setUpQuickTrade;

    @ApiModelProperty("是否支持快捷交易:是、否")
    private String supportQuickTrade;

    @ApiModelProperty("公司名")
    private String company;

    @ApiModelProperty("收入")
    private HashMap<String, String> income;

    @ApiModelProperty("婚姻状态")
    private HashMap<String, String> marriageStatus;

    @ApiModelProperty("是否是代理兜底（网络不畅发生502的情况）")
    private boolean proxyDefault;

    @ApiModelProperty("异步消息流程标识")
    private boolean asyProcessFlag = false;;

    @ApiModelProperty("补件流水号,用于额度重审后预借款")
    private String limitReview;
}
