package cn.caijiajia.repayengine.service.clearing.repository.dto.billextend;

import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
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
public class ClearingBillExtend {

    private StageOrderV3Resp stageOrderV3Resp;
}
