package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;

import java.util.List;

/**
 * 凭证记录存储层服务接口
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
public interface ICertificateRecordDao extends IBaseDao {

    /**
     * 批量保存凭证记录
     *
     * @param certificateRecordDOList 凭证记录列表
     */
    void batchSave(List<CertificateRecordDO> certificateRecordDOList);

    /**
     * 查询凭证记录
     *
     * @param uid 用户UID
     * @param billNos 订单号列表
     * @param certificateType 凭证类型
     * @return 凭证记录列表
     */
    List<CertificateRecordDO> findCertificates(String uid, List<String> billNos, String certificateType);

    /**
     * 查询凭证记录
     *
     * @param uid 用户UID
     * @param billNos 订单号列表
     * @return 凭证记录列表
     */
    List<CertificateRecordDO> findCertificates(List<String> uid, List<String> billNos);

    /**
     * 批量删除凭证记录
     *
     * @param ids 凭证记录ID列表
     */
    void batchDelete(List<Long> ids);

}
