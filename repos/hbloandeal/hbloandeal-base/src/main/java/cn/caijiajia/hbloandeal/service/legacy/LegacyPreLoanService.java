package cn.caijiajia.hbloandeal.service.legacy;

import cn.caijiajia.loanproduct.domain.PreLoanInfo;
import cn.caijiajia.loanproduct.domain.PreLoanInfoExample;
import cn.caijiajia.loanproduct.mapper.PreLoanInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by Terry on 2019/11/9.
 */
@Service
public class LegacyPreLoanService {
    @Autowired
    private PreLoanInfoMapper preLoanInfoMapper;

    public boolean hasPreLoan(String uid) {
        PreLoanInfoExample example = new PreLoanInfoExample();
        example.createCriteria().andUidEqualTo(uid);
        return preLoanInfoMapper.countByExample(example) > 0;
    }

    public List<PreLoanInfo> preLoanInfoList(String uid) {
        PreLoanInfoExample example = new PreLoanInfoExample();
        example.createCriteria().andUidEqualTo(uid);
        return preLoanInfoMapper.selectByExample(example);
    }
}
