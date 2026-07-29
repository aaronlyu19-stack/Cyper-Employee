package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款试算业务对象
 *
 * @author liuchenglong
 * @date 2025-02-19 17:28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendEngineLendTrialBO {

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
     * 借款期数
     */
    private Integer stage;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 资产渠道业务类型
     */
    private String bizType;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 借款来源
     */
    private String lendSource;

    /**
     * 产品编码
     */
    private String productCd;

    /**
     * 优惠券id
     */
    private String couponId;

    /**
     * 渠道
     */
    private String channel;

    private Boolean supportEquity;

    /**
     * 是否使用过权益
     */
    private Boolean hasUsedEquity = false;


}
