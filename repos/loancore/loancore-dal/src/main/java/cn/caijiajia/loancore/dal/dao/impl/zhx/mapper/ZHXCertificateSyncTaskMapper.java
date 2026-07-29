package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateSyncTaskPo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * ZHXCertificateSyncTaskMapper
 *
 * @author wangzhicheng
 **/
public interface ZHXCertificateSyncTaskMapper extends BizBaseMapper<CertificateSyncTaskPo> {

    List<CertificateSyncTaskPo> selectCertificateSyncTasks(@Param("taskStatus") String taskStatus,
                                                           @Param("shardingItem") Integer shardingItem,
                                                           @Param("shardingTotal") Integer shardingTotal,
                                                           @Param("limit") Integer limit);
}
