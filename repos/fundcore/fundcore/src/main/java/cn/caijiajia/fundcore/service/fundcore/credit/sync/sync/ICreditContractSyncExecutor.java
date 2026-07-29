package cn.caijiajia.fundcore.service.fundcore.credit.sync.sync;

import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * 同步执行器
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 3:17 下午
 * @Version 1.0
 **/
public interface ICreditContractSyncExecutor {

    /**
     * 执行同步
     *
     * @param contractInfo
     */
    void sync(String bank, CreditContractInfo contractInfo, String uid, LendTransBo lendTransBo);
}
