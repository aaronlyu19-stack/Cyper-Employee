package cn.sunline.cls.own.service.api.tfc.repay.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * <pre>
 * 线下预约还款分页查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款分页查询响应")
public class OfflineReserveRepayPageQueryResp extends OfflineReserveRepayQueryResp {

    private static final long serialVersionUID = -8323788101434656273L;
    /**
     * 页码
     */
    @ApiModelProperty("页码")
    @JsonProperty
    protected Integer pageNo;
    /**
     * 总分页数
     */
    @ApiModelProperty("总分页数")
    @JsonProperty
    protected Integer totalPageNum;
    /**
     * 总预约条数
     */
    @ApiModelProperty("总预约条数")
    @JsonProperty
    protected Integer totalRecord;

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getTotalPageNum() {
        return totalPageNum;
    }

    public void setTotalPageNum(Integer totalPageNum) {
        this.totalPageNum = totalPageNum;
    }

    public Integer getTotalRecord() {
        return totalRecord;
    }

    public void setTotalRecord(Integer totalRecord) {
        this.totalRecord = totalRecord;
    }
}
