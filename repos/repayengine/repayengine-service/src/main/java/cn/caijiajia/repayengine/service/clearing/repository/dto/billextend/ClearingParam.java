package cn.caijiajia.repayengine.service.clearing.repository.dto.billextend;

import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StageOrderV3Req;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingParam {

    private ClearingStageOrderInfo orderInfo;

    private StageOrderV3Req stageOrderV3Req;
}
