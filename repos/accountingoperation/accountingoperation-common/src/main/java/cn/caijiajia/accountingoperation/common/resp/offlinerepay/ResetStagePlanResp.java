package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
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
 * Time:下午4:30
 *
 * @author:lilongsheng
 */
@ApiModel("重置分期响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class ResetStagePlanResp {
    @ApiModelProperty("分期信息")
    List<StagePlanDto> stagePlans = Lists.newArrayList();
}
