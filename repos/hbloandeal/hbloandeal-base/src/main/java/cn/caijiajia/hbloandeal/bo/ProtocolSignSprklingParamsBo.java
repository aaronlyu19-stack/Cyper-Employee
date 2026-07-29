package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：协议签约策略调用基础参数
 * @date 2/2/23 10:29 AM
 * @Version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtocolSignSprklingParamsBo {

    @FlowNodeBizData(type = ContextBizDataType.UID)
    private String uid;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String loanLifeToken;

    /**
     * 唤起bizflowID
     */
    private String bizSerialId;


    /**
     * cardId
     */
    private String cardId;

    /**
     * 协议签约场景
     */
    private String scene;
    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 放款方产品
     */
    private String assetProductId;

    /**
     * 协议签约记录次数
     */
    private List<PaymentContractNoResp> paymentContractNoList;

    /**
     * 签约时间列表
     */
    private List<String> signList;

    /**
     * 资方知否需要签约
     */
    private Boolean assetNeedSign;

    /**
     * 协议签约场景 - 子场景
     */
    private String subScene;
}
