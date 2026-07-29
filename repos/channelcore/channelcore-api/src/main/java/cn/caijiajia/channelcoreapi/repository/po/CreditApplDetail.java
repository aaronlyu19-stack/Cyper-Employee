package cn.caijiajia.channelcoreapi.repository.po;

import java.time.LocalDateTime;

import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 授信明细对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "credit_appl_detail")
public class CreditApplDetail {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 订单号
     */
    private String creditApplyNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 渠道授信结果
     */
    private String creditResult;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 文件行号
     */
    private Integer lineNo;
    /**
     * 业务状态码
     */
    private String code;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 最后更新时间
     */
    private LocalDateTime updatedAt;
}
