package cn.caijiajia.payment.service.common.task;

import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayAsyncTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayAsyncTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskOutput;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskInput;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskOutput;

/**
 * task 执行服务
 */
public interface TaskExecutorService {

    /**
     * 执行代收 task
     *
     * @param userPayTaskInput
     * @return
     */
    UserPayTaskOutput executeUserPayTask(UserPayTaskInput userPayTaskInput);

    /**
     * 执行代收结束后异步任务
     * @param userPayAsyncTaskInput
     * @return
     */
    UserPayAsyncTaskOutput executeUserPayAsyncTask(UserPayAsyncTaskInput userPayAsyncTaskInput);

    /**
     * 执行代付 task
     *
     * @param merchPayTaskInput
     * @return
     */
    MerchPayTaskOutput executeMerchPayTask(MerchPayTaskInput merchPayTaskInput);

    /**
     * 执行提现 task
     *
     * @param withdrawTaskInput
     * @return
     */
    WithdrawTaskOutput executeWithdrawTask(WithdrawTaskInput withdrawTaskInput);
    
}
