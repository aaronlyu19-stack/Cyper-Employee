package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ElectronicBillDownloadConfig
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicBillDownloadConfig {

    private String appId;
    private String interfaceId;
    private String destBucket;
    private int batchSize = 100;

}
