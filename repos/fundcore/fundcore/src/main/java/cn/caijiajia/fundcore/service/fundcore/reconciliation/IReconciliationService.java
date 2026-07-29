package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import java.util.Date;

/**
 * 对账文件解析接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-24 16:00
 * @Version 1.0
 **/
public interface IReconciliationService {

    /**
     * 开始解析对账文件
     *
     * @param orderDate
     */
    void begin(Date orderDate, String type);
}
