package cn.caijiajia.fundcore.service.fundcore.lend.pre;

import cn.caijiajia.bankgateway.common.form.LendForm;

import java.util.Map;

/**
 * 订单及流程创建处理Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 11:37
 * @Version 1.0
 **/
public interface IPreLendService {

    /**
     * 放款前置处理
     *
     * @param lendForm
     * @return
     */
    Map<String, Object> lend(LendForm lendForm);
}
