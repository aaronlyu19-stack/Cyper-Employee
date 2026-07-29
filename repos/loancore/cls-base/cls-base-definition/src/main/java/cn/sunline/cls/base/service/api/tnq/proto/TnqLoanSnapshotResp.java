package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanSnapshotItem;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 订单快照查询响应对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Getter
@Setter
@ApiModel("订单快照查询响应对象")
public class TnqLoanSnapshotResp extends RespInfo {
    private static final long serialVersionUID = -3735710453869143057L;

    /**
     * 订单快照对象
     */
    @ApiModelProperty(value = "订单快照对象")
    @JsonProperty
    private List<LoanSnapshotItem> loanSnapshotItems;
}
