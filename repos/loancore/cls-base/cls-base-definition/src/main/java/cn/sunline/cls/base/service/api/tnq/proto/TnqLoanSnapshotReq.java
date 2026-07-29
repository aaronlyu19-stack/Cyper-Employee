package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 订单快照查询请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Getter
@Setter
@ApiModel("订单快照查询请求对象")
public class TnqLoanSnapshotReq extends ReqInfo {
    private static final long serialVersionUID = -6229973403287469014L;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @JsonProperty
    private String uid;
    /**
     * 订单号列表
     * 数量不超过20
     * 按快照创建时间降序返回
     */
    @ApiModelProperty(value = "订单号列表")
    @JsonProperty
    private List<String> billNos;
    /**
     * 快照类型
     */
    @ApiModelProperty(value = "快照类型")
    @JsonProperty
    private String snapshotType;
}
