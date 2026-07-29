package cn.caijiajia.accountingoperation.bizflow;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 业务触发,回调相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Slf4j
@Service
public class BizFlowExeService {

    @Autowired
    private BizFlowClient bizFlowClient;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    /**
     * 启动业务流程
     *
     * @param bizKey
     * @param facts
     */
    public void runBizFlow(String bizKey, String bizSerial,
                           OfflineRepayReserveContext context,
                           Map<String, Object> facts) {
        BizFlowReq<OfflineRepayReserveContext> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        executeReq.setFacts(facts);
        executeReq.setRequestParam(context);
        bizFlowClient.runBizFlow(executeReq);
    }

    /**
     * 回调callback节点
     *
     * @param bizSerial
     * @param facts
     */
    public void callBackBizFlow(OfflineRepayReserveContext context,
                                String bizSerial,
                                Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("CALLBACK");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            bfFlowInfos.forEach(bfFlowInfo -> {
                BizFlowReq<Object> executeReq = new BizFlowReq<>();
                executeReq.setBizKey(bfFlowInfo.getBizKey());
                executeReq.setBizSerial(bizSerial);
                executeReq.setFacts(facts);
                executeReq.setRequestParam(context);
                BizflowResp bizflowResp = bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
                this.dealBizFlowResp(bizflowResp);
            });
        }
    }

    /**
     * 处理bizflow异常结束但流程没结束的场景
     *
     * @param bizflowResp
     */
    public void dealBizFlowResp(BizflowResp bizflowResp) {
        String bizSerial = bizflowResp.getBizSerial();
    }

    /**
     * 回调callback节点
     *
     * @param bizSerial
     * @param facts
     */
    public BizflowResp callBackBizFlow(String bizSerial, Map<String, Object> facts) {
        final BizflowResp bizflowResp = this.callBackBizFlowV2(bizSerial, facts);
        if (bizflowResp != null) {
            return bizflowResp;
        }
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("CALLBACK");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            final BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(facts);
            return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        }
        return null;
    }

    /**
     * 业务流1.5
     * 回调callback节点
     *
     * @param bizSerial
     * @param facts
     */
    public BizflowResp callBackBizFlowV2(String bizSerial, Map<String, Object> facts) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial)
                .andExecStatusEqualTo("PAUSED");
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);

        if (CollectionUtils.isNotEmpty(bfFlowInfos)) {
            final BfFlowInfo bfFlowInfo = bfFlowInfos.get(0);
            BizFlowReq<Object> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bfFlowInfo.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setFacts(facts);
            return bizFlowClient.callbackBizFlow(executeReq, null, "MERGE");
        }
        return null;
    }
}
