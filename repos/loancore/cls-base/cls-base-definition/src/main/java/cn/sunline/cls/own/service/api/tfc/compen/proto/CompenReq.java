/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.compen.proto;

import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 贷款形态变更公共请求体
 * 
 * @author Lisy
 * @date 2017年3月17日
 * @version 1.0
 */
public class CompenReq extends ReqInfo {

	private static final long serialVersionUID = 1L;

    /**
     * 代偿合作方编号
     */
    @NotBlank(message = "合作方编号不能为空")
	@JsonProperty
    protected String compenCd;
    /**
     * 代偿类型
     */
    @NotNull(message = "代偿类型不能为空")
	@JsonProperty
    protected CompenType redeemType;
    /**
     * 合同号
     */
	@JsonProperty
    protected String contrtNo;
    /**
     * 借据号
     */
    @NotBlank(message = "借据号不能为空")
	@JsonProperty
    protected String billNo;
    /**
     * 代偿期数（代偿类型=期供）
     */
	@JsonProperty
    protected Integer termNo;
    /**
     * 外部代偿订单号
     */
	@NotBlank(message = "外部代偿订单号")
	@JsonProperty
    protected String exCompenOrderId;

    public String getCompenCd() {
        return compenCd;
    }

    public void setCompenCd(String compenCd) {
        this.compenCd = compenCd;
    }

    public CompenType getRedeemType() {
        return redeemType;
    }

    public void setRedeemType(CompenType redeemType) {
        this.redeemType = redeemType;
    }

    public String getContrtNo() {
        return contrtNo;
    }

    public void setContrtNo(String contrtNo) {
        this.contrtNo = contrtNo;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public String getExCompenOrderId() {
        return exCompenOrderId;
    }

    public void setExCompenOrderId(String exCompenOrderId) {
        this.exCompenOrderId = exCompenOrderId;
    }
}
