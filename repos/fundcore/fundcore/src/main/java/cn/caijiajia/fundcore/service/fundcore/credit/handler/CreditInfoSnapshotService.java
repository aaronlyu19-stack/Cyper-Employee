package cn.caijiajia.fundcore.service.fundcore.credit.handler;

import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshotExample;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshotWithBLOBs;
import cn.caijiajia.fundcore.mapper.CreditInfoSnapshotMapper;
import cn.caijiajia.fundcore.service.fundcore.common.BaseDbService;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2024/1/23.
 */
@Service
public class CreditInfoSnapshotService extends BaseDbService {

    @Autowired
    private CreditInfoSnapshotMapper creditInfoSnapshotMapper;


    /**
     * 新增授信快照表
     *
     * @param creditInfoSnapshot
     */
    public void insertCreditInfoSnapshot(CreditInfoSnapshotWithBLOBs creditInfoSnapshot) {
        creditInfoSnapshotMapper.insertSelective(creditInfoSnapshot);
    }

    public void updateByPrimaryKeySelective(CreditInfoSnapshotWithBLOBs creditInfoSnapshot) {
        creditInfoSnapshotMapper.updateByPrimaryKeySelective(creditInfoSnapshot);
    }

    /**
     * 根据授信流水号获取授信快照数据
     *
     * @param applyNo
     * @return
     */
    public CreditInfoSnapshot queryCreditInfoSnapshotByApplyNo(String applyNo) {
        CreditInfoSnapshotExample creditInfoSnapshotExample = new CreditInfoSnapshotExample();
        initCreditInfoSnapshotExampleCriteria().apply(creditInfoSnapshotExample).andCreditApplyNoEqualTo(applyNo);
        List<CreditInfoSnapshot> creditInfoSnapshots = creditInfoSnapshotMapper.selectByExample(creditInfoSnapshotExample);
        return MoreCollectionUtils.getFirst(creditInfoSnapshots);
    }

    public CreditInfoSnapshotWithBLOBs queryCreditInfoSnapshotBlobsByApplyNo(String applyNo) {
        CreditInfoSnapshotExample creditInfoSnapshotExample = new CreditInfoSnapshotExample();
        initCreditInfoSnapshotExampleCriteria().apply(creditInfoSnapshotExample).andCreditApplyNoEqualTo(applyNo);
        List<CreditInfoSnapshotWithBLOBs> creditInfoSnapshots = creditInfoSnapshotMapper.selectByExampleWithBLOBs(creditInfoSnapshotExample);
        return MoreCollectionUtils.getFirst(creditInfoSnapshots);
    }


    /**
     * 根据业务流水号获取授信快照数据
     *
     * @param bizSerial
     * @return
     */
    public CreditInfoSnapshot queryCreditInfoSnapshotByBizSerialAndGroup(String bizSerial, String shareGroup) {
        CreditInfoSnapshotExample creditInfoSnapshotExample = new CreditInfoSnapshotExample();
        CreditInfoSnapshotExample.Criteria criteria = initCreditInfoSnapshotExampleCriteria().apply(creditInfoSnapshotExample).andBizSerialEqualTo(bizSerial);
        if (StringUtils.isNotBlank(shareGroup)) {
            criteria.andShareGroupEqualTo(shareGroup);
        }
        List<CreditInfoSnapshot> creditInfoSnapshots = creditInfoSnapshotMapper.selectByExample(creditInfoSnapshotExample);
        return MoreCollectionUtils.getFirst(creditInfoSnapshots);
    }

    /**
     * 根据用户id和channel获取授信快照
     * @param uid 用户id
     * @param channel 资方
     * @return CreditInfoSnapshot
     */
    public CreditInfoSnapshotWithBLOBs queryCreditInfoSnapshotByUidAndChannel(String uid, String channel) {
        CreditInfoSnapshotExample creditInfoSnapshotExample = new CreditInfoSnapshotExample();
        CreditInfoSnapshotExample.Criteria criteria = initCreditInfoSnapshotExampleCriteria().apply(creditInfoSnapshotExample).
                andUidEqualTo(uid).andChannelEqualTo(channel);
        creditInfoSnapshotExample.setOrderByClause("id desc limit 1");
        List<CreditInfoSnapshotWithBLOBs> creditInfoSnapshots = creditInfoSnapshotMapper.selectByExampleWithBLOBs(creditInfoSnapshotExample);
        return MoreCollectionUtils.getFirst(creditInfoSnapshots);
    }


}
