package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.IDataMigrateDetailDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.DataMigrateConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXDataMigrateDetailMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.DataMigrateDetailPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 21:06
 */
@Component
public class ZHXDataMigrateDetailImpl extends CommonBaseMapper<ZHXDataMigrateDetailMapper, DataMigrateDetailPo> implements IDataMigrateDetailDao {

    @Autowired
    private ZHXDataMigrateDetailMapper zhxDataMigrateDetailMapper;

    @Override
    public void save(DataMigrateDetailDO dataMigrateDetailDO) {
        if (Objects.isNull(dataMigrateDetailDO)) {
            return;
        }
        DataMigrateDetailPo dataMigrateDetailPo = DataMigrateConvert.INSTANCE.convertDataMigrateDetailPo(dataMigrateDetailDO);
        saveOrUpdate(dataMigrateDetailPo);
    }

    @Override
    public List<DataMigrateDetailDO> queryDataMigrateDetail(List<Long> taskIds, String detailStatus, Integer shardingTotal, Integer shardingItem, Integer limit) {
        ExceptionUtils.checkNotEmpty(taskIds, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "queryDataMigrateDetail taskIds empty");
        List<DataMigrateDetailPo> dataMigrateDetailPos = zhxDataMigrateDetailMapper.selectDataMigrateDetail(taskIds, detailStatus, shardingTotal, shardingItem, limit);
        return DataMigrateConvert.INSTANCE.convertDataMigrateDetailDO(dataMigrateDetailPos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
