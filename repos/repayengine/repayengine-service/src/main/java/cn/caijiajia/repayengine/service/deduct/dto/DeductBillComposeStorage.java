package cn.caijiajia.repayengine.service.deduct.dto;

import cn.caijiajia.repayengine.common.resp.StagePlanRepayTotalComponent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/12/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductBillComposeStorage {

    private DeductBillDefinition deductBillDefinition;

    private Map<String, StagePlanRepayTotalComponent> stagePlanRepayComponentMap;
}
