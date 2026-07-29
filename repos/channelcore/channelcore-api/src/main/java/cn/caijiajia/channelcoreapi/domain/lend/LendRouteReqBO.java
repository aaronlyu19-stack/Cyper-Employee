package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * lendengine 借款路由请求
 *
 * @author liuchenglong
 * @date 2025-02-25 16:17
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendRouteReqBO {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 借款金额
     */
    private String lendAmount;
    /**
     * 期数
     */
    private String stage;
    /**
     * 产品编码
     */
    private String productCd;
    /**
     * 还款方式
     */
    private String repayType;
    /**
     * 业务流水
     */
    private String bizSerial;
    /**
     * 资产类型
     */
    private String assetType;
    /**
     * 优惠券id
     */
    private String couponId;

    private String lendSource;

}
