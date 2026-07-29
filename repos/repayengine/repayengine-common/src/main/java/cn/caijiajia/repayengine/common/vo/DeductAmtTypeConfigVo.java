package cn.caijiajia.repayengine.common.vo;

import lombok.*;

/**
 * @description: 扣款渠道金额配置
 * @author: wuqingwu
 * @create: 2024/04/08 11:37
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductAmtTypeConfigVo {

    /**
     * 计算公式
     */
    private String expressionString;

    /**
     * 是否需要资方试算
     */
    private Boolean needFundTrial;

}
