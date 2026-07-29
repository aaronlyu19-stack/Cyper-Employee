package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.fundcore.bo.common.TradeMsgDto;

/**
 * @Author wangjingyuan
 * @Date 2020/6/15 11:23 上午
 * @Version 1.0
 **/
public interface ITradeMsgHandlerService {

    /**
     * 创建income信息
     *
     * @param repayDetail
     * @param incomeSerial
     * @param transLogId
     */
    void handleRepayDetailMsg(TradeMsgDto.RepayDetail repayDetail, String incomeSerial, String transLogId);

    /**
     * 创建transLog
     *
     * @param tradeMsgDto
     */
    default void createTransLog(TradeMsgDto tradeMsgDto) {

    }
}
