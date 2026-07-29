package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.common.annotation.LogicalName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2023-05-06 19:21
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClsOrderBo {

    @ApiModelProperty("id")
    @NotEmpty(message = "id不能为空")
    @JsonProperty
    private Long id;

    @LogicalName("机构编号")
    private String org;

    @LogicalName("订单编号")
    private String orderId;

    @LogicalName("客户编号")
    private String custId;

    @LogicalName("客户唯一标识")
    private String uid;

    @LogicalName("产品代码")
    private String productCd;

    @LogicalName("借款账户编号")
    private String loanAcctNo;

    @LogicalName("借据编号")
    private String billNo;

    @LogicalName("账期")
    private String stmtNo;

    @LogicalName("支付机构代码")
    private String payOrgCd;

    @LogicalName("支付通道")
    private String payChannel;

    @LogicalName("订单类型")
    private String orderType;

    @LogicalName("订单摘要")
    private String orderBrief;

    @LogicalName("订单金额")
    private BigDecimal orderAmt;

    @LogicalName("订单状态")
    private String orderStatus;

    @LogicalName("成交金额")
    private BigDecimal dealAmt;

    @LogicalName("成交时间")
    private String dealTime;

    @LogicalName("业务日期")
    private String setupDate;

    @LogicalName("入账日期")
    private String postDate;

    @LogicalName("入账码")
    private String postingFlag;

    @LogicalName("返回码")
    private String respCode;

    @LogicalName("返回备注")
    private String respMemo;

    @LogicalName("外部返回码")
    private String exRespCode;

    @LogicalName("外部返回备注")
    private String exRespMemo;

    @LogicalName("发送时间")
    private String sendTime;

    @LogicalName("返回时间")
    private String respTime;

    @LogicalName("对账日期")
    private String clearDate;

    @LogicalName("对账状态")
    private String clearStatus;

    @LogicalName("对账备注")
    private String clearMemo;

    @LogicalName("联机标识")
    private String isOnline;

    @LogicalName("支付指令类型")
    private String instrType;

    @LogicalName("付款标志")
    private String payFlag;

    @LogicalName("终端类型")
    private String terminalType;

    @LogicalName("外部系统")
    private String exSystem;

    @LogicalName("原订单编号")
    private String origOrderId;

    @LogicalName("优惠券信息")
    private String coupInfo;

    @LogicalName("还款信息")
    private String repayInfo;

    @LogicalName("外部业务订单号")
    private String extBizOrderId;

    @LogicalName("外部订单类型")
    private String extOrderType;

    @LogicalName("贷款期数")
    private Integer loanTerm;

    @LogicalName("业务类型")
    private String businessType;

    @LogicalName("担保费")
    private BigDecimal guaranteeFee;

    @LogicalName("扣款工单类型")
    private String workOrderType;

    @LogicalName("锁期供详情")
    private String lockTermDetails;

    @LogicalName("渠道")
    private String channel;

    @LogicalName("创建时间")
    private String createdAt;

    @LogicalName("创建人")
    private String createdBy;

    @LogicalName("更新时间")
    private String updatedAt;

    @LogicalName("更新人")
    private String updatedBy;

    @LogicalName("乐观锁版本号")
    private Integer jpaVersion;
}
