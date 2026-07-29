package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Date:2019/1/9
 * Time:下午3:56
 *
 * @author:lilongsheng
 */
@ApiModel("获取工单详情响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderDetailResp {
    @ApiModelProperty("工单详情")
    List<Map<String, String>> workOrderInfo = Lists.newArrayList();
}
