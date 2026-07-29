package cn.caijiajia.fundcore.service.fundcore.repay.repay.imp;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.fundcore.bo.common.CreditRepayBo;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepay;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepayBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.LoanIncomeInfoLog;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.CreditRepayService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class CreditRepayServiceImpl implements CreditRepayService {
    @Resource
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Override
    public boolean supportBank(String bank) {
        return false;
    }

    @Override
    public CreditRepayResult repayCredit(RepayBo repayBo, CreditRepayBo creditRepayBo) {
        return null;
    }

    @Override
    public CreditRepayResult repayCredit(List<LoanIncomeInfoLog> loanIncomeInfoLog, CreditRepayBo creditRepayBo, OfflineRepayBo offlineRepayBo) {
        return null;
    }

    @Override
    public CreditRepayResult queryCreditRepay(CreditRepayBo creditRepayBo) {
        return null;
    }

    @Override
    public void runOfflineRepay(List<OfflineRepay> offlineRepays) {
        offlineRepays.forEach(offlineRepay -> {
            String bizSerial = UUID.randomUUID().toString();
            String bsKey = configs.getOfflineRepayBizkey().get(offlineRepay.getBank());
            BizFlowReq<OfflineRepayBo> executeReq = new BizFlowReq<>();
            executeReq.setBizKey(bsKey);
            executeReq.setBizSerial(bizSerial);
            Map<String, Object> facts = Maps.newHashMap();
            executeReq.setFacts(facts);
            OfflineRepayBo offlineRepayBo = OfflineRepayBo.builder()
                    .bank(offlineRepay.getBank())
                    .orderNo(offlineRepay.getOrderNo())
                    .stageList(offlineRepay.getStageList())
                    .uid(offlineRepay.getUid())
                    .build();
            executeReq.setRequestParam(offlineRepayBo);
            bizFlowFactory.createBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        });
    }
}
