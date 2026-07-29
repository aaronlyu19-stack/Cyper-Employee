package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * lendengine 借款确认请求
 * @author liuchenglong
 * @date 2025-02-25 19:46
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendConfirmBO {
    /**
     * 用户Id
     */
    private String uid;

    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 借款发起渠道
     */
    private String lendSource;
    /**
     * 借款卡Id
     */
    private String lendCardId;
    /**
     * 还款卡Id
     */
    private String repayCardId;
    /**
     * 资方
     */
    private String assetBank;
    /**
     * 资金包
     */
    private String assetProductId;
    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 产品类型
     */
    private String product;
    /**
     * 产品编码，同产品工厂编码
     */
    private String productCd;
    /**
     * 优惠券Id
     */
    private String couponId;
    /**
     * 资方放款模式(断直连tag)
     */
    private String fundLendMode;
    /**
     * 为true时跳过动码验证
     */
    private Boolean skipVcode;
    /**
     * 大字段内容
     */
    private Map<String, Object> extField;
}
