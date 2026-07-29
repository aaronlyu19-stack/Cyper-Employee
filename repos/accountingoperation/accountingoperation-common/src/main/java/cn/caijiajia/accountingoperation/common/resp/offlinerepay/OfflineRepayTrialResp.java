
package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.OfflineRepayTrialBo;
import io.swagger.annotations.ApiModel;
import lombok.*;

import java.util.List;

/**
 * date 2020/1/16
 * time 下午6:55
 *
 * @author lilongsheng
 */
@ApiModel("工单入账日志响应参数")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayTrialResp {
    private List<OfflineRepayTrialBo> offlineRepayTrialBos;

}

