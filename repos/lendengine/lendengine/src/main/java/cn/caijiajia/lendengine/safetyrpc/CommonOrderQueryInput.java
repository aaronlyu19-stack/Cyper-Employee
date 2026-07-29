package cn.caijiajia.lendengine.safetyrpc;

import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author handian
 * @Date 2022/2/10 10:27
 * @Description: 参考 {@link TNQBillReqFeign}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonOrderQueryInput {

    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("借据编号")
    @JsonProperty
    private List<String> orderNos;
    @ApiModelProperty("数据维度L|借据明细T|期供明细")
    private String range;
    @ApiModelProperty()
    private List<String> banks;
    @ApiModelProperty("业务类型")
    @JsonProperty
    private List<String> businessTypes;
    /**
     * 核心订单状态
     */
    private List<String> statuses;
    @Deprecated
    @ApiModelProperty("防腐层订单状态,新对接时避免使用")
    private List<String> lendStatus;


    //===========================LE
    /**
     * 轻资产订单状态
     */
    private List<String> applyStatus;
}
