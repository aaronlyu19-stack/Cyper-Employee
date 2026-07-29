package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;

/**
 * @Author: gyk
 * @Date: Created in 下午6:56 2022/07/4
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendLocationStrategyDefault {

    //重资产、预借款、借款结果页
    private List<String> heavyPreLoanHomePageList;

    //轻资产
    private List<String> lightList;

    //默认
    private List<String> defaultList;
}
