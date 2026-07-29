package cn.caijiajia.fundcore.job.buyback.sdictktrust;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.BuybackList;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.config.job.SdictktrustJobActive;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Slf4j
@SdictktrustJobActive
@JobInfo(jobName = "sdictktrustBuybackJob")
public class SdictktrustBuybackJob extends FundcoreJobExecutor {


    @Autowired
    protected BizFlowFactory bizFlowFactory;

    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        try {
            String bizSerial = UuidUtils.getUuid();
            List<String> strings = Splitter.on("|").splitToList(externalData);
            if (CollectionUtils.isEmpty(strings) || strings.size() < 2) {
                throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "回购文件执行参数错误");
            }
            DbKeyThreadlocalStore.setBankThreadLocal(strings.get(0));

            BuybackList buybackList = JSONObject.parseObject(configs.getBuybackList(), BuybackList.class);

            BuybackBo buybackBo = new BuybackBo();
            buybackBo.setBatchNo(buybackList.getBatchNo());
            buybackBo.setBank(strings.get(0));
            buybackBo.setBuybackAmt(buybackList.getBuybackAmt());

            bizFlowFactory.runBizFlow(strings.get(0), strings.get(1),bizSerial,Maps.newHashMap(),buybackBo);

        } catch (Exception e) {
            log.warn("回购文件执行失败", e);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "回购文件执行失败");
        }
    }
}
