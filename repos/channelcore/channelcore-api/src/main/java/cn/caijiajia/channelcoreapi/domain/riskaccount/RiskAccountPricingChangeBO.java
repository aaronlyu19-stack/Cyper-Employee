package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 调价通知业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
public class RiskAccountPricingChangeBO extends BaseBO {

    /**
     * 调价明细
     */
    private List<RiskAccountPricingChangeDetailBO> adjustPriceList;

    /**
     * 用户id
     */
    private String uid;


    /**
     * 调价明细
     *
     * @author wangtaotao
     */
    @Getter
    @Setter
    @ToString
    public static class RiskAccountPricingChangeDetailBO extends BaseNotifyBO {


        /**
         * 业务流水号
         */
        private String bizSerial;

        /**
         * 业务流水号-定价
         */
        private String batchNo;

        /**
         * 产品code
         */
        private String productCd;

        /**
         * 调整原因
         */
        private String adjustReason;

        /**
         * 调整类型
         */
        private String msgType;

        /**
         * 年化利率-调整后
         */
        private BigDecimal annualFeeRate;

        /**
         * 年化利率-调整前
         */
        private BigDecimal beforeAnnualFeeRate;

        /**
         * 调整类型
         */
        private RiskAccountOperationEnum operation;

        /**
         * 定价调整明细
         */
        private List<RiskAccountPricingChangeStageDetailBO> priceDetailList;

    }

    /**
     * 分期调价明细
     *
     * @author wangtaotao
     */
    @Getter
    @Setter
    @ToString
    public static class RiskAccountPricingChangeStageDetailBO {

        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 年化利率-调整后
         */
        private BigDecimal feeValue;

        /**
         * 年化利率-调整前
         */
        private BigDecimal beforeFeeValue;
    }
}
