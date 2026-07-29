package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @Author: Qin Ling
 * @Description: 账单分期(重分期)响应体
 * @Date:Create：in 2020/4/20 10:50
 */
public class TFMRecalcStmtResp extends RespInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 合同号
     */
    @NotBlank(message = "合同号不能为空")
    @JsonProperty
    private String contrNo;

    /**
     * 账期(需要重分期的账期)
     */
    @NotBlank(message = "账期不能为空")
    @JsonProperty
    private String stmtNo;

    /**
     * 产品代码(重分期后新借据的产品代码)
     */
    @NotBlank(message = "产品代码不能为空")
    @JsonProperty
    private String productCd;


    /**
     * 子产品代码
     */
    @NotBlank(message = "子产品代码不能为空")
    @JsonProperty
    private String productSubCd;

    /**
     * 还款方式(重分期后新借据的还款方式，默认为等额本息)
     */
    @JsonProperty
    private String repayMethod;

    /**
     * 重分期后新借据的标签用于筛选子产品
     */
    @JsonProperty
    private String tag;


    /**
     * 重分期金额(重分期后新借据的金额)
     */
    @NotBlank(message = "重分期金额不能为空")
    @JsonProperty
    private BigDecimal recalcAmt;

    /**
     * 借据号(重分期后新借据的借据号)
     */
    @NotBlank(message = "借据号不能为空")
    @JsonProperty
    private String billNo;

    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

    public String getStmtNo() {
        return stmtNo;
    }

    public String getProductSubCd() {
        return productSubCd;
    }

    public void setProductSubCd(String productSubCd) {
        this.productSubCd = productSubCd;
    }

    public void setStmtNo(String stmtNo) {
        this.stmtNo = stmtNo;
    }

    public String getProductCd() {
        return productCd;
    }

    public void setProductCd(String productCd) {
        this.productCd = productCd;
    }

    public String getRepayMethod() {
        return repayMethod;
    }

    public void setRepayMethod(String repayMethod) {
        this.repayMethod = repayMethod;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public BigDecimal getRecalcAmt() {
        return recalcAmt;
    }

    public void setRecalcAmt(BigDecimal recalcAmt) {
        this.recalcAmt = recalcAmt;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }
}
