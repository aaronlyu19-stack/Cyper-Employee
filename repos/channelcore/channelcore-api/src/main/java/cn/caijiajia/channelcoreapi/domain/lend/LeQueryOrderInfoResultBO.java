package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * lendengine 查询订单信息结果
 *
 * @author liuchenglong
 * @date 2025-02-25 20:07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeQueryOrderInfoResultBO {

    /**
     * 订单信息列表
     */
    private List<LeQueryOrderInfoResultBO.OrderInfoBo> orderInfoBos;

    @Getter
    @Setter
    @ToString
    @Accessors(chain = true)
    public static class OrderInfoBo {
        /**
         * uid
         */
        private String uid;
        /**
         * 订单号
         */
        private String orderNo;
        /**
         * 流水号
         */
        private String bizSerial;
        /**
         * 订单状态
         */
        private String lendStatus;
        /**
         * 放款银行
         */
        private String assetBank;
        /**
         * 资方资产编号
         */
        private String assetProductId;
        /**
         * 期数
         */
        private Integer stage;
        /**
         * 放款金额
         */
        private Integer lendAmount;
        /**
         * 放款卡id
         */
        private String lendCardId;
        /**
         * accountType
         */
        private String accountType;
        /**
         * 业务类型
         */
        private String bizType;
        /**
         * 借款渠道
         */
        private String lendSource;
        /**
         * 订单创建日期
         */
        private Date createdAt;
        /**
         * 对客订单号
         */
        private String cusOrderNo;
        /**
         * 订单申请时间
         */
        private Date applyTime;
        /**
         * 借款类型，预借款「PRELOAN」或正式借款「LOAN」
         */
        private String lendType;
        /**
         * 父流水号
         */
        private String parentBizSerial;
        /**
         * 申请金额
         */
        private Integer applyPrincipal;
        /**
         * 是否降额借款
         */
        private boolean reduceLend;
        /**
         * 资金标签
         */
        private String fundTag;
        /**
         * 借款用途
         */
        private String lendPurpose;
    }
}
