package cn.caijiajia.fundcore.service.fundtransflow;

import cn.caijiajia.fundcore.domain.FundRequestRecord;
import cn.caijiajia.fundcore.domain.FundRequestRecordExample;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.mapper.FundRequestRecordMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class FundRequestRecordService {

    @Resource
    private FundRequestRecordMapper fundRequestRecordMapper;


    public FundRequestRecord getFundRequestRecord(String bizSerial, FundTransBizTypeEnum bizTypeEnum) {
        FundRequestRecordExample example = new FundRequestRecordExample();
        example.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andBizSerialEqualTo(bizSerial)
                .andBizTypeEqualTo(bizTypeEnum.name());
        List<FundRequestRecord> FundRequestRecords = fundRequestRecordMapper.selectByExample(example);
        return CollectionUtils.isEmpty(FundRequestRecords) ? null : FundRequestRecords.get(0);
    }

    public void updateRequestRecord(FundRequestRecord flowRecord) {
        fundRequestRecordMapper.updateByPrimaryKeySelective(flowRecord);
    }

    public void saveRequestRecord(FundRequestRecord flowRecord) {
        fundRequestRecordMapper.insertSelective(flowRecord);
    }
}
