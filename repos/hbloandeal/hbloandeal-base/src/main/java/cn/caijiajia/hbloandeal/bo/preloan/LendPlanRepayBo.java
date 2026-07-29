package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.*;

import java.util.Map;

/**
 * 预借款还款方式相关信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanRepayBo {

    //提示:每期固定金额还款
    private Map<String,String> tips;

    //怎么还
    private String titleKey;

    //每月等额
    private String titleValue;

    //首期应还话术
    private String repayPlanRichText;

    //角标
    private String tag;
}
