package cn.caijiajia.channelcoreapi.processor.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.card.BindCardService;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡数据前置校验
 *
 * @author 黄士民
 * @date 2025/1/18 17:46
 */
@Component
public class BindCardCheck extends BaseBindCardProcess {

    @Autowired
    private CheckBindCardService checkBindCardService;
    @Autowired
    private BindCardService bindCardService;

    @Override
    public ProcessResult process(ProcessContext<BindCardContext> processContext, BindCardContext bindCardContext) {
        BindCardBO bindCardBO = bindCardContext.getBindCardBO();
        // 匹配资方
        final Pair<String, String> bindCardAssetBankPair = checkBindCardService.matchBindCardAssetBank(bindCardBO.getBusinessType(), bindCardBO.getBindScene(), bindCardBO.getChannel(), bindCardBO.getUid(),
                bindCardBO.getChannelLendTrialSerial(), bindCardBO.getChannelLendSerial());
        if (bindCardAssetBankPair != null) {
            bindCardBO.setAssetBank(bindCardAssetBankPair.getKey());
            bindCardBO.setAssetId(bindCardAssetBankPair.getValue());
        }
        if (BindCardScene.isLendOrRepay(bindCardBO.getBindScene()) && bindCardAssetBankPair == null) {
            throw new ApiBizException(ResponseEnum.BIND_CARD_SMS_SEND_ERROR, "绑卡场景匹配资方失败");
        }
        // 更新绑卡记录-资方
        bindCardService.updateBindCardRecord(bindCardBO);
        // 绑卡场景判断，检查是否已绑卡。根据资产车间判断是否支持重复绑卡
        bindCardService.repeatBindCardCheck(bindCardBO, bindCardContext.getBindCardConfig());
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "绑卡检验";
    }
}
