package cn.caijiajia.fundcore.support;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 决策流工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 14:31
 * @Version 1.0
 **/
@Slf4j
@Component
public class BizFlowFactory {

    @Autowired
    private BizFlowEnhanceClient bizFlowClient;
    @Autowired
    private BfTaskThreadFactory threadFactory;
    @Autowired
    private BizSystemService bizSystemService;



    /**
     * 创建决策流并执行
     *
     * @param bo
     */
    public <T> void runBizFlow(String bank, String bsKey, String bizSerial, Map<String, Object> facts, T bo) {
        // 是否在bizFlow灰度内
        bank = StringUtils.isBlank(bank) ? DbKeyThreadlocalStore.getBankThreadLocal() : bank;

        String bizSystemKey = bizSystemService.getBizSystemKey(bank, bsKey);
        if (StringUtils.isNotBlank(bizSystemKey)) {
            bsKey = bizSystemKey;
            // 只创建业务流
            bizSystemService.storeSystemPlanV2(bank, bsKey, bizSerial, facts, bo);
        } else {
            createBizFlow(bsKey, bizSerial, facts, bo);
        }

        threadFactory.runTask(bizSerial,bsKey,bank);
    }

    /**
     * 创建决策流
     *
     * @param bsKey
     * @param bizSerial
     * @param facts
     * @param bo
     * @param <T>
     */
    public <T> void createBizFlow(String bsKey, String bizSerial, Map<String, Object> facts, T bo) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        String bizSystemKey = bizSystemService.getBizSystemKey(bank, bsKey);
        if (StringUtils.isNotBlank(bizSystemKey)) {
            bsKey = bizSystemKey;
            // 只创建业务流
            bizSystemService.storeSystemPlanV2(bank, bsKey, bizSerial, facts, bo);
        } else {
            BizFlowReq<T> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bsKey);
            executeReq.setBizSerial(bizSerial);

            // 数据输入项，与远程决策有关
            executeReq.setFacts(facts);
            executeReq.setRequestParam(bo);
            bizFlowClient.newBizFlow(executeReq);
        }
    }

    /**
     * 批量创建业务流
     *
     * @param params
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public void createBizFlowBatch(List<BfFlowParam> params) {
        for (BfFlowParam param : params) {
            if (param != null) {
                createBizFlow(param.getBsKey(), param.getBizSerial(), param.getFacts(), param.getBo());
            }
        }
    }

    /**
     * 同步新建业务流程并拉起执行
     */
    public <T> BizflowResp<T> syncRunBizFlow(String bizKey, String bizSerial, Map<String, Object> facts, T context) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        BizflowResp bizflowResp;
        String bizSystemKey = bizSystemService.getBizSystemKey(bank, bizKey);
        if (StringUtils.isNotBlank(bizSystemKey)) {
            bizKey = bizSystemKey;
            // 只创建业务流
            bizflowResp = bizSystemService.dealSystemPlanV2(bank, bizKey, bizSerial, facts, context);
        } else {
            BizFlowReq<T> bizFlowReq = buildBizFlowReq(bizKey, bizSerial, facts, context);
            bizflowResp = runBizFlow(bizFlowReq);
        }
        return bizflowResp;
    }

    /**
     * 构造bizflow业务流
     * @param bizKey
     * @param bizSerial
     * @param facts
     * @param context
     * @return
     */
    private <T> BizFlowReq<T> buildBizFlowReq(String bizKey, String bizSerial, Map<String, Object> facts, T context) {
        BizFlowReq<T> bizFlowReq = new BizFlowReq<T>();
        bizFlowReq.setBizKey(bizKey);
        bizFlowReq.setBizSerial(bizSerial);
        bizFlowReq.setFacts(Optional.ofNullable(facts).orElseGet(HashMap::new));
        bizFlowReq.setRequestParam(context);
        return bizFlowReq;
    }

    private <T> BizflowResp<T> runBizFlow(BizFlowReq<T> bizFlowReq) {
        return bizFlowClient.runBizFlow(bizFlowReq);
    }

}
