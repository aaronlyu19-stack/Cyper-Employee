package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import org.springframework.beans.factory.InitializingBean;

/**
 * 校验基类
 *
 * @author: wuqingwu
 * @create: 2025/02/11 16:55
 */
public abstract class BaseRepayValidate implements InitializingBean {

    public abstract void validate(RepayCheckPlanBO repayCheckPlanBO);

}

