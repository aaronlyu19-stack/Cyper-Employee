package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constants.SupplementLoanConstants;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLog;
import cn.caijiajia.hbloandeal.domain.SupplementLoanLogExample;
import cn.caijiajia.hbloandeal.mapper.SupplementLoanLogMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service
 * @BelongsProject: hbloandeal
 * @Description：supplement_loan_log 相关表操作
 * @date 2/13/23 3:06 PM
 * @Version 1.0
 */
@Service
public class SupplementLoanLogService {

    @Autowired
    private SupplementLoanLogMapper supplementLoanLogMapper;


    /**
     * 身份证补件是否补件完成
     *
     * @param uid 用户id
     * @return 预借款场景下是否完成身份证补件 未完成则返回流水号以用来补件
     */
    public Boolean preLoanInsigitSupplementEnd(String uid) {
        SupplementLoanLogExample example = new SupplementLoanLogExample();
        example.createCriteria()
                .andSuppSceneEqualTo(SupplementLoanConstants.SUPPLEMENT_PRE_LOAN_INSIGHT_SCENE)
                .andUidEqualTo(uid);
        List<SupplementLoanLog> currentLists = supplementLoanLogMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(currentLists)) {
            return false;
        }
        return currentLists.stream().anyMatch(supplementLoanLog -> Objects.nonNull(supplementLoanLog.getIdtSuppTime()));
    }

    /**
     * 获取补件记录by scene
     * @param scene
     * @param uid
     * @return
     */
    public List<SupplementLoanLog> querySupplementLoanLogBuScene(String scene,String uid){
        SupplementLoanLogExample example = new SupplementLoanLogExample();
        example.createCriteria()
                .andSuppSceneEqualTo(scene)
                .andUidEqualTo(uid);
       return supplementLoanLogMapper.selectByExample(example);
    }

    /**
     * @param supplementScene
     * @return 补件唯一流水id
     */
    public String initPreloanInsightSupplementLoanLog(String supplementScene) {
        SupplementLoanLog supplementLoanLog = new SupplementLoanLog();
        supplementLoanLog.setUid(ParameterThreadLocal.getUid());
        supplementLoanLog.setCjjId(ParameterThreadLocal.getCjjId());
        supplementLoanLog.setOsTyp(ParameterThreadLocal.getOs());
        supplementLoanLog.setInnVer(ParameterThreadLocal.getIv().toString());
        supplementLoanLog.setSuppScene(supplementScene);
        supplementLoanLog.setIdtSupp("2");
        supplementLoanLog.setCreatedAt(new Date());
        supplementLoanLog.setUpdatedAt(new Date());
        String uniqueId = UUID.randomUUID().toString();
        supplementLoanLog.setLoanSupplementUniqueId(uniqueId);
        supplementLoanLogMapper.insertSelective(supplementLoanLog);
        return uniqueId;
    }
}
