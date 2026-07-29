package cn.caijiajia.customercenter.customer.bo;

import lombok.Data;

import java.util.Date;

/**
 * 功能: 客户卡实名变更配置
 *
 * @author 刘豪
 * @date 2025/9/24
 */

@Data
public class CardRealNameQueryConfig {
    /**
     * 最小ID
     */
    private Integer minId = 0;

    /**
     * 一次查询数据量
     */
    private Integer pageSize = 100;

    /**
     * 查询时间范围
     */
    private Date fromDate;
    private Date toDate;

    /**
     * redis 缓存时间,单位分钟
     */
    private Integer redisTimeOut =1440;
    /**
     * 是否关闭当前迁移任务
     */
    private boolean jobClose = true;

}
