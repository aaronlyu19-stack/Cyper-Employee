package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2026/1/4 10:15 AM
 * @description: 借款试算流程埋点参数信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendPrepositionRecordParamsBo {

    /**
     * 是否需要强制协议弹窗（1-是，0-否）放在流程上下文，供后续埋点打印使用
     */
    private String needSelectContract;
}
