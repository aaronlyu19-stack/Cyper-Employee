package cn.caijiajia.accountingoperation.job.manualdeduct;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 处理人工扣款的状态-补偿job
 * @author: xiajiyun
 * @createDate: 2021-08-13 3:31 下午
 */
@Ignore
public class HandleManualDeductHandleStatusJobTest extends BaseUnitTest {

    @Autowired
    private HandleManualDeductHandleStatusJob handleManualDeductHandleStatusJob;

    @Ignore
    @Test
    public void queryNeedHandleData(){
        List<ManualDeductDataRecord> manualDeductDataRecords = handleManualDeductHandleStatusJob.queryNeedHandleData(null, null, 10);
        if(CollectionUtils.isEmpty(manualDeductDataRecords)){
            System.out.println("数据为空");
            return;
        }
        manualDeductDataRecords.forEach(manualDeductDataRecord -> {
            handleManualDeductHandleStatusJob.process(manualDeductDataRecord);
        });
    }
}
