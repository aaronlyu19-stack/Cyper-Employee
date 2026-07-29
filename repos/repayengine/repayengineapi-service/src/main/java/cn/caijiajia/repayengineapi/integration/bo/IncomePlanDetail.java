package cn.caijiajia.repayengineapi.integration.bo;

import lombok.*;

import java.util.List;

/**
 * 入账分期明细
 *
 * @author: wuqingwu
 * @create: 2025/05/30 17:52
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomePlanDetail {

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 各成分金额明细
     */
    private List<PlanComponentInfo> planComponentInfoList;

}
