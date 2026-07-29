package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



/**
 * <strong>H5借款提交消息</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5LendSubmitRequest extends RabbitRequestBody {
    private static final long serialVersionUID = 1226239091403009998L;

    private String channel;

    /** uid */
    private String uid;

    /** 业务流水号 */
    private String bizSerial;

    /** 借款卡Id */
    private String lendCardId;

    /** 资方 */
    private String assetBank;

    /** 资金包 */
    private String assetProductId;

    /** 借款金额 */
    private String lendAmount;

    /** 分期 */
    private String stage;

    /** 借款用途 */
    private String lendPurpose;

    /** 还款卡Id */
    private String repayCardId;

    /** 产品 */
    private String product;

    /** 产品编号 */
    private String productCd;

    /** 借款单号 */
    private String orderNo;

}
