package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.CertificateRecordQueryReq;
import cn.caijiajia.loancore.common.req.CertificateSyncTaskCreateReq;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.CertificateQueryResp;
import cn.caijiajia.loancore.common.resp.CertificateSyncResp;
import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.gateway.OssClientProxy;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateSyncTaskConvert;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.repository.CertificateRepositoryProxy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 凭证管理服务
 * 负责凭证同步任务的创建、执行以及凭证记录的查询
 *
 * @author wangzhicheng
 * @date 2025-11-17
 **/
@Slf4j
@Service
public class CertificateService {

    @Autowired
    private Configs configs;
    @Autowired
    private OssClientProxy ossClientProxy;

    @Autowired
    private CertificateRepositoryProxy certificateRepositoryProxy;

    /**
     * 创建凭证同步任务
     * 将多个凭证同步任务批量保存到数据库，等待后续定时任务处理
     *
     * @param req 凭证同步任务创建请求，包含待同步的凭证任务列表
     * @return 凭证同步响应
     */
    public CertificateSyncResp createSyncTask(CertificateSyncTaskCreateReq req){
        // 批量转换
        List<CertificateSyncTaskDO> syncTaskDOList = CertificateSyncTaskConvert.INSTANCE.convertItemToDO(req.getTasks());
        // 批量保存
        certificateRepositoryProxy.batchSaveCertificateSyncTasks(filterSyncTasks(syncTaskDOList));
        return BaseResp.newSuccessResp(new CertificateSyncResp());
    }

    /**
     * 同步凭证文件
     * 根据分片参数获取待处理的凭证同步任务，验证OSS文件是否存在，更新任务状态并保存凭证记录
     *
     * @param shardingItem 分片索引，用于分布式任务处理
     * @param shardingTotal 分片总数，用于分布式任务处理
     * @param limit 每次处理的任务数量上限
     */
    public void syncCertificates(Integer shardingItem,
                                 Integer shardingTotal,
                                 Integer limit){
        List<CertificateSyncTaskDO> tasks = certificateRepositoryProxy.findCertificateSyncTasks(
                shardingItem,
                shardingTotal,
                limit
        );
        if (CollectionUtils.isEmpty(tasks)){
            return;
        }

        // 遍历任务，检查OSS文件是否存在，根据结果更新任务状态
        tasks.forEach(task -> {
            try {
                boolean exists = ossClientProxy.isOssFileExists(
                        configs.getOssConfig().getBucketName(),
                        task.getFilePath()
                );
                task.setTaskStatus(exists ? TaskStatus.SUCCESS.name() : TaskStatus.FAILED.name());
                if (!exists) {
                    task.setErrorMsg("凭证文件不存在");
                }
            } catch (Exception e) {
                task.setTaskStatus(TaskStatus.FAILED.name());
                task.setErrorMsg("检查OSS文件失败");
            }
        });

        certificateRepositoryProxy.saveCertificateRecord(tasks);
    }

    /**
     * 过滤待同步的凭证任务
     * 剔除已同步的凭证任务，返回剩余的待同步任务
     *
     * @param syncTaskDOList 待同步的凭证任务列表
     * @return 剩余的待同步任务列表
     */
    private List<CertificateSyncTaskDO> filterSyncTasks(List<CertificateSyncTaskDO> syncTaskDOList) {
        // 查询已存在的凭证记录
        List<CertificateRecordDO> existCertificates = findExistCertificates(syncTaskDOList);

        // 剔除已同步凭证
        return ClsCollectionUtil.removeExistingByTwoFields(
                syncTaskDOList,
                existCertificates,
                CertificateSyncTaskDO::getBillNo,
                CertificateSyncTaskDO::getCertificateType,
                CertificateRecordDO::getBillNo,
                CertificateRecordDO::getCertificateType
        );
    }

    /**
     * 查询已存在的凭证记录
     * 根据用户UID、订单号列表查询已存在的凭证记录
     *
     * @param tasks 凭证同步任务列表
     * @return 已存在的凭证记录列表
     */
    private List<CertificateRecordDO> findExistCertificates(List<CertificateSyncTaskDO> tasks) {
        List<String> uids = ClsCollectionUtil.extractToList(tasks, CertificateSyncTaskDO::getUid);
        List<String> billNos = ClsCollectionUtil.extractToList(tasks, CertificateSyncTaskDO::getBillNo);
        return certificateRepositoryProxy.findCertificateRecords(
                uids,
                billNos
        );
    }

    /**
     * 查询凭证记录
     * 根据用户UID、订单号列表和凭证类型查询凭证记录
     *
     * @param req 凭证记录查询请求
     * @return 凭证查询响应，包含符合条件的凭证记录列表
     */
    public CertificateQueryResp certificateQuery(CertificateRecordQueryReq req) {
        List<CertificateRecordDO> certificateRecords = certificateRepositoryProxy.findCertificateRecords(
                req.getUid(),
                req.getBillNos(),
                req.getCertificateType()
        );
        List<CertificateQueryResp.Certificate> certificates = CertificateConvert.INSTANCE.convert(certificateRecords);
        CertificateQueryResp resp = new CertificateQueryResp().setCertificates(certificates);
        return BaseResp.newSuccessResp(resp);
    }
}
