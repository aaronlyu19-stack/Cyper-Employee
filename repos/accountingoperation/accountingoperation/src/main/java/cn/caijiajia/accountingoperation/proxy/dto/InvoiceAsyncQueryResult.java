package cn.caijiajia.accountingoperation.proxy.dto;

import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 开票信息异步查询结果 DTO
 * 包含联合贷和非联合贷两组查询结果
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
public class InvoiceAsyncQueryResult {

    /**
     * 联合贷查询ID
     */
    private String jointQueryId;

    /**
     * 联合贷查询状态
     */
    private QueryStatusEnum jointQueryStatus;

    /**
     * 联合贷查询信息
     */
    private String jointQueryMsg;

    /**
     * 非联合贷查询ID
     */
    private String nonJointQueryId;

    /**
     * 非联合贷查询状态
     */
    private QueryStatusEnum nonJointQueryStatus;

    /**
     * 非联合贷查询信息
     */
    private String nonJointQueryMsg;
}
