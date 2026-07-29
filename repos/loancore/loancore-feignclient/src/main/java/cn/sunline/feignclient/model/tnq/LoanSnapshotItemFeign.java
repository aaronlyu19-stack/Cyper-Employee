package cn.sunline.feignclient.model.tnq;

import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 订单快照对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@Getter
@Setter
public class LoanSnapshotItemFeign {

    /**
     * 订单号
     */
    @JsonProperty
    private String billNo;
    /**
     * 快照类型
     */
    @JsonProperty
    private String snapshotType;
    /**
     * 分期快照列表
     */
    @JsonProperty
    private List<LoanTermNewItemFeignV2> termSnapshots;
}
