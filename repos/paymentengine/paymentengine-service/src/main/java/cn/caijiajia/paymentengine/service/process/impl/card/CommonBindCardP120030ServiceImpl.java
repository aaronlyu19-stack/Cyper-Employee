package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 协议绑卡获取协议配置
 * @author: wuqingwu
 * @create: 2021/12/01 15:38
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120030)
public class CommonBindCardP120030ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private FundConfigCenter fundConfigCenter;
    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P120030;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
        if(bindCardApplyBo.getAssetBank() == null || StringUtils.isBlank(bindCardApplyBo.getAssetId())
                    || BankEnum.SELF.equals(bindCardApplyBo.getAssetBank())){
            return createSuccessProcessResult();
        }
        bindCardApplyBo.setProtocolPaymentConfig(Boolean.FALSE);
        try {
            //是否要求协议签约信息
            FundBasicConfigModule fundBasicConfigModule = fundConfigCenter.fundBasicConfigModule(bindCardApplyBo.getAssetBank().name(), bindCardApplyBo.getAssetId());
            if(fundBasicConfigModule != null){
                bindCardApplyBo.setProtocolPaymentConfig(fundBasicConfigModule.getProtocolPaymentConfig());
            }
            //渠道信息
            bindCardApplyBo.setPaymentSignChannelList(fundConfigCenter.querySignChannel(bindCardApplyBo.getAssetBank().name(), bindCardApplyBo.getAssetId()));
        } catch (Exception e){
            log.warn("资方属性获取异常:{}",e.getMessage());
            bindCardApplyContext.setHbCode(HBCode.UN_BIND_FUND_CONFIG_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.UN_BIND_FUND_CONFIG_ERROR);
        }
        return createSuccessProcessResult();
    }

}