package cn.caijiajia.repayengine.domain.bo.strategy;

import lombok.*;

import java.util.List;

/**
 * @description: 还款模式策略出参
 * @author: wuqingwu
 * @create: 2024/04/02 14:20
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayStrategyOutputBo {

    /**
     * 顺序号
     */
    private Integer repaySeqNo;

    /**
     * 分期号列表
     */
    private List<String> planNoList;
}
