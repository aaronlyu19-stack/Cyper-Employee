package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 21:04
 */
@Component
public class ZHXTermLogDaoImpl extends CommonBaseMapper<ZHXClsTermLogMapper, ClsTermLogPo> implements ITermLogDao {

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(TermLogDO termLog) {
        final ClsTermLogPo clsTermLogPo = TermLogConvert.INSTANCE.convertTermLog(termLog);
        super.saveOrUpdate(clsTermLogPo);
    }

    @Override
    public void saveAll(List<TermLogDO> termLogList) {
        final List<ClsTermLogPo> clsTermLogPoList = TermLogConvert.INSTANCE.convertTermLogList(termLogList);
        super.saveOrUpdate(clsTermLogPoList);
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        return TermLogConvert.INSTANCE.convertTermLogDomainList(clsTermLogPoList);
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid, String billNo) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getBillNo, billNo)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        return TermLogConvert.INSTANCE.convertTermLogDomainList(clsTermLogPoList);
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> adjustIdList) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getAdjustType, loanEventEnum.name())
                .andIn(ClsTermLogPo::getAdjustId, adjustIdList)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        return TermLogConvert.INSTANCE.convertTermLogDomainList(clsTermLogPoList);
    }

    @Override
    public TermLogDO findTermLog(String uid, String termId) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getTermId, termId)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        final ClsTermLogPo clsTermLogPo = super.findFirst(clsTermLogPoList);
        return TermLogConvert.INSTANCE.convertTermLogDomain(clsTermLogPo);
    }

    @Override
    public List<TermLogDO> findByLoanUnionId(String uid, String adjustId) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getLogUnionId, adjustId)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        return TermLogConvert.INSTANCE.convertTermLogDomainList(clsTermLogPoList);
    }

    @Override
    public List<TermLogDO> findByAdjustId(String uid, String adjustId) {
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getAdjustId, adjustId)
        ;
        final List<ClsTermLogPo> clsTermLogPoList = baseMapper.findAllByCondition(condition);
        return TermLogConvert.INSTANCE.convertTermLogDomainList(clsTermLogPoList);
    }

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsTermLogPo po) {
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
    public void save(List<ClsTermLogPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据termId和adjustId查询分期日志
     *
     * @param uid      用户id
     * @param termId   分期ID
     * @param logUnionId logUnionId
     * @return 分期日志
     */
    public ClsTermLogPo findTermLogByTermIdAndLogUnionId(String uid, String termId, String logUnionId) {
        if (Objects.isNull(uid) || Objects.isNull(termId) || Objects.isNull(logUnionId)) {
            return null;
        }
        Condition<ClsTermLogPo> condition = new Condition<>(ClsTermLogPo.class);
        condition.and()
                .andEqual(ClsTermLogPo::getUid, uid)
                .andEqual(ClsTermLogPo::getTermId, termId)
                .andEqual(ClsTermLogPo::getLogUnionId, logUnionId);
        return baseMapper.findOne(condition);
    }

}
