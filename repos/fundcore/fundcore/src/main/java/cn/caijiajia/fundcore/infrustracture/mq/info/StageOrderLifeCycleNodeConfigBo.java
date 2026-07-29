package cn.caijiajia.fundcore.infrustracture.mq.info;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * "FundStandardCreditBeforeCheckProcess": {
 * 		"lifeCycleStatus": "CREDIT_PREPARE",
 * 		"nodeName": "授信校验",
 * 		"beanName": "fundStandardCreditBeforeCheckProcess",
 * 		"innerOut": "卡内部"
 *  }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderLifeCycleNodeConfigBo {

    /**
     * 节点配置Key: FundStandardCreditBeforeCheckProcess
     */
    private String nodeKey;

    /**
     * 节点名: lifeCycleStatus
     */
    private String nodeName;

    /**
     * 节点bean名
     */
    private String beanName;

    /**
     * 卡内部/外部
     */
    private String innerOut;

    /**
     * 订单生命周期状态
     */
    private String lifeCycleStatus;

    /**
     * 节点创建时间
     */
    private Date createdAt;

}
