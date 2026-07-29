package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermTagMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermTagPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zfl
 * @date 2025/3/29 20:43
 */
@Component
public class ZHXClsTermTagDaoImpl extends CommonBaseMapper<ZHXClsTermTagMapper, ClsTermTagPo> {

    @Autowired
    private ZHXClsTermTagMapper mapper;

    /**
     * 保存
     *
     * @param po 分期tag
     */
    public void save(ClsTermTagPo po) {
        saveOrUpdate(po);
    }

    /**
     * 根据uid和termId查询
     *
     * @param uid 用户uid
     * @param termId 分期id
     * @return 分期tag
     */
    public ClsTermTagPo findTermTag(String uid, String termId) {
        Condition<ClsTermTagPo> condition = new Condition<>(ClsTermTagPo.class);
        condition.and().andEqual(ClsTermTagPo::getUid, uid).andEqual(ClsTermTagPo::getTermId, termId);
        return mapper.findOne(condition);
    }
}
