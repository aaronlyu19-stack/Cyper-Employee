package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.acl.sequence.SequenceTranslator;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateOrderSnapshotRepository;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.req.order.CreateOrderReq;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class LoanTryOrderProcess extends RecreatePipelineProcess {
    @Autowired
    private RecreateIntegrationService integrationService;

    @Autowired
    private RecreateOrderSnapshotRepository recreateOrderSnapshotRepository;

    @Autowired
    private TryDeductAvailableLimitProcess tryDeductAvailableLimitProcess;

    @Autowired
    private LoanCancelOrderProcess loanCancelOrderProcess;

    @Autowired
    private SequenceTranslator sequenceTranslator;

    @Autowired
    private RecreateCommonService recreateCommonService;



    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder loanTryOrderProcess start");
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        // 生成重建订单的流水号
        String creationSerial = sequenceTranslator.generateSequence("REBUILD_ORDER");
        saveCreateSerial(snapshot, creationSerial, snapshotExtBo);
        integrationService.loanRebuildTry(snapshot, creationSerial, snapshotExtBo);
        return nextProcess(tryDeductAvailableLimitProcess,snapshot.getOrderSnapshotNo());
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder loanTryOrderProcess异常:", ex);
        return nextProcess(loanCancelOrderProcess,snapshot.getOrderSnapshotNo());
    }

    private void saveCreateSerial(RecreateOrderSnapshot snapshot, String createOrderReq, RecreateOrderSnapshotExtBo snapshotExtBo){
        snapshotExtBo.setCreationSerial(createOrderReq);
        recreateOrderSnapshotRepository.updateRecreateOrderSnapshotById(buildRecreateOrderSnapshot(snapshot.getId(), null,JSON.toJSONString(snapshotExtBo)));

    }


    private RecreateOrderSnapshot buildRecreateOrderSnapshot(Long id, String loanNewOrderNo, String extData){
        RecreateOrderSnapshot orderSnapshot = new RecreateOrderSnapshot();
        orderSnapshot.setId(id);
        if(StringUtils.isNotBlank(loanNewOrderNo)){
            orderSnapshot.setLoanNewOrderNo(loanNewOrderNo);
        }
        if(StringUtils.isNotBlank(extData)){
            orderSnapshot.setExtData(extData);
        }
        return orderSnapshot;
    }
}
