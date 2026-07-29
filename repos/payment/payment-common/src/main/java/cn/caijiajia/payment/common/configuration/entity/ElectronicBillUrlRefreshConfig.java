package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ElectronicBillUrlRefreshConfig
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicBillUrlRefreshConfig {

    /**
     * 报文网关 appId
     */
    private String appId;

    /**
     * 报文网关 interfaceId
     */
    private String interfaceId;

    /**
     * 回单表查询每批数量
     */
    private int queryBatchSize = 100;

    /**
     * 回单调用 CBS 接口刷新每批数量
     */
    private int refreshBatchSize = 20;

}
