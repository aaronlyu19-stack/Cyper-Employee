package cn.caijiajia.payment.service.channel.allinpayrule;

import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AllInContractPayChannelLimit implements ChannelPayRule {

    @Override
    public List<Class<? extends PayLimitRule>> getChannelLimitRule() {
        return (List)Lists.newArrayList(AllInContractPayContractNoLimitRule.class);
    }

}
