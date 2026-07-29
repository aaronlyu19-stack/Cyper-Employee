package cn.caijiajia.hbloandeal.service.lendv2.confirmlend;

import cn.caijiajia.hbloandeal.common.resp.UserLendLocationResp;
import cn.caijiajia.hbloandeal.domain.LendConfirmRecord;
import cn.caijiajia.hbloandeal.domain.LendConfirmRecordExample;
import cn.caijiajia.hbloandeal.domain.LendIpProxy;
import cn.caijiajia.hbloandeal.domain.LendIpProxyExample;
import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.mapper.LendIpProxyMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhuoLing2298
 * @description LendConfirmRecordService
 * @date 2021/9/18 5:36 下午
 */
@Slf4j
@Service
public class LendConfirmRecordService {

    @Autowired
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    @Autowired
    private LendIpProxyMapper lendIpProxyMapper;

    /**
     * 根据资方以及用户uid,资方
     * 查询借款确认信息
     *
     * @param assetBank
     * @param uid
     * @return
     */
    public List<LendConfirmRecord> queryLendConfirmRecord(String assetBank, String uid) {
        LendConfirmRecordExample example = new LendConfirmRecordExample();
        LendConfirmRecordExample.Criteria criteria = example.createCriteria()
                .andUidEqualTo(uid);
        if (StringUtils.isNotBlank(assetBank)) {
            criteria.andAssetBankEqualTo(assetBank);
        }
        example.setOrderByClause("created_at desc");
        return lendConfirmRecordMapper.selectByExample(example);
    }

    /**
     * 根据资方以及用户uid,资方
     * 查询所在地信息
     *
     * @param assetBank
     * @param uid
     * @return
     */
    public UserLendLocationResp queryLocationInfoBybank(String assetBank, String uid) {
        List<LendConfirmRecord> confirmRecordList = queryLendConfirmRecord(assetBank, uid);
        if (CollectionUtils.isEmpty(confirmRecordList)) {
            return null;
        }
        List<String> locationList = confirmRecordList.stream().filter(confirmRecord -> StringUtils.isNotBlank(confirmRecord.getLocation())).map(LendConfirmRecord::getLocation).collect(Collectors.toList());
        return UserLendLocationResp.builder()
                .locationList(locationList)
                .uid(uid)
                .assetBank(assetBank)
                .build();

    }

    public List<String> getIpv6ProxyCode(String uid) {
        LendIpProxyExample lendIpProxyExample = new LendIpProxyExample();
        lendIpProxyExample.createCriteria()
                .andUidEqualTo(uid);
        List<LendIpProxy> lendIpProxies = lendIpProxyMapper.selectByExample(lendIpProxyExample);
        if (CollectionUtils.isEmpty(lendIpProxies)) {
            return null;
        }
        return lendIpProxies.stream().map(LendIpProxy::getProxyCode).distinct().collect(Collectors.toList());
    }

    public Map getIpv6ProxyCodeMap(String uid) {
        LendIpProxyExample lendIpProxyExample = new LendIpProxyExample();
        lendIpProxyExample.createCriteria()
                .andUidEqualTo(uid);
        List<LendIpProxy> lendIpProxies = lendIpProxyMapper.selectByExample(lendIpProxyExample);
        if (CollectionUtils.isEmpty(lendIpProxies)) {
            return null;
        }

        HashMap<Object, Object> map = new HashMap<>();
        for (LendIpProxy lendIpProxy : lendIpProxies) {
            map.put(lendIpProxy.getProxyCode(), lendIpProxy.getIpv6());
        }
        return map;
    }

    /**
     * by loanLifeToken获取借款订单确认时信息
     *
     * @param loanLifeToken 借款生命周期流水号
     * @return 借款确认信息
     */
    public LendConfirmRecord getLendConfirmRecordByLoanLifeToken(String loanLifeToken) {
        LendConfirmRecordExample lendConfirmRecordExample = new LendConfirmRecordExample();
        lendConfirmRecordExample.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);
        List<LendConfirmRecord> lendConfirmRecords = lendConfirmRecordMapper.selectByExample(lendConfirmRecordExample);
        if (CollectionUtils.isEmpty(lendConfirmRecords)) {
            return null;
        } else {
            return lendConfirmRecords.get(0);
        }

    }

}
