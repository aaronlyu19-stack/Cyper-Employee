package cn.caijiajia.payment.service.channel.allinpayrule;

import java.util.List;

public interface ChannelPayRule {

    List<Class<? extends PayLimitRule>> getChannelLimitRule();


}
