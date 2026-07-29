package cn.caijiajia.channelcore.service.bo.common;

import lombok.Getter;
import lombok.Setter;

/**
 * @description: 撞库策略配置
 * @author: xiajiyun
 * @createDate: 2023-03-23 3:41 下午
 */
@Getter
@Setter
public class AccessStrategyReduceConfig {

    /**
     * 降级时间,格式：14:23:39～18:29:38
     */
    private String reduceTime;

    /**
     * 统计撞库量的时间区间，如：0点～6点前累计准入撞库总量
     * 格式：00:00:00-05:59:59
     */
    private String assessZeroFuseTotalDate;

    /**
     * 统计撞库量的时间区间, 如：6点后～截止当前时间累计准入撞库总量
     * 格式：6:00:00-23:59:59
     */
    private String assessSixFuseTotalDate;

//    /**
//     * 统计准入撞库量级的平均值的时间,如：00:00:00～当前时间段 近3天准入撞库量级的平均值
//     * 格式：3
//     */
//    private Integer accessAverageValueDate;
//
//    /**
//     * 统计准入撞库量级的最大值的时间,如：00:00:00～当前时间段 近3天准入撞库量级的最大值
//     * 格式：3
//     */
//    private Integer accessMaxValueDate;

}
