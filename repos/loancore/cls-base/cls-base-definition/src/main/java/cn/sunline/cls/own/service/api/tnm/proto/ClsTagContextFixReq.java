package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 标签扩展字段修复
 * </pre>
 *
 * @author zhangfulong
 * @date 2022/12/26
 */
@ApiModel("标签扩展字段修复")
public class ClsTagContextFixReq extends ReqInfo{

    private static final long serialVersionUID = 1565403860944019405L;

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号")
    @JsonProperty
    private String billNo;

    /**
     * 原出让方
     */
    @ApiModelProperty(" 字段KEY")
    @NotBlank(message = "订单号")
    @JsonProperty
    private String filedKey;

    /**
     * 原出让方
     */
    @ApiModelProperty(" 原字段")
    @NotBlank(message = "订单号")
    @JsonProperty
    private String sourceFiled;

    @ApiModelProperty(" 目标字段")
    @NotBlank(message = "订单号")
    @JsonProperty
    private String targetFiled;

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getFiledKey() {
        return filedKey;
    }

    public void setFiledKey(String filedKey) {
        this.filedKey = filedKey;
    }

    public String getSourceFiled() {
        return sourceFiled;
    }

    public void setSourceFiled(String sourceFiled) {
        this.sourceFiled = sourceFiled;
    }

    public String getTargetFiled() {
        return targetFiled;
    }

    public void setTargetFiled(String targetFiled) {
        this.targetFiled = targetFiled;
    }
}
