package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankToken;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by huangshimin on 2019-10-14.
 */
@Component
public class CheckTokenProcess extends AutoNameProcess<IBankToken> {

    @Autowired
    private Configs configs;
    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IBankToken> processContext, IBankToken iBankToken) {
        String bank = iBankToken.getBank();
        if (configs.getGetBankTokenInfo().containsKey(bank)) {
            String accessToken = commonService.getAccessToken(bank);
            if (StringUtils.isNotBlank(accessToken)) {
                iBankToken.setAccessToken(accessToken);
            } else {
                return createPausedProcessResult("Token not obtained");
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "CheckTokenProcess";
    }
}
