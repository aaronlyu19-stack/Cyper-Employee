package cn.caijiajia.repayengine.service.clearing.repository.dto.billextend;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.service.clearing.repository.constant.ClaimStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearingStageOrderInfo {

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 逾期状态
     */
    private String exceedStatus;

    /**
     * 理赔状态
     */
    private ClaimStatusEnum claimStatus;

    /**
     * 清分标识
     */
    private String splitAmountFlag;

    /**
     * 还款成分
     */
    private Map<ComponentsEnum, Integer> componentMap;
}
