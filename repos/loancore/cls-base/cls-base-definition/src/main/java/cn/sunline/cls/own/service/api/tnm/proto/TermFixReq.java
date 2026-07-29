package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 分期修数请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/9/16
 */
@ApiModel("分期修数请求")
public class TermFixReq extends ReqInfo {
    private static final long serialVersionUID = 1565403860944019404L;

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    @JsonProperty
    private String billNo;
    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @JsonProperty
    private String termId;
    /**
     * 分期期数
     */
    @ApiModelProperty("分期期数")
    @NotNull(message = "分期期数不能为空")
    @JsonProperty
    private Integer termNo;
    /**
     * 修复类型
     */
    @ApiModelProperty("修复类型")
    @NotBlank(message = "修复类型不能为空")
    @JsonProperty
    private String fixType;
    /**
     * 扩展字段
     */
    @ApiModelProperty("扩展字段")
    @JsonProperty
    private String extend;
    /**
     * 用户Id
     */
    @ApiModelProperty("用户Id")
    @JsonProperty
    private String uid;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getTermId() {
        return termId;
    }

    public void setTermId(String termId) {
        this.termId = termId;
    }

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public String getFixType() {
        return fixType;
    }

    public void setFixType(String fixType) {
        this.fixType = fixType;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
}
