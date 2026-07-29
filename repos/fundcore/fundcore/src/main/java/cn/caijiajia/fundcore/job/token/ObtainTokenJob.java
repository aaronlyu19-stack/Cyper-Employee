package cn.caijiajia.fundcore.job.token;

import cn.caijiajia.fundcore.bo.obtaindata.ObtainTokenBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/**
 * Created by huangshimin on 2019-09-30.
 */
@JobInfo(jobName = "obtainTokenJob")
public class ObtainTokenJob extends FundcoreJobExecutor {

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String bank) {
        ObtainTokenBo obtainTokenBo = JSONObject.parseObject(configs.getGetBankTokenInfo().get(bank).toString(), ObtainTokenBo.class);
        String bizSerial = UUID.randomUUID().toString();
        bizFlowFactory.runBizFlow(bank, obtainTokenBo.getBizKey(), bizSerial, Maps.newHashMap(), obtainTokenBo);
    }
}
