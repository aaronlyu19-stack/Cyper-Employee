package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

/**
 * 协议信息的同步配置
 *
 * @author caijiajia
 * @description 协议信息的同步配置
 * @date 2020/5/27
 */
@Data
public class PaymentContractSyncConfig {
    /**
     * 存储桶名称
     */
    private String bucketName;
    /**
     * 文件夹名称
     */
    private String folderName;
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
    /**
     * 线程数
     */
    private Integer threadSize = 2;
    /**
     * 每一批次处理的数大小batchSize
     */
    private Integer batchSize = 500;
}
