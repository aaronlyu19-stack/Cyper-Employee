package cn.sunline.cls.base.service.api.comm.loan.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel("订单快照对象")
public class LoanSnapshotItem {

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    @JsonProperty
    private String billNo;
    /**
     * 快照类型
     */
    @ApiModelProperty(value = "快照类型")
    @JsonProperty
    private String snapshotType;
    /**
     * 分期快照列表
     */
    @ApiModelProperty(value = "分期快照列表")
    @JsonProperty
    private List<LoanTermNewItem> termSnapshots;
}
