package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.ISubLoanFundLogDao;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubLoanFundLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 20:58
 */
@Component
public class ZHXSubLoanFundLogDaoImpl extends CommonBaseMapper<ZHXClsSubLoanFundLogMapper, ClsSubLoanFundLogPo> implements ISubLoanFundLogDao {

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubLoanFundLogPo po) {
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
    public void save(List<ClsSubLoanFundLogPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
