package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;

import java.util.List;

/**
 * <pre>
 * 账务码配置存储层服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/26
 */
public interface ILoanCodeConfigDao extends IBaseDao {

    /**
     * 查询全部的账务码配置
     *
     * @param bizVersion 版本号
     * @return 账务码配置
     */
    List<LoanCodeConfigDO> queryLoanCodeConfig(int bizVersion);

    /**
     * 批量保存配置
     *
     * @param loanCodeConfigList 账务码配置
     */
    void save(List<LoanCodeConfigDO> loanCodeConfigList);

}
