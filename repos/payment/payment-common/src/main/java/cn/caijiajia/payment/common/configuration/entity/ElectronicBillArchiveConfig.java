package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 电子回单推送档案系统配置
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
public class ElectronicBillArchiveConfig {

    /**
     * 每批推送的数量
     */
    private Integer queryBatchSize = 100;

    /**
     * 单次推送数量
     */
    private Integer pushBatchSize = 50;

    /**
     * 档案系统接口地址
     */
    private String archiveSystemUrl;

}
