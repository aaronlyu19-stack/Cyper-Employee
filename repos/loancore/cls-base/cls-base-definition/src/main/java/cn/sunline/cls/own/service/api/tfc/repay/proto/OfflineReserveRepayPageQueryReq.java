package cn.sunline.cls.own.service.api.tfc.repay.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;


/**
 * <pre>
 * 线下预约还款分页查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款分页查询请求")
public class OfflineReserveRepayPageQueryReq extends OfflineReserveRepayQueryReq {


    private static final long serialVersionUID = 4739260201161163407L;
    /**
     * 分页条数
     */
    @ApiModelProperty("分页条数")
    @JsonProperty
    protected Integer pageSize;
    /**
     * 页码
     */
    @ApiModelProperty("页码")
    @JsonProperty
    protected Integer pageNo;
    /**
     * 预约状态
     */
    @ApiModelProperty("预约状态")
    @JsonProperty
    protected String reserveState;
    /**
     * 预约订单号
     */
    @ApiModelProperty("预约订单号")
    @JsonProperty
    protected String billNo;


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

    public String getReserveState() {
        return reserveState;
    }

    public void setReserveState(String reserveState) {
        this.reserveState = reserveState;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }
}
