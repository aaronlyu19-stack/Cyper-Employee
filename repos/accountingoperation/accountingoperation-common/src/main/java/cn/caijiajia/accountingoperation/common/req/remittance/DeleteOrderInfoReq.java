package cn.caijiajia.accountingoperation.common.req.remittance;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/20
 * time 下午2:40
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("删除退汇订单记录请求参数")
public class DeleteOrderInfoReq {
    @ApiModelProperty("行标识唯一")
    private List<String> serials;
}
