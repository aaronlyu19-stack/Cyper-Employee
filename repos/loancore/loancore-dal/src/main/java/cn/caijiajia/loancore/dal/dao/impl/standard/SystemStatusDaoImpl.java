package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ISystemStatusDao;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.KbSystemStatusEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.SystemStatusRepository;
import cn.caijiajia.loancore.dal.dao.mapper.DailyMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/4.
 */
@Component
public class SystemStatusDaoImpl implements ISystemStatusDao {

    @Autowired
    private SystemStatusRepository systemStatusRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(SystemStatusDO systemStatus) {
        final KbSystemStatusEntity kbSystemStatusEntity = DailyMapper.INSTANCE.convertSystemStatus(systemStatus);
        systemStatusRepository.save(kbSystemStatusEntity);
    }

    @Override
    public SystemStatusDO findSystemStatus(String org) {
        final KbSystemStatusEntity systemStatusEntity = systemStatusRepository.findByOrg(org);
        return DailyMapper.INSTANCE.convertSystemStatusDomain(systemStatusEntity);
    }
}
