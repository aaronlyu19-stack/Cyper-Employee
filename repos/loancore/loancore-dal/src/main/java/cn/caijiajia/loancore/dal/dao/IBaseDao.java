package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.function.enums.RepositoryMode;

/**
 * <pre>
 * 数据仓库层基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/4
 */
public interface IBaseDao {

    /**
     * 当前支持的存储模式
     *
     * @return 存储模式
     */
    RepositoryMode repositoryMode();

}
