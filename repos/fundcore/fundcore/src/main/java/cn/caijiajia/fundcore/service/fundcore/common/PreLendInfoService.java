package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.PreLendInfo;
import cn.caijiajia.fundcore.domain.PreLendInfoExample;
import cn.caijiajia.fundcore.mapper.PreLendInfoMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 胡彪
 * @date 2020-03-04
 */
@Service
public class PreLendInfoService extends BaseDbService {

    @Autowired
    private PreLendInfoMapper preLendInfoMapper;

    public void insertOrUpdatePreLendInfo(PreLendInfo preLendInfo){
        PreLendInfoExample preLendInfoExample = new PreLendInfoExample();
        initPreLendInfoExampleCriteria().apply(preLendInfoExample).andBizSerialEqualTo(preLendInfo.getBizSerial());
        List<PreLendInfo> preLendInfos = preLendInfoMapper.selectByExample(preLendInfoExample);
        if(CollectionUtils.isEmpty(preLendInfos)){
            preLendInfoMapper.insertSelective(preLendInfo);
        }else {
            preLendInfoMapper.updateByExampleSelective(preLendInfo,preLendInfoExample);
        }

    }


    public PreLendInfo getUserPreLendInfoByBizSerial(String bizSerial) {

        PreLendInfoExample preLendInfoExample = new PreLendInfoExample();
        initPreLendInfoExampleCriteria().apply(preLendInfoExample).andBizSerialEqualTo(bizSerial);
        List<PreLendInfo> preLendInfos = preLendInfoMapper.selectByExample(preLendInfoExample);
        if (CollectionUtils.isEmpty(preLendInfos)) {
            return null;
        }
        return preLendInfos.get(0);
    }

    public PreLendInfo getPreLendInfoByUid(String uid) {
        PreLendInfoExample preLendInfoExample = new PreLendInfoExample();
        initPreLendInfoExampleCriteria().apply(preLendInfoExample).andUidEqualTo(uid);
        preLendInfoExample.setOrderByClause("created_at desc limit 1");
        List<PreLendInfo> preLendInfos = preLendInfoMapper.selectByExample(preLendInfoExample);
        return CollectionUtils.isNotEmpty(preLendInfos) ? preLendInfos.get(0) : null;
    }

    public PreLendInfo getPreLendInfoByUidAndStageAndAmountAndRsv1(String uid, Integer stage, Integer amount, String rsv1) {
        PreLendInfoExample preLendInfoExample = new PreLendInfoExample();
        initPreLendInfoExampleCriteria().apply(preLendInfoExample).andUidEqualTo(uid).andTotalStageEqualTo(stage).andAmountEqualTo(amount).andRsv1EqualTo(rsv1);
        preLendInfoExample.setOrderByClause("created_at desc limit 1");
        List<PreLendInfo> preLendInfos = preLendInfoMapper.selectByExample(preLendInfoExample);
        return CollectionUtils.isNotEmpty(preLendInfos) ? preLendInfos.get(0) : null;
    }

    public PreLendInfo getPreLendInfoByUidAndStageAndAmountAndBizSerial(String uid, Integer stage, Integer amount, String bizSerial) {
        PreLendInfoExample preLendInfoExample = new PreLendInfoExample();
        initPreLendInfoExampleCriteria().apply(preLendInfoExample).andUidEqualTo(uid).andTotalStageEqualTo(stage).andAmountEqualTo(amount).andBizSerialEqualTo(bizSerial);
        preLendInfoExample.setOrderByClause("created_at desc limit 1");
        List<PreLendInfo> preLendInfos = preLendInfoMapper.selectByExample(preLendInfoExample);
        return CollectionUtils.isNotEmpty(preLendInfos) ? preLendInfos.get(0) : null;
    }
}
