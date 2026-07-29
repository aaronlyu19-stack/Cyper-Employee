package cn.caijiajia.fundcore.service.fundcore.batch.psbc;

import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.download.DownFileTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class PsbcDownContractService extends LimitQueryService {
    private static final String DOWN_FILE_TYPE = "CONTRACT";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> stageOrderList = stageOrderService.getSuccessOrderByLimit(date, begin, limit);
        stageOrderList.forEach(this::newPipelineTask);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private void newPipelineTask(StageOrder stageOrder) {
        String creditReqNo = "";
        String bsKey = configs.getDownFileBsKey().get(stageOrder.getFund() + "." + DOWN_FILE_TYPE);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (creditInfo != null) {
            creditReqNo = creditInfo.getRsv1();
        }
        String reqParams = stageOrder.getTransSerial() + "," + creditReqNo;
        // 资方业务流输入项
        Map<String, Object> facts = Maps.newHashMap();
        DownFileTransBo fileTransBo = DownFileTransBo.builder().bizSupport(BizSupportEnum.DOWN_FILE)
                .bizSerial(UUID.randomUUID().toString()).bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .fileType(DOWN_FILE_TYPE).prepareFileName(reqParams).build();
        bizFlowFactory.createBizFlow(bsKey, fileTransBo.getBizSerial(), facts, fileTransBo);
    }
}
