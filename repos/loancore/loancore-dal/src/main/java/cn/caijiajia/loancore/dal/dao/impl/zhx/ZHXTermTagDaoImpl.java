package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ITermTagDao;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermTagConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermTagMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermTagPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * ZHXTermTagDaoImpl
 * @description: ZHXTermTagDaoImpl
 * @author: zfl
 * @create: 2025-08-21 10:58
 **/

@Component
public class ZHXTermTagDaoImpl extends CommonBaseMapper<ZHXClsTermTagMapper, ClsTermTagPo> implements ITermTagDao {
    @Override
    public void save(TermTagDO termTag) {
        final ClsTermTagPo clsTermLogPo = TermTagConvert.INSTANCE.convertTermTagPo(termTag);
        super.saveOrUpdate(clsTermLogPo);
    }

    @Override
    public void save(List<TermTagDO> termTags) {
        List<ClsTermTagPo> clsTermTagPos = TermTagConvert.INSTANCE.convertTermTagPo(termTags);
        super.saveOrUpdate(clsTermTagPos);
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid) {
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermTagPo::getUid, uid);
        final List<ClsTermTagPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermTagConvert.INSTANCE.convertTermTagDo(clsTermPoList);
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid, String billNo) {
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermTagPo::getUid, uid)
                .andEqual(ClsTermTagPo::getBillNo, billNo);
        final List<ClsTermTagPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermTagConvert.INSTANCE.convertTermTagDo(clsTermPoList);
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid, List<String> billNoList) {
        if(CollectionUtils.isEmpty(billNoList)){
            return Collections.emptyList();
        }
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermTagPo::getUid, uid)
                .andIn(ClsTermTagPo::getBillNo, billNoList);
        final List<ClsTermTagPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermTagConvert.INSTANCE.convertTermTagDo(clsTermPoList);
    }

    @Override
    public TermTagDO findTermTag(String uid, String termId) {
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermTagPo::getUid, uid)
                .andEqual(ClsTermTagPo::getTermId, termId);
        ClsTermTagPo tagPo = baseMapper.findOne(condition);
        return TermTagConvert.INSTANCE.convertTermTagDo(tagPo);
    }

    @Override
    public List<TermTagDO> findTermTagByTermIds(String uid, List<String> termId) {
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andIn(ClsTermTagPo::getTermId, termId)
                .andEqual(ClsTermTagPo::getUid, uid);
        final List<ClsTermTagPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermTagConvert.INSTANCE.convertTermTagDo(clsTermPoList);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
