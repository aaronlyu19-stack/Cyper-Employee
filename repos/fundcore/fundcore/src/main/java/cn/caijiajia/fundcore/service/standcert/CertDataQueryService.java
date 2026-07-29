package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertDataInfoExample;
import cn.caijiajia.fundcore.mapper.CertDataInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CertDataQueryService {

    @Autowired
    private CertDataInfoMapper certDataInfoMapper;

    /**
     * 查询凭证数据信息
     *
     * 该方法根据资方、凭证类型和订单号查询对应的凭证数据信息
     * 它通过构建一个查询示例并设置查询条件来实现这一点
     *
     * @param certDataInfoBo 包含查询条件的请求对象，包括资方、凭证类型和订单号
     * @return 返回一个凭证数据信息的列表，这些信息满足查询条件
     */
    public List<CertDataInfo> listCertDataInfo(CertDataInfoBo certDataInfoBo) {
        // 创建一个凭证数据信息的查询示例
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        // 创建查询条件
        CertDataInfoExample.Criteria criteria = certDataInfoExample.createCriteria();
        // 设置查询条件：资方、凭证类型和订单号
        criteria
                .andBankCodeEqualTo(certDataInfoBo.getBankCode())
                .andCertTypeEqualTo(certDataInfoBo.getCertType())
                .andOrderNoEqualTo(certDataInfoBo.getOrderNo());
        // 执行查询并返回结果
        return certDataInfoMapper.selectByExample(certDataInfoExample);

    }

    /**
     * 根据凭证数据信息对象获取凭证数据信息
     *
     * @param certDataInfoBo 包含查询条件的请求对象，包括资方、凭证类型和订单号
     * @return 返回一个凭证数据信息的列表，这些信息满足查询条件
     */
    public CertDataInfo getCertData(CertDataInfo certDataInfoBo) {
        // 创建一个凭证数据信息的查询示例
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        // 创建查询条件
        CertDataInfoExample.Criteria criteria = certDataInfoExample.createCriteria();
        // 设置查询条件：资方、凭证类型和订单号
        criteria.andIdEqualTo(certDataInfoBo.getId());
        // 执行查询并返回结果
        List<CertDataInfo> certDataInfos = certDataInfoMapper.selectByExample(certDataInfoExample);
        if (CollectionUtils.isEmpty(certDataInfos)) {
            return null;
        }
        return certDataInfos.get(0);
    }
}
