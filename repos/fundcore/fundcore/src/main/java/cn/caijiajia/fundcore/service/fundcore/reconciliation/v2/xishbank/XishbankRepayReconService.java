package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class XishbankRepayReconService extends RepayReconService {

    @Override
    protected TransLogExample getTransLogExample(JSONObject object, StageOrder stageOrder) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andSerialNoEqualTo(object.getString("repayNo"))
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        return transLogExample;
    }

    @Override
    protected List<String> getRepaySubTransTypeList() {
        return Lists.newArrayList("NOTIFY_FUND");
    }

}
