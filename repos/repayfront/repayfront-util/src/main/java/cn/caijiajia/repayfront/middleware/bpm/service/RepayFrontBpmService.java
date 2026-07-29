package cn.caijiajia.repayfront.middleware.bpm.service;

import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.repayfront.client.delegate.OaPlusFeignClient;
import cn.caijiajia.repayfront.client.delegate.dto.BpmResultResp;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmBizCode;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.util.Logger;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
@Slf4j
@Component
public class RepayFrontBpmService {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private OaPlusFeignClient oaPlusFeignClient;

    public ProcessInstanceResp submit(ProcessInstanceReq req, BpmBizCode bpmBizCode) {
        req.setProcessKey(bpmBizCode.getProcessKey());
        if (req.getIssue() == null) {
            req.setIssue(bpmBizCode.getCaption());
        }

        Args.notBlank(req.getProcessKey(), "processKey");
        Args.notBlank(req.getIssue(), "issue");
        Args.notBlank(req.getSummary(), "summary");
        Args.notNull(req.getVariables(), "variables");

        return flowplusFeignDelegator.startProcess(req);
    }

    public BpmStatus result(BpmBizCode bpmBizCode, String orderNo) {
        Args.notNull(bpmBizCode, "bpmBizCode");
        Args.notBlank(orderNo, "orderNo");

        String bpmResultRespStr = oaPlusFeignClient.bpmResult(bpmBizCode.getProcessKey(), orderNo);
        BpmResultResp bpmResultResp = JSON.parseObject(bpmResultRespStr, BpmResultResp.class);
        if (bpmResultResp == null || bpmResultResp.getStatus() == null) {
            LOGGER.warn(null, "bpm工单审批结果获取出现异常");
            return BpmStatus.STATUS_APPROVING;
        }
        return bpmResultResp.getStatus();
    }
}
