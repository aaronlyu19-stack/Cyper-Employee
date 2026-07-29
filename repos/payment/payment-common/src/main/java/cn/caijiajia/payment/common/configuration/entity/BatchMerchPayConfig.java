package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

@Data
public class BatchMerchPayConfig {

    /**
     * 批量代付开关
     */
    private boolean batchMerchPaySwitch = false;

    /**
     * 开始页码
     */
    private int pageNo = 1;

    /**
     * 每次捞的数据
     */
    private int pageSize = 500;

    /**
     * 核心线程数
     */
    private int corePoolSize = 10;

    /**
     * 最大线程数
     */
    private int maxPoolSize = 10;

    /**
     * 业务code
     */
    private String bizCode = "repay_refund";

    /**
     * 单笔交易发送完等待时间, 如果不需要休眠则配置成 <=0
     */
    private Integer sleepTime = 100;

    private String subjectRemark = "特惠返还";

}
