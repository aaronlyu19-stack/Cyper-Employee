package cn.caijiajia.hbloandeal.repay.req;

import cn.caijiajia.hbloandeal.common.bo.repay.BillByOrderBo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.req
 * @date:2020/8/26
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页-还款提交请求")
public class PendingRepaySubmitReq {

    private String uid;

    @ApiModelProperty("还款流水号")
    @NotBlank(message = "token不能为空")
    private String repayToken;

    @ApiModelProperty("我的账单-页面类型：SEVEN_DAY/THIRTY_DAY/TOTAL")
    @NotBlank(message = "repaymentType不能为空")
    private String repaymentType;

    @ApiModelProperty("储蓄卡还款cardId")
    private String debitCardId;

    @ApiModelProperty("动码场景")
    private String scene;

    @ApiModelProperty("动码流水号")
    private String seqNo;

    @ApiModelProperty("动码")
    private String vCode;

    @ApiModelProperty("用户选择还款方式： WECHAT,ALIPAY,DEBIT")
    private String repayMethod;

    @ApiModelProperty("需要签协议支付的资方")
    private String bank;

    @ApiModelProperty("需要签协议支付的资金包")
    private String assetId;

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("溢缴款金额")
    private Integer overpaymentAmount;

    @ApiModelProperty("还款金额：灵活还款之类订单需要根据用户的该金额进行实际的还款处理")
    private Integer repayAmount;

    @ApiModelProperty("是否选中溢缴款")
    private Boolean overpaymentSelected;

    @ApiModelProperty("优惠券ID(不使用返回0)")
    private String couponId;

    @ApiModelProperty("优惠券优惠金额")
    private Integer couponValue;

    @ApiModelProperty("优惠券优惠类型")
    private String couponType;

    @ApiModelProperty("账期列表")
    private List<String> billCycleList;

    @ApiModelProperty("openId")
    private String openId;


    /**
     * 信息采集事件
     */
    @ApiModelProperty("event")
    private String event;

    /**
     * 信息采集correlationId
     */
    @ApiModelProperty("correlationId")
    private String correlationId;

    /**
     * 信息采集behaviorId
     */
    @ApiModelProperty("behaviorId")
    private String behaviorId;

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    @ApiModelProperty("traceId")
    private String traceId;

    @ApiModelProperty("手输标识：灵活还款之类订单金额是否用户手填")
    private Boolean manualAmountFlag;

    @ApiModelProperty("协议场景code-用户需要生成协议且已勾选")
    private String agreementCode;

    @ApiModelProperty("协议场景子code-用户需要生成协议且已勾选")
    private String agreementSubCode;

    @ApiModelProperty("需要验动码(在动码接口返回不需要验动码时false)")
    private Boolean needVerifyVcode = true;

    @ApiModelProperty("还享花账期by订单号的信息")
    private List<BillByOrderBo> billByOrderBoList;
}
