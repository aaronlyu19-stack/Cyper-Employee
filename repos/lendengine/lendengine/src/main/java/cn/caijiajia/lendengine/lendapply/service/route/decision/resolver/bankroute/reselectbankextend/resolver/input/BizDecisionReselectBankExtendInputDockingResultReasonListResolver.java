package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.decision.BankInfoByLendRecord;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.util.LendRecordRepositoryUtils;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.api.IBizDecisionReselectBankExtendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.reselectbankextend.dto.BizDecisionReselectBankExtendReq;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Service
public class BizDecisionReselectBankExtendInputDockingResultReasonListResolver implements IBizDecisionReselectBankExtendInputResolver {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Override
    public String resolve(BizDecisionReselectBankExtendReq req) {
        LendApplyBo lendApplyBo = req.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = req.getLendApplyBo().getLendRecordDataBo();
        List<LendRecord> lendRecordList = facadeLendApplySpecialRepository.fetchLendRecordFailedBeforeSwitchBank(lendApplyBo.getStageOrderNo());
        List<BankInfoByLendRecord> bankInfoByLendRecordList = LendRecordRepositoryUtils.fetchBankInfoByLendRecordList(lendRecordList);
        bankInfoByLendRecordList.forEach(bankInfoByLendRecord -> {
            if (StringUtils.equals(bankInfoByLendRecord.getBizSerial(), lendRecordDataBo.getBizSerial())) {
                bankInfoByLendRecord.setDockingResultReason(lendRecordDataBo.fetchDockingResult().getRawReason());
            }
        });
        return bankInfoByLendRecordList.stream()
                .map(BankInfoByLendRecord::getDockingResultReason)
                .map(StringUtils::trimToEmpty)
                .collect(Collectors.joining(", "));
    }

    @Override
    public BizDecisionBankRouteElementEnum elementProvided() {
        return BizDecisionBankRouteElementEnum.DOCKING_RESULT_REASON_LIST;
    }
}
