package cn.caijiajia.fundcore.service.fundcore.repay.income.detail;

import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.domain.StageOrder;

/**
 * 记录还款明细信息
 *
 * @Author wangjingyuan
 * @Date 2020-01-09 17:00
 * @Version 1.0
 **/
public interface IRepayDetailLogService {

    /**
     * 保存还款明细
     *
     * @param repayDetail
     */
    void saveRepayDetail(TradeMsgDto.RepayDetail repayDetail, String refIncomeId, StageOrder order);
}
