package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 黄士民
 * @date 2024/10/11 15:41
 */
@Slf4j
@Service
public class FundStandardXdSaveCreditNoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerial(lendTransBo.getBizSerial());

        String openId = lendTransBo.getLendProcess().getCreditPortraitResult().getOpenId();
        if (StringUtils.isBlank(openId)) {
            return createPausedProcessResult("小贷uid为空");
        }

        CreditPortraitWithBLOBs updateCreditPortrait = new CreditPortraitWithBLOBs();
        updateCreditPortrait.setId(creditPortrait.getId());
        // 小贷rsv2存的是：小贷uid
        updateCreditPortrait.setRsv2(openId);
        creditPortraitService.updateByPrimaryKeySelective(updateCreditPortrait);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
