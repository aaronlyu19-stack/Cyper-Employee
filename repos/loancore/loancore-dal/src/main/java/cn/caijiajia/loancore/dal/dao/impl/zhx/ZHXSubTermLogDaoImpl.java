package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.ISubTermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubTermLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 21:00
 */
@Component
public class ZHXSubTermLogDaoImpl extends CommonBaseMapper<ZHXClsSubTermLogMapper, ClsSubTermLogPo> implements ISubTermLogDao {

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubTermLogPo po) {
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
    public void save(List<ClsSubTermLogPo> pos) {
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
    public void save(SubTermLogDO subTermLogDO) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveAll(List<SubTermLogDO> subTermLogDOS) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermLogDO> findByLoanSubLogUnionId(String uid, String logUnionId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> extBizOrderIdList) {
        throw new UnsupportedOperationException();
    }
}
