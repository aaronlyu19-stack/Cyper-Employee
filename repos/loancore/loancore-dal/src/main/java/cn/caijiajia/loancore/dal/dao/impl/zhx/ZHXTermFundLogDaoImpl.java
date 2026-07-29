package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ITermFundLogDao;
import cn.caijiajia.loancore.dal.dao.domain.TermFundLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermFundLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermFundLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中禾信资金期供日志存储层实现
 *
 * @author zfl
 * @date 2025/3/19 21:02
 */
@Component
public class ZHXTermFundLogDaoImpl extends CommonBaseMapper<ZHXClsTermFundLogMapper, ClsTermFundLogPo> implements ITermFundLogDao {
    @Autowired
    private ZHXClsTermFundLogMapper termFundLogMapper;

    /**
     * 保存中禾信资金期供日志
     *
     * @param po 中禾信资金期供日志
     */
    public void save(ClsTermFundLogPo po) {
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    /**
     * 保存中禾信资金期供日志
     *
     * @param pos 中禾信资金期供日志
     */
    public void save(List<ClsTermFundLogPo> pos) {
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
    public void saveAll(List<TermFundLogDO> termFundLogDOList) {
        final List<ClsTermFundLogPo> clsTermFundLogPos = TermFundLogConvert.INSTANCE.convertTermFundLogList(termFundLogDOList);
        this.save(clsTermFundLogPos);
    }

    @Override
    public List<TermFundLogDO> findByUid(String uid) {
        Condition<ClsTermFundLogPo> condition = new Condition<>(ClsTermFundLogPo.class);
        condition.and().andEqual(ClsTermFundLogPo::getUid, uid);
        List<ClsTermFundLogPo> orderFundPos = termFundLogMapper.findAllByCondition(condition);
        return TermFundLogConvert.INSTANCE.convertTermFundLogDomainList(orderFundPos);
    }

    @Override
    public List<TermFundLogDO> findByUid(String uid, String bizSerial) {
        Condition<ClsTermFundLogPo> condition = new Condition<>(ClsTermFundLogPo.class);
        condition.and()
                .andEqual(ClsTermFundLogPo::getUid, uid)
                .andEqual(ClsTermFundLogPo::getAdjustId, bizSerial);
        List<ClsTermFundLogPo> orderFundPos = termFundLogMapper.findAllByCondition(condition);
        return TermFundLogConvert.INSTANCE.convertTermFundLogDomainList(orderFundPos);
    }
}
