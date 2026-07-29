package cn.caijiajia.payment.service.channel.allinpayrule;

import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;

public interface PayLimitRule {

    boolean checkPayRuleV2(UserPayForm payForm);

}
