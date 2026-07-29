package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 线下预约还款查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款查询请求")
public class OfflineReserveRepayQueryReq extends ReqInfo {

    private static final long serialVersionUID = -8744090247317517992L;
    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @JsonProperty
    protected String uid;
    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    @JsonProperty
    protected String name;
    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    @JsonProperty
    protected String mobile;
    /**
     * 预约渠道
     */
    @ApiModelProperty("预约号")
    @JsonProperty
    protected String reserveNo;
    /**
     * 预约渠道
     */
    @ApiModelProperty("预约渠道")
    @JsonProperty
    protected String reserveChannel;
    /**
     * 预约状态
     */
    @ApiModelProperty("预约状态")
    @JsonProperty
    protected List<String> reserveStatus;
    /**
     * 预约起始日期
     */
    @ApiModelProperty("预约起始日期")
    @JsonProperty
    protected Date reserveStartDate;
    /**
     * 预约结束日期
     */
    @ApiModelProperty("预约结束日期")
    @JsonProperty
    protected Date reserveEndDate;
    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    @JsonProperty
    protected String operator;


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }

    public String getReserveChannel() {
        return reserveChannel;
    }

    public void setReserveChannel(String reserveChannel) {
        this.reserveChannel = reserveChannel;
    }

    public Date getReserveStartDate() {
        return reserveStartDate;
    }

    public void setReserveStartDate(Date reserveStartDate) {
        this.reserveStartDate = reserveStartDate;
    }

    public Date getReserveEndDate() {
        return reserveEndDate;
    }

    public void setReserveEndDate(Date reserveEndDate) {
        this.reserveEndDate = reserveEndDate;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public List<String> getReserveStatus() {
        return reserveStatus;
    }

    public void setReserveStatus(List<String> reserveStatus) {
        this.reserveStatus = reserveStatus;
    }
}
