package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * 灵活还款二期配置信息
 *
 * @author gyk
 * @date 2022/07/19 3:55 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreeRepayConfigV2Info {

    //角标
    private String repayWayTag;

    //利率描述
    private String rateDesc;

    //不可用副标题（不可用时覆盖rateDesc）
    private String disabledSubTitle;

    //当还款方式为灵活还款时-dialog替换
    private String dialogMessage;

}
