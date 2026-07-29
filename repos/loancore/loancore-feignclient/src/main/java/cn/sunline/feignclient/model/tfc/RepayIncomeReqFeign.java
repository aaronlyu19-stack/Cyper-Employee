package cn.sunline.feignclient.model.tfc;

import java.util.Date;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;

/**
 * @Author: Qin Ling
 * @Description: 还款入账请求体
 * @Date:Create：in 2020/4/24 15:52
 */
public class RepayIncomeReqFeign extends ReqInfo {

    private static final long serialVersionUID = -8601512737308995192L;
    /**
     * 用户id
     */
    @NotBlank(message="用户id不能为空")
    @JsonProperty
    private String uid;

    /**
     * 还款流水号
     */
    @NotBlank(message="还款流水号不能为空")
    @JsonProperty
    private String origExtBizOrderId;

    /**
     * 还款日期
     */
    @JsonProperty
    private Date repayDate;


    /**
     * 借据号
     */
    @JsonProperty
    private List<String> billNoList;

    /**
     * 账期
     */
    @JsonProperty
    private String stmtNo;


    /**
     * 优惠券信息
     */
    @JsonProperty
    private CouponFeign coupon;

    /**
     * 总扣款金额
     */
    @NotNull(message="总扣款金额不能为空")
    @JsonProperty
    private Integer totalAmount;
    /**
     *扣款入账明细
     */
    @NotNull(message="扣款入账明细不能为空")
    @Valid
    @JsonProperty
    private List<IncomeBoFeign> repayIncomeBos;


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

    public CouponFeign getCoupon() {
        return coupon;
    }

    public void setCoupon(CouponFeign coupon) {
        this.coupon = coupon;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<IncomeBoFeign> getRepayIncomeBos() {
        return repayIncomeBos;
    }

    public void setRepayIncomeBos(List<IncomeBoFeign> repayIncomeBos) {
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
