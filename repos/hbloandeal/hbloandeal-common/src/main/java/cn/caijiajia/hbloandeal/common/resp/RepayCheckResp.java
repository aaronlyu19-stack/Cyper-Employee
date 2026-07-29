package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleTip;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/10
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ApiModel(description = "还款校验返回参数")
public class RepayCheckResp {

    @ApiModelProperty("用户状态")
    private String status;

    @ApiModelProperty("详细信息")
    private String message;

    @ApiModelProperty("错误编码")
    private int errorCode;

    @ApiModelProperty("分期计划编号列表")
    private List<String> stagePlanNoList;

    @ApiModelProperty("实际还款金额")
    private Integer actualRepayAmount;

    @ApiModelProperty("实际还款金额描述")
    private String actualRepayAmountStr;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("还款金额描述")
    private String repayAmountStr;

    @ApiModelProperty("手续费信息")
    private PoundageInfo poundageInfo;

    @ApiModelProperty("更换储蓄卡是否需要弹窗，如有轻资产 则需要 true")
    private Boolean needPop;

    @ApiModelProperty("弹层信息")
    private String popMsg;

    @ApiModelProperty("开关信息")
    private String switchMsg;

    @ApiModelProperty("还款金额组成")
    private RepayAmountComponent repayAmountComponent;

    @ApiModelProperty("提前结清提示")
    private EarlySettleTip earlySettleTip;

    @ApiModelProperty("是否是提前结清")
    private boolean earlySettle = false;

    @ApiModelProperty("放款资金方")
    private String assetBank;

    @ApiModelProperty("弹框信息")
    private PopInfo popInfo;

    @ApiModelProperty("需要客服审核的订单号/帐期号集合")
    private List<String> earlySettleOrderNoList;

    @ApiModelProperty("是否展示弹框")
    private boolean showDialog = false;

    @ApiModelProperty("采集行为ID")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;

}
