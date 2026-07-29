package cn.caijiajia.loancore.component.bo.common;

import lombok.*;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 6:11 PM
 */
@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Setter
public class LoanChangeBO {

    /**
     * 借据号
     */
    private String billNo;
    /**
     * 主借据号(若有)
     */
    private String mainBillNo;

    private String assetId;
    private String channel;
    private String productCd;

    private Integer  termNo;

    /**
     * 日切逾期状态
     */
    private String preCutDayExceedStatus;

    /**
     * 日切逾期状态
     */
    private String postCutDayExceedStatus;

    /**
     * 分期数据
     */
    private List<TermChangeBO> termChangeBOS;

    public boolean isLoanChange(){
        return termChangeBOS.stream().anyMatch(TermChangeBO::isTermChange);
    }

    /**
     * 订单维度金额变更结果值
     */
    private List<LoanComponentChangeBO> loanComponentChangeBOS;

}
