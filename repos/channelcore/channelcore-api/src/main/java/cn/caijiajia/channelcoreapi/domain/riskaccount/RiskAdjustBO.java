package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 风险调额调价通知
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
public class RiskAdjustBO {

    /**
     * 调整类型
     */
    private String adjustmentType;
    /**
     * 额度调整列表
     */
    private List<AdjustLimit> adjustLimitList;
    /**
     * 定价调整列表
     */
    private List<AdjustPrice> adjustPriceList;
    /**
     * 场景
     */
    private String scene;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务流水号
     */
    private String bizSerialNo;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 状态
     */
    private String status;


    /**
     * 额度调整
     *
     * @author wangtaotao
     */
    @Getter
    @Setter
    @ToString
    public static class AdjustLimit {
        /**
         * 临时额度过期时间
         */
        private Date temporaryExpiredAt;
        /**
         * 调额类型
         */
        private String adjustLimitType;
        /**
         * 调整类型
         */
        private String changeType;
        /**
         * 调整编码
         */
        private String adjustCode;
        /**
         * 额度
         */
        private Integer limit;
        /**
         * 调整原因
         */
        private String adjustReason;
        /**
         * 过期时间
         */
        private Date expireDate;
        /**
         * 业务类型
         */
        private String businessType;
    }


    /**
     * 定价调整
     *
     * @author wangtaotao
     */
    @Getter
    @Setter
    @ToString
    public static class AdjustPrice extends BaseNotifyBO {
        /**
         * 调整类型
         */
        private String msgType;
        /**
         * 用户等级
         */
        private String userLevel;
        /**
         * 渠道
         */
        private String channel;
        /**
         * 调整原因
         */
        private String adjustReason;
        /**
         * 产品编码
         */
        private String productCd;
        /**
         * 业务类型
         */
        private String businessType;
    }
}    