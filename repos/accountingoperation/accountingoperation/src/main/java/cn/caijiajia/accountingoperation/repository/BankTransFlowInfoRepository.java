package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.domain.BankTransFlowInfo;
import cn.caijiajia.accountingoperation.domain.BankTransFlowInfoExample;
import cn.caijiajia.accountingoperation.mapper.BankTransFlowInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2023/3/15 3:21 PM
 */
@Repository
public class BankTransFlowInfoRepository {
    @Autowired
    private BankTransFlowInfoMapper bankTransFlowInfoMapper;

    public List<BankTransFlowInfo> queryBankTransFlowInfoList(List<String> bankSerials){
        BankTransFlowInfoExample example = new BankTransFlowInfoExample();
        example.createCriteria().andBankSerialIn(bankSerials);
        return bankTransFlowInfoMapper.selectByExample(example);
    }
}
