package cn.caijiajia.channelcoreapi.repository.po;

import java.time.LocalDateTime;

import javax.persistence.Id;
import javax.persistence.Table;

import cn.caijiajia.channelcoreapi.constants.loan.CertificateType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 凭证记录表
 *
 * @author wangtaotao
 * @date 2025-11-20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "certificate_detail_file")
public class CertificateDetailFile {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 用户UID
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 资方
     */
    private String bank;
    /**
     * 凭证类型：LOAN-放款凭证 COMPENSATION-代偿凭证 BUYBACK-回购凭证
     */
    private CertificateType certificateType;
    /**
     * 桶名
     */
    private String bucketName;
    /**
     * 凭证文件OSS路径
     */
    private String filePath;
    /**
     * 文件目录号
     */
    private Integer lineNo;
    /**
     * 业务状态码
     */
    private String code;
    /**
     * 业务描述
     */
    private String message;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}