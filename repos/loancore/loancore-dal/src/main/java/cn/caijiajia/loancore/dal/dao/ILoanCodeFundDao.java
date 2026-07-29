package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;

import java.util.List;

/**
 * <pre>
 * 资金账务码存储层服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/26
 */
public interface ILoanCodeFundDao extends IBaseDao {


    /**
     * 批量保存资金账务码
     *
     * @param loanCodeFundList 资金账务码列表
     */
    void saveAll(List<LoanCodeFundDO> loanCodeFundList);

    /**
     * 根据uid查询
     * @param uid 用户uid
     * @return 资金账务码
     */
    List<LoanCodeFundDO> findByUid(String uid);

    /**
     * 根据uid和bizSerial查询
     * @param uid 用户uid
     * @param bizSerial 业务流水号
     * @return 资金账务码
     */
    List<LoanCodeFundDO> findByUid(String uid,String bizSerial);
}
