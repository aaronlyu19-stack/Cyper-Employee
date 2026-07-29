package cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend;

import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialResultComponent {

    /**
     * 订单维度还款成分信息
     */
    private List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList;

    /**
     * 分期维度还款成分信息
     * 已废弃：Vh3.1.0
     */
    private List<StagePlanRepayComponent> stagePlanRepayComponentList;

    /**
     * 订单维度还款成分信息
     * 已废弃：Vh3.1.0
     */
    private List<RepayComponentInfo> repayComponentInfoList;

}
