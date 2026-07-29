package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * 还款配置信息
 *
 * @author gyk
 * @date 2024/3/12 5:00 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayMethodConfigInfo {

    // 一期样式角标
    private String repayWayTag;

    // 一期还款方式标题
    private String repayWayTitle;

    // 一期可用副标题
    private String repayWaySubTitle;

    // 一期不可用副标题
    private String notAvailableSubTitle;

    // 二期样式角标
    private String repayWayTagV2;

    // 二期还款方式标题
    private String repayWayTitleV2;

    // 二期可用副标题
    private String rateDesc;

    // 二期不可用副标题
    private String disabledSubTitle;
}
