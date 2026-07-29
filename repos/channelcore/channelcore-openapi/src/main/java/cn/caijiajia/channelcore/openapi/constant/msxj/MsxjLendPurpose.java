package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款用途
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjLendPurpose {

    PL01("家用电器"),
    PL02("数码产品"),
    PL03("国内教育"),
    PL04("出境留学"),
    PL05("装修"),
    PL06("婚庆"),
    PL07("旅游"),
    PL08("租赁"),
    PL14("医疗"),
    PL15("美容"),
    PL16("家具"),
    PL17("生活用品"),
    PL18("购物"),
    PL19("保险"),
    PL20("生育服务"),
    PL21("汽车加油"),
    PL22("修车保养"),
    PL27("绿色环保(绿色家电/日化)"),
    PL99("其他");

    private final String msg;
}
