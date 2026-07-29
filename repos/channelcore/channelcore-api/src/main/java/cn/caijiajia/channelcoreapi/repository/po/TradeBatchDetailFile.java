package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 文件批处理详情表
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "bus_trade_batch_detail_file")
public class TradeBatchDetailFile {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 批次文件uuid
     */
    @Column(name = "batch_uuid")
    private String batchUuid;

    /**
     * 批次号，默认yyyymmdd
     */
    @Column(name = "batch_no")
    private String batchNo;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 文件内容
     */
    @Column(name = "context")
    private String context;

}