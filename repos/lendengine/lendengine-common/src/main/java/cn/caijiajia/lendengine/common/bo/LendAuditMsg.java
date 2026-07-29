package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.base.BaseLendengineMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by roderickWang on 5/24/17.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendAuditMsg extends BaseLendengineMsg {
    private String uid;
    private Integer totalAmount;
    private Integer totalStages;
    private String cardShortNo;
    private Integer availableLimit;
    private String bankName;
    private String orderNo;
    private String trigger;
    private String businessType;
    private String orderType;
    //借款卡银行名称
    private String lendCardBankName;

    /**
     * 轻重资产
     */
    private String assetType;

    /**
     * 借款渠道
     */
    private String lendSource;

    /**
     * 风控实时降额标识
     */
    private String riskTeFlag;

    /**
     * 闪付卡号后4位
     */
    private String flashPayTailNumber;

    /**
     * 闪付银行名称
     */
    private String flashPayBankName;

}
