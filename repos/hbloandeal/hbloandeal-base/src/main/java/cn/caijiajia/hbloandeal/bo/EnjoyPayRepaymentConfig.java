package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayRepaymentConfig {

    /**默认快速还款富文本*/
    private String defaultFastRepayRichText;

    /**正常快速还款富文本*/
    private String normalFastRepayRichText;

    /**逾期快速还款富文本*/
    private String overdueFastRepayRichText;

    /**正常还款按钮描述富文本*/
    private String normalFastRepayButtonRichText;

    /**还款中按钮描述富文本*/
    private String repayingFastRepayButtonRichText;

    /**正常我的账单按钮描述富文本*/
    private String normalMyBillButtonRichText;

}

