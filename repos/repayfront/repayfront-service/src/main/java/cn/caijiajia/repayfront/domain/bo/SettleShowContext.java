package cn.caijiajia.repayfront.domain.bo;

import cn.caijiajia.repayfront.common.enums.EarlySettlePageType;
import lombok.*;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/22 10:56
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleShowContext {

    private String uid;

    /**
     * 订单号
     */
    private String orderNo;


    /**
     * 提前结清违约金
     */
    private Integer earlySettleFee;

    /**
     * 整笔订单优惠金额
     */
    private Integer orderRebateAmt;

    /**
     * 实际失效优惠金额
     */
    private Integer actualRebateAmt;


    /**
     * 流水号，用于埋点日志
     */
    private String bizSerial;

    /**
     * 场景码，用于埋点日志
     */
    private String sceneCode;

    /**
     * 提前结清挽留页展示类型
     */
    private EarlySettlePageType earlySettlePageType;

    /**
     * 是否展示提前结清违约金
     */
    private Boolean showEarlySettleFee;
}
