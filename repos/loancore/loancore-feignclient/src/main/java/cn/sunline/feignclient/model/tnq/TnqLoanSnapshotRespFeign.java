package cn.sunline.feignclient.model.tnq;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class TnqLoanSnapshotRespFeign extends RespInfo {

    private static final long serialVersionUID = 7481957734957704452L;
    /**
     * 订单快照对象
     */
    @ApiModelProperty(value = "订单快照对象")
    @JsonProperty
    private List<LoanSnapshotItemFeign> loanSnapshotItems;
}
