package cn.caijiajia.fundcore.repository;

import cn.caijiajia.fundcore.domain.EquityOrderLog;
import cn.caijiajia.fundcore.mapper.EquityOrderLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 *  权益订单日志 持久化操作
 *  @auth  ：majc
 *  @date  ：2025/6/23
 **/
@Component
public class EquityOrderLogRepository {

    @Autowired
    private EquityOrderLogMapper equityOrderLogMapper;

    /**
     *  保存权益订单日志
     * @param equityOrderLog 存储信息
     */
    public void saveLog(EquityOrderLog equityOrderLog) {
        equityOrderLogMapper.insertSelective(equityOrderLog);
    }
}
