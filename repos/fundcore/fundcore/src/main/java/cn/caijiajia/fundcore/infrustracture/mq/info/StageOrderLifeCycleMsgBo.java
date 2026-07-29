package cn.caijiajia.fundcore.infrustracture.mq.info;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 订单生命周期消息bo对象
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderLifeCycleMsgBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 订单号
     */
    private String uid;

    /**
     * 当前订单号bizSerial
     */
    private String bizSerial;

    /**
     * 状态
     * @see cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum
     */
    private String status;

    private String beforeStatus;

    /**
     * 附加扩展信息
     */
    private Map<String, Object> extInfo;

    private String msgId;

    private String msgPeriod;

    private String loanReceiptNo;

    private Integer amount;

    private Integer totalStage;

    private String hbStatus;

    private String fundStatus;

    private String transSerial;

    private Date bizDate;

    private Date orderCreatedAt;

    private Date orderUpdatedAt;

    private String accountNo;

    private String fundAccountNo;

    private String lendCardNo;

    private String cmsgNo;

    private String loanOrg;

    private String assetAttribute;

    private String creditCertNo;

    private String creditNo;

    private String creditStatus;

    private Integer creditLimit;

    private Integer creditAvaliableLimit;

    private String creditBankAccountNo;

    private String creditRsv1;

    private String creditRsv2;

    private String creditRsv3;

    private Date creditAt;

    private Date creditCreatedAt;

    private Date creditUpdatedAt;

    /**
     * 业务流节点执行时间
     */
    private Date bizExeTime;

}
