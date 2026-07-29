package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * 灵活还款配置信息
 *
 * @author gyk
 * @date 2022/5/25 6:55 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreeRepayConfigInfo {

    private String repayWayTag;

    private String repayWaySubTitle;

    private String notAvailableSubTitle;
}
