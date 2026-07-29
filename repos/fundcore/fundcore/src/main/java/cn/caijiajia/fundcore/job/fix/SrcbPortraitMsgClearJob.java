package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.domain.CreditPortraitExample;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.CreditPortraitMapper;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 上海农商用户人行信息清理job
 **/
@Slf4j
@JobInfo(jobName = "srcbPortraitMsgClearJob")
public class SrcbPortraitMsgClearJob extends FundcoreJobExecutor {

    @Autowired
    private CreditPortraitMapper creditPortraitMapper;

    @Override
    protected void executeInternal(String externalData) {
        long start = 0;
        int step = 500;
        boolean finish = false;
        AtomicLong count = new AtomicLong(1);
        while (!finish) {
            CreditPortraitExample example = new CreditPortraitExample();
            example.createCriteria().andIdBetween(start, start + step);
            List<CreditPortraitWithBLOBs> list = creditPortraitMapper.selectByExampleWithBLOBs(example);
            if (CollectionUtils.isEmpty(list)) {
                finish = true;
            }
            list.forEach(creditPortrait -> {
                JSONObject object = JSON.parseObject(creditPortrait.getRespInfo());
                if (object != null) {
                    JSONObject pbcData = JSONObject.parseObject(object.getString("pbcData"));
                    if (pbcData != null) {
                        JSONObject data = JSONObject.parseObject(pbcData.getString("data"));
                        if (data != null && JSONPath.remove(data, "$.inputValue")) {
                            pbcData.put("data", data.toJSONString());
                            object.put("pbcData", pbcData.toJSONString());
                            creditPortrait.setRespInfo(object.toJSONString());
                            creditPortraitMapper.updateByPrimaryKeyWithBLOBs(creditPortrait);
                            log.info("上海农商数据更新成功{}", count.getAndIncrement());
                        }

                    }
                }
            });
            start = start + step + 1;

        }
    }
}
