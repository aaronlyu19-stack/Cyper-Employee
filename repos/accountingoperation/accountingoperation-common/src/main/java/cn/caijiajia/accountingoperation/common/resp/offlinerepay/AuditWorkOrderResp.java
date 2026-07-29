package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Date:2019/1/9
 * Time:上午11:50
 *
 * @author:lilongsheng
 */

@ApiModel("")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuditWorkOrderResp {

    @ApiModelProperty("")
    Map<String, Object> retMap;
}
