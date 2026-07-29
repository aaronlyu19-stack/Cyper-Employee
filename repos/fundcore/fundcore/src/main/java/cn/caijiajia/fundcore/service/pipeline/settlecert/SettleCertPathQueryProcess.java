package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 结清证明路径查询
 */
@Slf4j
@Component
public class SettleCertPathQueryProcess extends AutoNameProcess<SettleCertGwTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonService commonService;


    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {
        String bank =bo.getBank();
        if (commonService.isDarkness(bank)) {
            return pause(bank + "资方黑暗期，暂停业务");
        }
        if (!StringUtils.isEmpty(bo.getStatusType())) {
            return next();
        }

        SettleCertResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.SETTLE_CERT_QUERY_FUND, bo.getData().toJSONString(), SettleCertResult.class);
        if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
            bo.setSettleCertResult(result);
            bo.setPath(result.getPath());
            return next();
        }
        return pause();
    }

}
