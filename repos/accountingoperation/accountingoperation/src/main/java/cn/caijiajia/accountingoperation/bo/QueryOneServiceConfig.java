package cn.caijiajia.accountingoperation.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * 开票信息查询 OneService 配置
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
public class QueryOneServiceConfig {
    /**
     * 联合贷订单查询 API_ID
     */
    private Long jointApiId;

    /**
     * 非联合贷订单查询 API_ID
     */
    private Long nonJointApiId;
}
