package cn.caijiajia.hbloandeal.borrow.bo;

import cn.caijiajia.hbloandeal.lend.v2.common.LoanSupplementInfo;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementListPageConfig {

    private String title;

    private String forceItemsTitle;

    private String optionItemsTitle;

    // 顶部配置
    private LoanSupplementInfo.TopInfo topInfo;

    // 按钮配置
    private LoanSupplementInfo.BottomBtnInfo bottomBtnInfo;

}
