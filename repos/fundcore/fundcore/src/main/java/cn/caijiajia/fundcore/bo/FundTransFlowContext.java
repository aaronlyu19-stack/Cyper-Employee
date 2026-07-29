package cn.caijiajia.fundcore.bo;

import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FundTransFlowContext {

    /**
     * 流程流水号
     */
    private String bizSerial;

    /**
     * 业务key
     */
    private String bizKey;

    /**
     * 交易节点
     */
    private FundTransBizTypeEnum bizType;

    /**
     * 关联业务流水号
     */
    private String bizNo;

    /**
     * 关联业务参数
     */
    private Object bizParam;

    private FundTransFLowStatusEnum flowStatus;



}
