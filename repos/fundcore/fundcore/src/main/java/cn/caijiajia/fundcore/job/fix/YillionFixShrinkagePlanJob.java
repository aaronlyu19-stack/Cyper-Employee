package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Created by huangshimin on 2022-02-16.
 */
@JobInfo
public class YillionFixShrinkagePlanJob extends FundcoreJobExecutor {

    @Autowired
    private YillionContractService yillionContractService;


    @Override
    protected void executeInternal(String externalData) {

        if (!externalData.startsWith("2")) {
            List<String> stringList = Splitter.on(",").splitToList(externalData);
            yillionContractService.handleByOrderNos(stringList);
        } else {
            yillionContractService.handleByBizDate(externalData);
        }

    }
}
