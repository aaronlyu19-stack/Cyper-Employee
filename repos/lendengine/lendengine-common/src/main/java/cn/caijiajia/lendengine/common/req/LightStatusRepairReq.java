package cn.caijiajia.lendengine.common.req;

import cn.caijiajia.lendengine.common.bo.RepairBo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月26日6:06 下午
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "轻资产订单状态修复请求")
public class LightStatusRepairReq {
    @NotNull(message = "repairBos不能为空")
    private List<RepairBo> repairBos;
}
