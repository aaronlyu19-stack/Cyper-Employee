package cn.caijiajia.fundcore.enums.repay;

/**
 * Created by zhanghao on 2019/6/26.
 */
public enum RepayChannelTypeEnum {
    /**
     * CUSTOM, 自定义还款渠道，特殊逻辑需要自定义还款渠道，在fundcore_repay_channel_config_v2配置该key, value配置任意string即可,
     *      自定义方法需要实现IRepayChannelCustom
     *
     * ALL_CASE, 默认所有的CASE，都走指定的渠道，渠道必须是RepayChannelEnum中所包含的。
     *
     * IS_MARGINED, 配置代偿后的还款渠道，默认代偿前走资方渠道
     */
    CUSTOM,
    ALL_CASE,
    IS_MARGINED
}
