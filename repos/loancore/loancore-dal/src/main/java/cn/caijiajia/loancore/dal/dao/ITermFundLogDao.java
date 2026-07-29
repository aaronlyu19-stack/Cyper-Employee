package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermFundLogDO;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/19 21:22
 */
public interface ITermFundLogDao extends IBaseDao {

    /**
     * 批量保存资金期供日志
     *
     * @param termFundLogDOList 资金期供日志列表
     */
    void saveAll(List<TermFundLogDO> termFundLogDOList);

    /**
     * 根据uid查询
     *
     * @param uid
     * @return
     */
    List<TermFundLogDO> findByUid(String uid);

    /**
     * 根据uid和bizSerial查询
     *
     * @param uid 用户uid
     * @param bizSerial 业务流水号
     * @return 资金期供日志
     */
    List<TermFundLogDO> findByUid(String uid, String bizSerial);
}
