package cn.caijiajia.loancore.component.bo.common;


import lombok.*;

/**
 * <pre>
 * dp2oss配置
 * </pre>
 *
 * @author zhangfulong
 * @date 2022/5/22
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DataMigrateConfig {

    /**
     * OSS桶
     */
    private String bucketName = "lattebank-bigdata-dp-ads-app-recon";
    /**
     * 大数据账户
     */
    private String bigdataAccount = "bigdata";

    /**
     * fileKey
     */
    private String fileKey = "dp_ads_app_recon.db";

    /**
     * fileKey
     */
    private String schema = "ads_app_recon";

    /**
     * 指定分区
     */
    private String assignedPartition;

    /**
     * datacatalog标记
     */
    private Boolean dpDatacatalogFlag = false;

    /**
     * 环境
     */
    private String dpDatacatalogEnv = "PROD";
}

