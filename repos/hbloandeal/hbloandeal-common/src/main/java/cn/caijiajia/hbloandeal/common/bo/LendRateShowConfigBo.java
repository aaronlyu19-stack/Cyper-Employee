package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * 年化利率位置对客展示内容配置
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateShowConfigBo {
    //利率展示类型
    private String type;
    //中文对客话术
    private String chineseMessage;
    //对客利率展示
    private String rateMessage;
}
