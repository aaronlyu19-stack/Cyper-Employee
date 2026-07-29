package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2019/1/9
 * Time:下午4:02
 *
 * @author:lilongsheng
 */
@ApiModel("获取分期计划响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StageOrderNoByUidResp {
    @ApiModelProperty("分期计划")
    private List<OfflineStagePlanResp> stageList = Lists.newArrayList();
    @ApiModelProperty("用户的name")
    private String name;
}
