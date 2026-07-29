package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.dal.dao.IBatchSkipRecordDao;
import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.BatchSkipRecordConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXBatchSkipRecordMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.BatchSkipRecordPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ZHXBatchSkipRecordDaoImpl
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXBatchSkipRecordDaoImpl extends CommonBaseMapper<ZHXBatchSkipRecordMapper, BatchSkipRecordPo> implements IBatchSkipRecordDao {
    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void saveAll(List<BatchSkipRecordDO> batchSkipRecordDOS) {
        final List<BatchSkipRecordPo> batchSkipRecordPos = BatchSkipRecordConvert.INSTANCE.convertBatchSkipRecordPoList(batchSkipRecordDOS);
        super.saveOrUpdate(batchSkipRecordPos);
    }
}
