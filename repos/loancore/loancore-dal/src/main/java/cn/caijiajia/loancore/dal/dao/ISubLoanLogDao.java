package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.SubLoanLogDO;

import java.util.List;

/**
 * 子借据日志存储层接口
 * @author zfl
 * @date 2025/3/19 21:19
 */
public interface ISubLoanLogDao extends IBaseDao {
    /**
     * 保存借据
     *
     * @param subLoanLogDO 子借据日志对象
     */
    void save(SubLoanLogDO subLoanLogDO);

    /**
     * 保存借据
     *
     * @param subLoanLogDOS 子借据日志对象
     */
    void saveAll(List<SubLoanLogDO> subLoanLogDOS);
}
