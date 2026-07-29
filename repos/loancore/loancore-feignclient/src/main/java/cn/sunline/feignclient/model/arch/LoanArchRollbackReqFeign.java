package cn.sunline.feignclient.model.arch;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 归档订单捞回请求
 *
 * @author changliang
 * @date 2026/4/1
 */

public class LoanArchRollbackReqFeign extends RespInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 用户id（预留分库分表路由）
     */
    @ApiModelProperty("用户uid")
    private String uid;

    /**
     * 订单号列表
     */
    @ApiModelProperty("订单号列表")
    private List<String> billNos;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public List<String> getBillNos() {
        return billNos;
    }

    public void setBillNos(List<String> billNos) {
        this.billNos = billNos;
    }
}
