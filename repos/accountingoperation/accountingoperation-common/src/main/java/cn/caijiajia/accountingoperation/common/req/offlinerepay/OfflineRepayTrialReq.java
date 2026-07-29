
package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.OfflineRepayTrialBo;
import io.swagger.annotations.ApiModel;
import lombok.*;

import java.util.List;

/**
 * date 2020/1/16
 * time 下午7:09
 *
 * @author lilongsheng
 */
@ApiModel("线下还款试算入参")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OfflineRepayTrialReq {
    private List<OfflineRepayTrialBo> offlineRepayTrialBos;
}