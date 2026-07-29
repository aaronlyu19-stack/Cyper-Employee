package cn.caijiajia.fundcore.service.fundcore.withdraw;

import cn.caijiajia.fundcore.bo.common.WithdrawHandleResult;
import cn.caijiajia.fundcore.bo.trans.IWithdrawTransBo;

/**
 * 提现服务接口
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 18:00
 * @Version 1.0
 **/
public interface IWithdrawService {

    /**
     * 查询提现结果
     *
     * @param transBo
     * @return
     */
    WithdrawHandleResult queryResult(IWithdrawTransBo transBo);

}
