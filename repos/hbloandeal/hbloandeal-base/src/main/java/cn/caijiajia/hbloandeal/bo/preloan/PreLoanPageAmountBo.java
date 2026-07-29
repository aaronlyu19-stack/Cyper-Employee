package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.*;

import java.util.Map;

/**
 * 预借款页面金额
 *
 * @author gyk
 * @date 2022/8/26 11:49 AM
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanPageAmountBo {

    //金额标题
    private String amountTitle;

    //按钮名称
    private String buttonName;

    //默认金额
    private Integer defaultAmount;

    //单位
    private Integer minUnit;

    //非全部借出失焦话术
    private String blurTip;

    //全部借出失焦话术
    private String fullAmountBlurTip;

    //金额栏位占位符
    private String placeholder;

    //全部借出提示话术
    private String fullExpenditureTip;

    //金额栏下方提示话术
    private Map<String,AmountTip> lendTipMarkdownMap;
    
    private String fullAmount;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AmountTip{
        // 实时提示
        private String realTimeTip;

        // toast提示
        private String toastTip;

        // 提交提示
        private String submitTip;

        // 失焦提示 - 竞品对齐计划
        private String blurTip;
    }
}
