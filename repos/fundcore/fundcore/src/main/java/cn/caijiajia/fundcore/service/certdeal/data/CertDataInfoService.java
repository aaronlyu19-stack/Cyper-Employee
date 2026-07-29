package cn.caijiajia.fundcore.service.certdeal.data;

import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertDataInfoExample;
import cn.caijiajia.fundcore.mapper.CertDataInfoMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.service.certdeal.data
 * @BelongsProject: fundcore
 * @Description：cert_data_info
 * @date 4/25/23 11:27 AM
 * @Version 1.0
 */
@Service
public class CertDataInfoService {

    @Resource
    private CertDataInfoMapper certDataInfoMapper;

    /**
     * 查询一个证书数据信息
     *
     * @param certType certType
     * @param orderNo orderNo
     * @return {@link CertDataInfo }
     */
    public CertDataInfo queryOneCertDataInfo(String certType, String orderNo) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andCertTypeEqualTo(certType)
                .andBankCodeEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andOrderNoEqualTo(orderNo);
        List<CertDataInfo> certDataInfos = certDataInfoMapper.selectByExample(certDataInfoExample);
        return CollectionUtils.isEmpty(certDataInfos) ? null : certDataInfos.get(0);
    }

    public  List<CertDataInfo> queryCertDataInfo(String certType, String orderNo) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andCertTypeEqualTo(certType)
                .andOrderNoEqualTo(orderNo);
        return certDataInfoMapper.selectByExample(certDataInfoExample);

    }

    /**
     * 根据银行编码,日期范围,查寻前n条未转存的记录
     * @param bank
     * @param startDate
     * @param endDate
     * @param limit
     * @return
     */
    public List<CertDataInfo> findUnTransferedByBankAndBankFileDate(String bank, String startDate, String endDate, int limit) {
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andBankCodeEqualTo(bank)
                .andBankFileDateGreaterThanOrEqualTo(startDate)
                .andBankFileDateLessThanOrEqualTo(endDate)
                .andPullStatusEqualTo("SUCCESS")
                .andSourceOssIndexIsNotNull()
                .andTargetOssIndexIsNull();
        certDataInfoExample.setOrderByClause("id desc limit " + limit);
        return certDataInfoMapper.selectByExample(certDataInfoExample);

    }

    public void update(CertDataInfo tmp) {
        certDataInfoMapper.updateByPrimaryKeySelective(tmp);
    }
}
