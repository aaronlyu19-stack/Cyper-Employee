package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve;

import java.util.Date;
import java.util.List;

/**
 * 还款明细文件解析
 *
 * @Author wangjingyuan
 * @Date 2019-08-28 19:13
 * @Version 1.0
 **/
public interface IRepayDetailResolveService {

    /**
     * 查询需要生成的还款计划，只能包含到期还款的和提前结清的
     *
     * @param execDt
     * @return
     */
    List<String> getStagePlans(Date execDt);
}
