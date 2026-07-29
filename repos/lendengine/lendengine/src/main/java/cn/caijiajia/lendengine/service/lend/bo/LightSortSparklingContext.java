package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 轻资产排序策略上下文
 *
 * @author fuxiaofei
 * at 2022/9/13 4:11 下午
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LightSortSparklingContext {

    /**
     * 前置阶段
     */
    private LightFundRouteStepEnum fundSource;

    /**
     * 同一流程前面策略透传结果
     */
    private List<String> bankNameList;

    /**
     * 是否允许轻资产路由策略露出预借款
     * 1-允许
     * 0-不允许
     */
    private Integer allowPreLoan = 0;

    /**
     * 是否预借款
     */
    private boolean lightPreLoan;

    /**
     * 排序策略输出结果
     */
    private LightSortSparklingResult lightSortSparklingResult;

}
