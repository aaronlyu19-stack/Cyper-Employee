package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 结清证明申请记录
 *
 * @author liuchenglong
 * @date 2025-09-01 15:20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "settle_cert_record")
public class SettleCertRecord {

    /**
     * 自增主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道请求流水号
     */
    @Column(name = "request_serial")
    private String requestSerial;

    /**
     * 内部用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 外部用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 渠道订单号
     */
    @Column(name = "channel_loan_id")
    private String channelLoanId;

    /**
     * 内部订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 资金方
     */
    @Column(name = "bank")
    private String bank;

    /**
     * 资金包
     */
    @Column(name = "asset_id")
    private String assetId;

    /**
     * 结清证明信息
     */
    @Column(name = "settle_cert_info")
    private String settleCertInfo;

    /**
     * 结清证明状态（ISSUING:开具中|ISSUED:已开具）
     */
    @Column(name = "settle_cert_status")
    private SettleCertStatusEnum settleCertStatus;

    /**
     * 文件桶名
     */
    @Column(name = "file_bucket_name")
    private String fileBucketName;

    /**
     * 文件详细地址
     */
    @Column(name = "file_path")
    private String filePath;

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
}
