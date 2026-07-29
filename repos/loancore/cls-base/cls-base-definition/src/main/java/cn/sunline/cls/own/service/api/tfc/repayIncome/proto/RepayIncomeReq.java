package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 还款入账请求体
 * @Date:Create：in 2020/4/24 15:52
 */
@ApiModel("还款入账请求对象")
public class RepayIncomeReq extends ReqInfo {

    private static final long serialVersionUID = -1944140209638123223L;
    /**
     * 用户id
     */
	@ApiModelProperty("用户id")
    @NotBlank(message="用户id不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    /**
     * 还款流水号
     */
	@ApiModelProperty("还款流水号")
    @NotBlank(message="还款流水号不能为空")
    @JsonProperty
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String origExtBizOrderId;

    /**
     * 还款日期
     */
	@ApiModelProperty("还款日期")
    @JsonProperty
    private Date repayDate;


    /**
     * 借据号
     */
	@ApiModelProperty("借据号")
    @JsonProperty
    private List<String> billNoList;

    /**
     * 账期
     */
	@ApiModelProperty("账期")
    @JsonProperty
    private String stmtNo;


    /**
     * 优惠券信息
     */
	@ApiModelProperty("优惠券信息")
    @JsonProperty
    private Coupon coupon;

    /**
     * 总扣款金额
     */
	@ApiModelProperty("总扣款金额")
    @NotNull(message="总扣款金额不能为空")
    @JsonProperty
    private BigDecimal totalAmount;
    /**
     *扣款入账明细
     */
	@ApiModelProperty("扣款入账明细")
    @NotNull(message="扣款入账明细不能为空")
    @Valid
    @JsonProperty
    private List<IncomeBo> repayIncomeBos;


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrigExtBizOrderId() {
        return origExtBizOrderId;
    }

    public void setOrigExtBizOrderId(String origExtBizOrderId) {
        this.origExtBizOrderId = origExtBizOrderId;
    }

    public Date getRepayDate() {
        return repayDate;
    }

    public void setRepayDate(Date repayDate) {
        this.repayDate = repayDate;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public void setCoupon(Coupon coupon) {
        this.coupon = coupon;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<IncomeBo> getRepayIncomeBos() {
        return repayIncomeBos;
    }

    public void setRepayIncomeBos(List<IncomeBo> repayIncomeBos) {
        this.repayIncomeBos = repayIncomeBos;
    }

    public List<String> getBillNoList() {
        return billNoList;
    }

    public void setBillNoList(List<String> billNoList) {
        this.billNoList = billNoList;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }
}
