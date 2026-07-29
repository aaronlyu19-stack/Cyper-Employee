package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.dal.dao.ICertificateSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateSyncTaskConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXBatchSkipRecordMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCertificateSyncTaskMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.BatchSkipRecordPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateRecordPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateSyncTaskPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ZHXCertificateSyncTaskDaoImpl
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXCertificateSyncTaskDaoImpl extends CommonBaseMapper<ZHXCertificateSyncTaskMapper, CertificateSyncTaskPo> implements ICertificateSyncTaskDao {

    @Autowired
    private ZHXCertificateSyncTaskMapper certificateSyncTaskMapper;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void batchSave(List<CertificateSyncTaskDO> syncTaskList) {
        if (CollectionUtils.isEmpty(syncTaskList)) {
            return;
        }
        List<CertificateSyncTaskPo> taskPos = CertificateSyncTaskConvert.INSTANCE.convertPO(syncTaskList);
        super.saveOrUpdate(taskPos);
    }

    @Override
    public List<CertificateSyncTaskDO> findCertificateSyncTasks(Integer shardingItem, Integer shardingTotal, Integer limit) {
        List<CertificateSyncTaskPo> certificateSyncTaskPos = certificateSyncTaskMapper.selectCertificateSyncTasks(
                TaskStatus.INIT.name(),
                shardingItem,
                shardingTotal,
                limit);
        return CertificateSyncTaskConvert.INSTANCE.convertDO(certificateSyncTaskPos);
    }

    @Override
    public List<CertificateSyncTaskDO> findAll() {
        List<CertificateSyncTaskPo> taskPos = certificateSyncTaskMapper.findAll();
        return CertificateSyncTaskConvert.INSTANCE.convertDO(taskPos);
    }

    @Override
    public void batchDelete(List<Long> ids) {
        super.deleteByPrimaryKeys(ids);
    }


}
