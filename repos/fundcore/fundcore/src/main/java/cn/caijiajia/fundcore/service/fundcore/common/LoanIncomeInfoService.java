package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLogExample;
import cn.caijiajia.fundcore.mapper.LoanIncomeInfoLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by huangshimin on 2021-10-29.
 */
@Service
public class LoanIncomeInfoService extends BaseDbService {

    @Autowired
    private LoanIncomeInfoLogMapper loanIncomeInfoLogMapper;


    /**
     *  注意这边对于stage做了NOT判断
     * @param orderNo
     * @param stageNo
     * @param bizSerial
     * @return
     */
    @Deprecated
    public LoanIncomeInfoLog queryIncomeInfoByOrderNoAndStageNoNotAndBizSerial(String orderNo, Integer stageNo, String bizSerial) {
        LoanIncomeInfoLogExample loanIncomeInfoLogExample = new LoanIncomeInfoLogExample();
        initLoanIncomeInfoLogExampleCriteria().apply(loanIncomeInfoLogExample)
                .andStageOrderNoEqualTo(orderNo)
                .andStageNotEqualTo(stageNo)
                .andBizSeiralEqualTo(bizSerial);
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoLogMapper.selectByExample(loanIncomeInfoLogExample);
        return CollectionUtils.isNotEmpty(loanIncomeInfoLogs) ? loanIncomeInfoLogs.get(0) : null;
    }

    public void insertSelective(LoanIncomeInfoLog loanIncomeInfoLog) {
        if (loanIncomeInfoLog.getBank() == null) {
            loanIncomeInfoLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        loanIncomeInfoLogMapper.insertSelective(loanIncomeInfoLog);
    }

    public List<LoanIncomeInfoLog> queryIncomeInfoByOrderNoAndStageNo(String orderNo, Integer stageNo) {
        LoanIncomeInfoLogExample loanIncomeInfoLogExample = new LoanIncomeInfoLogExample();
        initLoanIncomeInfoLogExampleCriteria().apply(loanIncomeInfoLogExample)
                .andStageOrderNoEqualTo(orderNo)
                .andStageEqualTo(stageNo);
        return loanIncomeInfoLogMapper.selectByExample(loanIncomeInfoLogExample);
    }

    /**
     *  这边是根据订单号、其次、流水号进行查询
     * @param orderNo
     * @param stageNo
     * @param bizSerial
     * @return
     */
    public LoanIncomeInfoLog queryIncomeInfoByOrderNoAndStageNoAndBizSerial(String orderNo, Integer stageNo, String bizSerial) {
        LoanIncomeInfoLogExample loanIncomeInfoLogExample = new LoanIncomeInfoLogExample();
        initLoanIncomeInfoLogExampleCriteria().apply(loanIncomeInfoLogExample)
                .andStageOrderNoEqualTo(orderNo)
                .andStageEqualTo(stageNo)
                .andBizSeiralEqualTo(bizSerial);
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoLogMapper.selectByExample(loanIncomeInfoLogExample);
        return CollectionUtils.isNotEmpty(loanIncomeInfoLogs) ? loanIncomeInfoLogs.get(0) : null;
    }

    public List<LoanIncomeInfoLog> queryIncomeLogsByOrderNoAndStageInAndBizSerialOrderByIdDesc(String orderNo, List<Integer> stageList, String bizSeiral) {
        LoanIncomeInfoLogExample loanIncomeInfoLogExample = new LoanIncomeInfoLogExample();
        LoanIncomeInfoLogExample.Criteria criteria = initLoanIncomeInfoLogExampleCriteria().apply(loanIncomeInfoLogExample);
        criteria.andStageOrderNoEqualTo(orderNo).andStageIn(stageList);
        if (StringUtils.isNotBlank(bizSeiral)) {
            criteria.andBizSeiralEqualTo(bizSeiral);
        }
        loanIncomeInfoLogExample.setOrderByClause("id desc");
        return loanIncomeInfoLogMapper.selectByExample(loanIncomeInfoLogExample);

    }

    public LoanIncomeInfoLog queryIncomeInfoByBizSerial(String bizSerial) {
        LoanIncomeInfoLogExample loanIncomeInfoLogExample = new LoanIncomeInfoLogExample();
        initLoanIncomeInfoLogExampleCriteria().apply(loanIncomeInfoLogExample)
                .andBizSeiralEqualTo(bizSerial);
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoLogMapper.selectByExample(loanIncomeInfoLogExample);
        return CollectionUtils.isNotEmpty(loanIncomeInfoLogs) ? loanIncomeInfoLogs.get(0) : null;
    }
}
