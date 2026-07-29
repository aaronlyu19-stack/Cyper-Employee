package cn.caijiajia.accountingoperation.bo.recreate;

import cn.caijiajia.loan.common.Coupon;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class RecreateOrderSnapshotExtBo {

    private String CreationSerial;

    private Date loanOrderCreatedAt;

    private Coupon coupon;

    private String channel;

    private String product;

    private String lendCardId;

    private String cusOrderNo;

    private String collaborativeEntity;

    private String reverseGuaranteeEntity;

    private String unionMasterReverseGuaranteeEntity;

    private String unionUnionReverseGuaranteeEntity;

    private BigDecimal fundInterestRate;

    /**
     * 是否amc放款
     * Y（是），N（否）
     */
    private String whetherAmc;

    /**
     * amc主体
     */
    private String amcCompany;
}
