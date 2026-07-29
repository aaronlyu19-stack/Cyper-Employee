package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 中信重新修复担保协议
 * Created by huangshimin on 2020-03-02.
 */
@JobInfo(jobName = "citiccfcRePushWarrantyMQJob")
public class CiticcfcRePushWarrantyMQJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @Autowired
    private Configs configs;
    @Autowired
    private ContractLogService contractLogService;


    @Override
    protected void executeInternal(String orderNos) {
        List<String> orderNoList = Arrays.asList(orderNos.split(","));
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        for (String orderNo : orderNoList) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            //将担保协议状态置为初始化
            updateContractStatus(order);
            String bizKey = configs.getLendBsKey().get(bank);
            BfFlowInfo bfFlowInfo = bizFlowEngineService.findBizFlowTaskByBizKeyAndSerial(bizKey, order.getBizSerial());
            JSONObject jsonObject = JSONObject.parseObject(bfFlowInfo.getRequestParam());
            String value = jsonObject.getString("value");
            LendTransBo lendTransBo = JSONObject.parseObject(value, LendTransBo.class);
            String bizSerial = orderNo + "_fundcore_esign_push";
            bizFlowFactory.createBizFlow("fundcore_esign_push", bizSerial, Maps.newHashMap(), lendTransBo);
        }
    }

    private void updateContractStatus(StageOrder order) {
        ContractLog log = new ContractLog();
        log.setState(ESignStateEnum.INIT.name());
        contractLogService.updateLogBySerialAndName(log, order.getStageOrderNo(), "citiccfc_wtdbht");
    }




    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CITICCFC.name());
        return externalData;
    }
}
