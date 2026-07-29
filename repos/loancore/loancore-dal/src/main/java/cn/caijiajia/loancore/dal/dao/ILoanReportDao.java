package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanReportDo;

import java.util.List;

/**
 * 保存上报信息
 * @author zfl
 * @date 2025/4/10 15:46
 */
public interface ILoanReportDao extends IBaseDao{

    /**
     * 保存或更新上报信息
     * @param loanReportDo 上报信息
     */
    void save(LoanReportDo loanReportDo);

    /**
     * 批量保存或更新上报信息
     * @param loanReportDos 上报信息
     */
    void save(List<LoanReportDo> loanReportDos);

    /**
     * 根据billNo查询上报信息
     * @param billNos 订单列表
     * @return 上报信息
     */
    List<LoanReportDo> findLoanReportDo(List<String> billNos);

    /**
     * 根据billNo查询上报信息
     * @param billNo 订单号
     * @return 上报信息
     */
    LoanReportDo findLoanReportDo(String billNo);

    /**
     * 根据用户uid查询上报信息
     * @param uid 用户uid
     * @return 上报信息
     */
    List<LoanReportDo> findLoanReportDoByUid(String uid);

    /**
     * 查询上报信息
     * @param uid 用户uid
     * @return 上报信息
     */
    List<LoanReportDo> findLoanReportDo(String uid,List<String> billNos);
}
