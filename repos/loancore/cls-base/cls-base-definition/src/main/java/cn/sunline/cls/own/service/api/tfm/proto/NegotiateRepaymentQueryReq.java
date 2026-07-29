package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:37
 */
@ApiModel("协商还款记录查询请求")
public class NegotiateRepaymentQueryReq extends LockReqInfo {

    private static final long serialVersionUID = -4770080880156302920L;

    @ApiModelProperty("业务流水号")
    @JsonProperty
    private String bizSerial;

    @ApiModelProperty("用户id")
    @JsonProperty
    private String uid;

    @ApiModelProperty("订单号")
    @JsonProperty
    private String orderNo;

    @ApiModelProperty("每页条数")
    @JsonProperty
    private Integer pageSize = 10;

    @ApiModelProperty("页数")
    @JsonProperty
    private Integer pageNo = 1;

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }
}