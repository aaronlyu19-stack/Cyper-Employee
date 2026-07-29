package cn.caijiajia.lendengine.service.impl.trial;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.service.impl.trial.resolver.ResolverCondition;
import cn.caijiajia.lendengine.service.impl.trial.resolver.TrialResolverFactory;
import cn.caijiajia.lendengine.service.trial.ITrialService;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:10
 * @Description:
 */
@Service
public class TrialServiceImpl implements ITrialService {

    @Autowired
    protected FacadeFundConfigClient fundConfigClient;
    @Autowired
    private TrialResolverFactory trialResolverFactory;

    @Override
    public TrialOutput trial(TrialInput input) throws CjjServerException {
        Args.notNull(input, "trialInput");
        input.validate();
        ResolverCondition rc = new ResolverCondition();
        rc.inject(input);
        checkBankAndAssetId(input);
        ITrialResolver trialResolver = trialResolverFactory.getResolver(rc);
        return trialResolver.trial(input);
    }

    private void checkBankAndAssetId(TrialInput input) {
        if (StringUtils.isBlank(input.getAssetBank()) || StringUtils.isBlank(input.getAssetProductId())) {
            return;
        }
        if (fundConfigClient.fundConfigComplete(input.getAssetBank(), input.getAssetProductId())) {
            return;
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH,
                input.getAssetBank() + " - " + input.getAssetProductId());
    }


}
