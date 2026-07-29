package cn.caijiajia.payment.common.configuration.entity;

import lombok.*;

/**
 * 协议表信息迁移读取基本配置信息
 *
 * @author yude
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContractNewTableConfig {

    private String ossBucketName;

    private Integer batchSaveSize;

    private String filePath;

}
