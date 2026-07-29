package cn.sunline.cls.own.service.api.tfc.repay.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 线下预约还款响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
@ApiModel("线下预约还款响应")
public class OfflineReserveRepayResp extends RespInfo {

    private static final long serialVersionUID = -5568383093155379032L;
    /**
     * 预约号
     */
    @ApiModelProperty("预约号")
    @JsonProperty
    private String reserveNo;

    public String getReserveNo() {
        return reserveNo;
    }

    public void setReserveNo(String reserveNo) {
        this.reserveNo = reserveNo;
    }
}
