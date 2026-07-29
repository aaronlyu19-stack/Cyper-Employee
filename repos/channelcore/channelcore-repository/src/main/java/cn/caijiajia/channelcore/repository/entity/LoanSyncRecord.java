package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <pre>
 * 账务同步记录表
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@Table(name = "loan_sync_record")
public class LoanSyncRecord {

    /**
     * 自增主键
     */
    @Id
    private Long id;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 请求流水号
     */
    private String requestSerial;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 渠道订单号
     */
    private String channelOrderNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 同步状态：PROCESSING-提交处理中，SUCCESS-提交成功，FAIL-提交失败
     */
    private String syncStatus;

    /**
     * 状态码
     */
    private String code;

    /**
     * 描述信息
     */
    private String msg;

    /**
     * 账务同步信息
     */
    private String loanSyncInfo;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
