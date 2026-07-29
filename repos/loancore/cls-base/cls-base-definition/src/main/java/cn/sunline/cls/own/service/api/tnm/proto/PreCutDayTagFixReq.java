package cn.sunline.cls.own.service.api.tnm.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-01-05 14:29
 **/

@ApiModel("日切预处理修复请求")
public class PreCutDayTagFixReq extends ReqInfo {
    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    @JsonProperty
    private String billNo;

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
