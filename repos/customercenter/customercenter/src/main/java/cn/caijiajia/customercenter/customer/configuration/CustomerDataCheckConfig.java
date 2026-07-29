package cn.caijiajia.customercenter.customer.configuration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 客户异常数据检查配置
 *
 * @author 付晓飞
 * @date 2025/3/31 15:22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDataCheckConfig {

    /**
     * 每次查询的条数
     */
    private Integer pageSize = 500;

    /**
     * 最大id
     */
    private Long maxId = Long.MAX_VALUE;

    /**
     * 经营计划key
     */
    private String bizKey = "PF-tradebiz-2025-04-141744613482387";

    /**
     * 标签和客户变更事件类型映射
     */
    private Map<String, String> tagCustomerEventMapper;

    /**
     * 增量数据灰度
     */
    private int incrementalDataGray;

    /**
     * 策略使用的特征输入项列表
     */
    private List<String> featureInputList = Arrays.asList("rt_usr_first_credit_time_all_heavy_new", "rt_usr_first_credit_time_all_light", "rt_usr_min_credit_audit_time_after_24_year");

}
