package cn.caijiajia.lendengine.service.impl.splitorder;

import cn.caijiajia.lendengine.domain.TLendSplitRecord;
import cn.caijiajia.lendengine.domain.TLendSplitRecordExample;
import cn.caijiajia.lendengine.mapper.TLendSplitRecordMapper;
import cn.caijiajia.lendengine.service.splitorder.ILendSplitRecordService;
import cn.caijiajia.lendengine.service.splitorder.LendSplitRecord;
import cn.caijiajia.lendengine.util.Args;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class LendSplitRecordServiceImpl implements ILendSplitRecordService {

    @Autowired
    private TLendSplitRecordMapper tLendSplitRecordMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public LendSplitRecord queryByToken(String token) {
        if (StringUtils.isNotBlank(token)) {
            TLendSplitRecordExample tLendSplitRecordExample = new TLendSplitRecordExample();
            tLendSplitRecordExample.createCriteria().andTokenEqualTo(token);
            List<TLendSplitRecord> tLendSplitRecords = tLendSplitRecordMapper.selectByExampleWithBLOBs(tLendSplitRecordExample);
            if (CollectionUtils.isNotEmpty(tLendSplitRecords)) {
                LendSplitRecord lendSplitRecord = new LendSplitRecord();
                modelMapper.map(tLendSplitRecords.get(0), lendSplitRecord);
                return lendSplitRecord;
            }
        }
        return null;
    }

}
