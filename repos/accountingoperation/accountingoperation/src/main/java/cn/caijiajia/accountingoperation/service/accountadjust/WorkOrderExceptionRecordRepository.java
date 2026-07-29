package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.dto.WorkOrderExceptionRecordDto;
import cn.caijiajia.accountingoperation.domain.TWorkOrderExceptionRecord;
import cn.caijiajia.accountingoperation.domain.TWorkOrderExceptionRecordExample;
import cn.caijiajia.accountingoperation.mapper.TWorkOrderExceptionRecordMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Repository;

/**
 * date 2019/6/17
 * time 下午6:47
 *
 * @author lilongsheng
 */
@Repository
public class WorkOrderExceptionRecordRepository {

    @Autowired
    private TWorkOrderExceptionRecordMapper workOrderExceptionRecordMapper;

    public void insertRecord(WorkOrderExceptionRecordDto workOrderExceptionRecordDto) {
        TWorkOrderExceptionRecord record = new TWorkOrderExceptionRecord();
        BeanUtils.copyProperties(workOrderExceptionRecordDto, record);
        workOrderExceptionRecordMapper.insertSelective(record);
    }
}
