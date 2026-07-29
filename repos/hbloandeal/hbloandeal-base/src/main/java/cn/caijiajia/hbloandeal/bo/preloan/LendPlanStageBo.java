package cn.caijiajia.hbloandeal.bo.preloan;

import cn.caijiajia.hbloandeal.bo.configs.FeeRateData;
import lombok.*;

import java.util.Map;

/**
 * 预借款分期相关信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanStageBo {

    //分期对应的利率
    private Map<String, FeeRateData> feeRateConfigs;

    //调用LE的记息方式
    private String interestMethod;

    //借多久
    private String key;

    //免责声明
    private String disclaimers;

    //副标题
    private String subtitle;

    //公告
    private String stageNotice;
}
