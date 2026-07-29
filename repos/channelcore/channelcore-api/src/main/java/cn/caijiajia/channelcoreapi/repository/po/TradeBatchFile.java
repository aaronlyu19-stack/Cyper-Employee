package cn.caijiajia.channelcoreapi.repository.po;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 文件批处理表
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "bus_trade_batch_file")
public class TradeBatchFile {

    @Id
    @Column(name = "id")
    private Long id;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 文件类型
     */
    @Column(name = "file_type")
    private TradeBatchFileType fileType;

    /**
     * 文件唯一id
     */
    @Column(name = "file_uuid")
    private String fileUuid;

    /**
     * 批次号，默认yyyymmd
     */
    @Column(name = "batch_no")
    private String batchNo;

    /**
     * 上级批次号,默认：batch_no值；需要分拆文件
     */
    @Column(name = "superior_no")
    private String superiorNo;

    /**
     * 输入方式:输入（I）、输出（O）
     */
    @Column(name = "file_transfer")
    private TradeBatchFileTransfer fileTransfer;

    /**
     * 处理状态:初始化（R）、处理中(P)、处理成功(S)、处理失败(F)
     */
    @Column(name = "process_status")
    private TradeBatchFileStatus processStatus;
    
    /**
     * 业务状态码
     */
    @Column(name = "code")
    private ResponseEnum code;
    
    /**
     * 业务异常描述
     */
    @Column(name = "message")
    private String message;

    /**
     * 文件名
     */
    @Column(name = "file_name")
    private String fileName;

    /**
     * 文件地址
     */
    @Column(name = "address")
    private String address;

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
     * 分片总数
     */
    @Column(name = "sharding_total")
    private Integer shardingTotal;

}