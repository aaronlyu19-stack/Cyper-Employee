package cn.caijiajia.feecalculator.common.v3.req;

import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2020-11-20 15:02
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel("还款试算请求参数")
public class BillRepaymentTrialReq {

    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    private Date repayDate;

    @ApiModelProperty("试算类型，byAmount：根据传入的还款金额计算，byOrder:根据订单分期计划试算，上游不用关心还款金额，byBill:根据账期试算")
    @NotNull(message = "试算类型不能为空")
    private TrialTypeEnum trialType;

    /**
     * @see cn.caijiajia.feecalculator.common.constant.TrialSceneEnum
     */
    @ApiModelProperty("试算场景")
    private String trialScene;

    @ApiModelProperty("试算单明细,仅入账试算时传入")
    private List<TrialDeduct> trialDeducts;

    @ApiModelProperty("还款金额,byAmount必传")
    private Integer repayAmount;

    @ApiModelProperty("溢缴款")
    private OverPay overPay;

    @ApiModelProperty("优惠券信息")
    private List<RepayCoupon> coupons;

    @ApiModelProperty("uid")
    @NotNull(message = "uid不能为空")
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @ApiModelProperty("还款流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerialNo;

    @ApiModelProperty("试算场景（动态视图）")
    private String flowScene;

    /**
     * 废弃，账期号使用stmtNos字段
     */
    @ApiModelProperty("账期号")
    @Deprecated
    private String stmtNo;

    @ApiModelProperty("账期号")
    @NotNull(message = "账期号不能为空")
    private List<String> stmtNos;

    @ApiModelProperty("订单信息,当传入时以传入的订单为准，未传时查询账期下所有订单")
    @Valid
    private List<RepaymentOrderV3> orderList;

    /**
     * 对象为OrderConfigsBo
     * @see cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo
     */
    @ApiModelProperty("订单还款相关配置，入账试算时需传入，未传入时内部查询")
    private JSONObject repayTrialConfigsMap;

    /**
     * key:trialMode
     * val:
     * - SHUHE_TRIAL：强制走非回灌逻辑
     * - 众安分润订单常规情况为全回灌，但是线下还款且结清时允许数禾
     * - RECHARGE_TRIAL：强制走资方全回灌逻辑
     * - NORMAL：常规（默认值）
     */
    @ApiModelProperty("交易维度扩展字段")
    private JSONObject extraInfo;

}
