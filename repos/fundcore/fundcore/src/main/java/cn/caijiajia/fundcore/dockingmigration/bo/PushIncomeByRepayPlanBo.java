package cn.caijiajia.fundcore.dockingmigration.bo;

import lombok.*;

import java.util.List;

/**
 * 资金标准根据还款计划推送入账Job参数BO
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PushIncomeByRepayPlanBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 订单列表
     */
    private List<String> orderList;

    /**
     * OSS路径
     */
    private String ossPath;

    /**
     * OSS桶名称
     */
    private String ossBucket;
}