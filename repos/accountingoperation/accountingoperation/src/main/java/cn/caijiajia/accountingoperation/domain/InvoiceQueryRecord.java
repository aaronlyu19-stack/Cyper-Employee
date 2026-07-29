package cn.caijiajia.accountingoperation.domain;

import lombok.*;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 开票信息查询记录
 * 对应表: invoice_query_record
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "invoice_query_record")
public class InvoiceQueryRecord {

    @Id
    private Long id;

    /**
     * 业务流水号（同批次订单共享）
     */
    private String bizSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单类型: NON_JOINT/JOINT（非联合贷/联合贷）
     */
    private String orderType;

    /**
     * oneservice 异步查询ID
     */
    private String queryId;

    /**
     * 状态: PROCESSING/SUCCESS/FAILED
     */
    private String status;

    /**
     * 该订单查询结果(JSON)
     */
    private String result;

    /**
     * 轮询重试次数
     */
    private Integer retryCount;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
