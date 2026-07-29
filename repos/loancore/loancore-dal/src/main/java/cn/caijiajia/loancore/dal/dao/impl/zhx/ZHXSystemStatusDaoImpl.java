package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ISystemStatusDao;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.DailyConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXKbSystemStatusMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.KbSystemStatusPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/8 14:46
 */
@Component
public class ZHXSystemStatusDaoImpl extends CommonBaseMapper<ZHXKbSystemStatusMapper, KbSystemStatusPo> implements ISystemStatusDao {

    @Autowired
    private ZHXKbSystemStatusMapper kbSystemStatusMapper;

    @Override
    public void save(SystemStatusDO systemStatus) {
        if (Objects.isNull(systemStatus)) {
            return;
        }
        KbSystemStatusPo kbSystemStatusPo = DailyConvert.INSTANCE.convertSystemStatus(systemStatus);
        if(Objects.isNull(kbSystemStatusPo.getId())){
            kbSystemStatusMapper.save(kbSystemStatusPo);
        }else{
            updateWithOptimisticLock(kbSystemStatusPo);
        }
    }

    @Override
    public SystemStatusDO findSystemStatus(String org) {
        Condition<KbSystemStatusPo> condition = new Condition<>(KbSystemStatusPo.class);
        condition.and()
                .andEqual(KbSystemStatusPo::getOrg, org);
        return DailyConvert.INSTANCE.convertSystemStatusDomain(kbSystemStatusMapper.findOne(condition));
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
