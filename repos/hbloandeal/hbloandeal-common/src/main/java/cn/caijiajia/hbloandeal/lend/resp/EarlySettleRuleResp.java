package cn.caijiajia.hbloandeal.lend.resp;

import lombok.*;

import java.util.List;

/**
 * 提前结清规则响应
 *
 * @author 陈烨婷
 * @date 2023/6/29 1:44 下午
 */

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EarlySettleRuleResp {

    private String buttonName;
    private String title;
    private String repaymentWayType;
    private boolean buttonShow = false;
    private String repaymentWayTypeDescribe;
    private String exampleTitle;
    private String exampleDescribe;
    private List<TableContent> tableContent;
    private String repayAmountDescribe;
    private String couponDescribe;
    private String earlySettlementTips;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableContent {
        private String stage;
        private String principal;
        private String fees;
    }
}
