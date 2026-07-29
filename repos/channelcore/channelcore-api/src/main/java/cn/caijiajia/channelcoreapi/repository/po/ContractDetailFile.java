package cn.caijiajia.channelcoreapi.repository.po;

import java.time.LocalDateTime;

import javax.persistence.Id;
import javax.persistence.Table;

import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 协议对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "contract_detail_file")
public class ContractDetailFile {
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
     * 协议场景
     */
    private ContractScene sceneType;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 模板Code
     */
    private String templateCode;
    /**
     * 文件路径
     */
    private String contractPath;
    /**
     * 桶名
     */
    private String bucketName;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 文件目录号
     */
    private Integer lineNo;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 业务状态码
     */
    private String code;
    /**
     * 业务描述
     */
    private String message;
    /**
     * 扩展信息
     */
    private String extendInfo;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 最后更新时间
     */
    private LocalDateTime updatedAt;
}
