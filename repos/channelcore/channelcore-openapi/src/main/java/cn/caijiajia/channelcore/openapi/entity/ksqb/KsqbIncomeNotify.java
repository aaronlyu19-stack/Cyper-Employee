package cn.caijiajia.channelcore.openapi.entity.ksqb;

import lombok.*;

/**
 * 收益
 * @author wuxiaoxing
 * @date 2024/5/15 14:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbIncomeNotify {

    /**
     * 日期
     * yyyy-MM-dd
     */
    private String incomeDate;

    /**
     * 收益（单位分）
     */
    private Long incomeAmount;

}
