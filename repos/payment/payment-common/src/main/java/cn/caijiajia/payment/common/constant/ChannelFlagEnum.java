package cn.caijiajia.payment.common.constant;

/**
 * @author LiLinZhi
 * @date 2018-04-12 下午6:14
 */
public enum ChannelFlagEnum {
    DEFAULT("默认为原始渠道", 0),
    CONTRACT("协议验卡支付标识", 1);

    ChannelFlagEnum(String name, Integer channelFlag) {
        this.name = name;
        this.channelFlag = channelFlag;
    }

    private String name;

    private Integer channelFlag;

    public String getName() {
        return name;
    }

    public Integer getChannelFlag() {
        return channelFlag;
    }
}
