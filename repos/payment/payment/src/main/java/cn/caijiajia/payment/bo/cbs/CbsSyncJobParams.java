package cn.caijiajia.payment.bo.cbs;

import lombok.Getter;
import lombok.Setter;

/**
 * CBS同步Job参数
 * 用于解析Job的externalData
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsSyncJobParams {

    /**
     * 渠道类型
     */
    private String channelType;

    /**
     * 每次查询的条数
     */
    private Integer pageSize;

    /**
     * 最大循环次数
     */
    private Integer maxLoop;

}
