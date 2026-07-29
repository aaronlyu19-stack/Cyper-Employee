package cn.sunline.cls.own.batch.loanarch;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.LoanArchData;

import java.util.List;

/**
 * <pre>
 * 按批次归档先关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public interface ClsLoanArchDataService {

    /**
     * 查询当前批次归档数据
     *
     * @param batNo
     * @param limit
     * @return
     */
    List<LoanArchData> queryArchLoanData(String batNo, Integer limit, Integer shardingTotal, Integer shardingItem);

    /**
     * 查询当前批次归档数据
     *
     * @param limit
     * @return
     */
    List<LoanArchData> queryArchTermData(String batNo, Integer limit, Integer shardingTotal, Integer shardingItem);

    /**
     * 查询已归档的订单数据
     * @param billNos
     * @return
     */
    List<ClsLoan> queryArchedLoanData(List<String> billNos);
}
