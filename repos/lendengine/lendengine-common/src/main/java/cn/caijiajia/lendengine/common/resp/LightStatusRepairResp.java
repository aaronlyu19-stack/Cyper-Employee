package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.RepairBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月26日6:15 下午
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "轻资产订单状态修复响应")
public class LightStatusRepairResp {

    @ApiModelProperty("失败修复信息")
    private List<RepairBo> failRepairs;
}
