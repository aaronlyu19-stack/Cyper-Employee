package cn.sunline.feignclient.model.tnq;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class TnqLoanSnapshotReqFeign extends ReqInfo {

    private static final long serialVersionUID = -870326164404587968L;
    /**
     * 用户id
     */
    @JsonProperty
    private String uid;
    /**
     * 订单号列表
     * 数量不超过20
     * 按快照创建时间降序返回
     */
    @JsonProperty
    private List<String> billNos;
    /**
     * 快照类型
     */
    @JsonProperty
    private String snapshotType;
}
