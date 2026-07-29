package cn.caijiajia.fundcore.service.standcert.repository;

import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.CertDataInfoExample;
import cn.caijiajia.fundcore.mapper.CertDataInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@Slf4j
public class CertDataRepository {

    @Autowired
    private CertDataInfoMapper certDataInfoMapper;

    @Autowired
    private ModelMapper modelMapper;


    /**
     * 保存证书数据信息
     *
     * @param certDataInfoBo 证书数据信息业务对象，包含要保存的证书数据详情
     */
    public void saveCertData(CertDataInfoBo certDataInfoBo) {
        // 将业务对象映射为数据访问层对象
        CertDataInfo certDataInfo = modelMapper.map(certDataInfoBo, CertDataInfo.class);
        // 设置创建时间和更新时间为当前时间
        certDataInfo.setCreatedAt(new Date());
        certDataInfo.setUpdatedAt(new Date());
        // 插入新数据
        certDataInfoMapper.insertSelective(certDataInfo);

    }

    /**
     * 更新证书数据信息
     *
     * @param updateBo 证书数据信息业务对象，包含更新的证书数据详情
     * @param certDataInfoId   主键 ID
     */
    public void updateCertData(CertDataInfoBo updateBo, Long certDataInfoId) {
        CertDataInfo updateInfo = new CertDataInfo();
        // 更新数据源OSS索引、目标OSS索引、Bucket名称、更新时间、拉取状态及保留字段
        updateInfo.setId(certDataInfoId);
        updateInfo.setSourceOssIndex(updateBo.getSourceOssIndex());
        updateInfo.setTargetOssIndex(updateBo.getTargetOssIndex());
        updateInfo.setBucketName(updateBo.getBucketName());
        updateInfo.setPullStatus(updateBo.getPullStatus());
        updateInfo.setRsv1(updateBo.getRsv1());
        updateInfo.setRsv3(updateBo.getRsv3());
        updateInfo.setRsv2(updateBo.getRsv2());
        updateInfo.setBankFileDate(updateBo.getBankFileDate());
        // 根据主键选择性更新数据
        certDataInfoMapper.updateByPrimaryKeySelective(updateInfo);
    }

    /**
     * 变更全部的凭证信息表，适用于重置部分字段数据
     * @param updateBo
     */
    public void updateAllCertData(CertDataInfo updateBo) {
        // 根据主键 更新全部的数据
        certDataInfoMapper.updateByPrimaryKey(updateBo);
    }



    /**
     * 更新证书数据信息的更新时间为最新时间
     *
     * @param localCertDataInfo   主键 ID
     */
    public void updateCertUpdateDateByExample(CertDataInfo localCertDataInfo) {
        CertDataInfo updateInfo = new CertDataInfo();
        updateInfo.setUpdatedAt(new Date());
        CertDataInfoExample certDataInfoExample = new CertDataInfoExample();
        certDataInfoExample.createCriteria()
                .andIdEqualTo(localCertDataInfo.getId())
                .andPullStatusEqualTo(localCertDataInfo.getPullStatus());
        // 根据主键选择性更新数据
        certDataInfoMapper.updateByExampleSelective(updateInfo,certDataInfoExample);
    }
}
