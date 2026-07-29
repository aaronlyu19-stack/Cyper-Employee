package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ISubLoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubLoanLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 20:59
 */
@Component
public class ZHXSubLoanLogDaoImpl extends CommonBaseMapper<ZHXClsSubLoanLogMapper, ClsSubLoanLogPo> implements ISubLoanLogDao {

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubLoanLogPo po) {
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    /**
     * 保存
     *
     * @param pos 中禾信订单
     */
    public void save(List<ClsSubLoanLogPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(SubLoanLogDO subLoanLogDO) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveAll(List<SubLoanLogDO> subLoanLogDOS) {
        throw new UnsupportedOperationException();
    }
}