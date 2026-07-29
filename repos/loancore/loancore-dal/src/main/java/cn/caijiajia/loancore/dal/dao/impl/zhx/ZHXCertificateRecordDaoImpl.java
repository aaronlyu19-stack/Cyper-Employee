package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICertificateRecordDao;
import cn.caijiajia.loancore.dal.dao.ICertificateSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateSyncTaskConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCertificateRecordMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCertificateSyncTaskMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateRecordPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CertificateSyncTaskPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * ZHXCertificateSyncTaskDaoImpl
 *
 * @author wangzhicheng
 **/
@Component
public class ZHXCertificateRecordDaoImpl extends CommonBaseMapper<ZHXCertificateRecordMapper, CertificateRecordPo> implements ICertificateRecordDao {

    @Autowired
    private ZHXCertificateRecordMapper certificateRecordMapper;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void batchSave(List<CertificateRecordDO> certificateRecordDOList) {
        if (CollectionUtils.isEmpty(certificateRecordDOList)){
            return;
        }
        List<CertificateRecordPo> certificateRecordPos = CertificateConvert.INSTANCE.convertPO(certificateRecordDOList);
        super.saveOrUpdate(certificateRecordPos);
    }

    @Override
    public List<CertificateRecordDO> findCertificates(String uid, List<String> billNos, String certificateType) {
        Condition<CertificateRecordPo> condition = new Condition<>(CertificateRecordPo.class);
        condition.and().andEqual(CertificateRecordPo::getUid, uid);
        if (CollectionUtils.isNotEmpty(billNos)){
            condition.and().andIn(CertificateRecordPo::getBillNo, billNos);
        }
        if (StringUtils.isNotBlank(certificateType)){
            condition.and().andEqual(CertificateRecordPo::getCertificateType, certificateType);
        }
        List<CertificateRecordPo> certificateRecordPos = certificateRecordMapper.findAllByCondition(condition);
        return CertificateConvert.INSTANCE.convertDO(certificateRecordPos);
    }

    @Override
    public List<CertificateRecordDO> findCertificates(List<String> uid, List<String> billNos) {
        Condition<CertificateRecordPo> condition = new Condition<>(CertificateRecordPo.class);
        condition.and()
                .andIn(CertificateRecordPo::getUid, uid)
                .andIn(CertificateRecordPo::getBillNo, billNos);
        List<CertificateRecordPo> certificateRecordPos = certificateRecordMapper.findAllByCondition(condition);
        return CertificateConvert.INSTANCE.convertDO(certificateRecordPos);
    }

    @Override
    public void batchDelete(List<Long> ids) {
        super.deleteByPrimaryKeys(ids);
    }
}
