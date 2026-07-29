package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.deductChannel.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductChannelAndProtocolModule;
import cn.caijiajia.fundconfig.common.workshop.constant.NoPaymentProtocolHandleEnum;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.deductChannel.IDeductChannelCheck;
import cn.caijiajia.fundcore.service.standard.repay.repaystrategy.FundStandardRepayStrategyLoader;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 资方支持的扣款渠道。资方支持多家通道时，优先级按勾选的顺序决定。
 * <p>
 * 资方扣款是否由还呗共享支付协议号以及共享的环节。
 * <p>
 * 资金侧未获取到放还款卡的支付协议号时的处理逻辑。资方强制校验协议号时，没取到协议号需将放/还款置失败。资方不强制校验协议号时，可以继续推送资方放/还款，不影响流程。
 */
@Service
public class FundPaymentSignChannelListCheck implements IDeductChannelCheck {

    @Autowired
    private ContractNoSyncService contractNoSyncService;
    @Autowired
    private FundStandardRepayStrategyLoader fundStandardRepayStrategyLoader;
    @Autowired
    protected StandardGrayChecker graySwitcher;

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductChannelAndProtocolModule fundDeductChannelAndProtocolModule) {

        List<CreditContractInfo> creditContractInfoList = fundStandardRepayStrategyLoader.getCreditContractInfo(repayTransBo, context);

        if (CollectionUtils.isEmpty(creditContractInfoList)) {
            Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(repayTransBo.getRepayReq().getCardNo());
            // 过滤一遍是否有匹配的渠道
            creditContractInfoList = fundDeductChannelAndProtocolModule.getFundPaymentSignChannelList().stream().filter(contractNo::containsKey).map(contractNo::get).collect(Collectors.toList());
            // 未获取到协议号的处理逻辑
            List<String> noPaymentProtocolHandle = fundDeductChannelAndProtocolModule.getNoPaymentProtocolHandle();
            if (CollectionUtils.isEmpty(creditContractInfoList) && noPaymentProtocolHandle.contains(NoPaymentProtocolHandleEnum.SET_REPAY_FAILED.name())) {
                throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, repayTransBo.getRepayReq().getCardNo() + "不存在可同步的签约协议");
            }
        }

        // 将协议号填充到上下文
        if (CollectionUtils.isNotEmpty(creditContractInfoList)) {
            CreditContractInfo creditContractInfo = creditContractInfoList.get(0);
            CreditContractInfo contractInfo = new CreditContractInfo();
            BeanUtils.copyProperties(creditContractInfo, contractInfo);
            contractInfo.setCardVo(creditContractInfo.getCardVo());
            repayTransBo.setCreditContractInfo(contractInfo);
            // 是否塞多个协议号，by配置来
            if (graySwitcher.support(StandardBusinessTypeEnum.SYNC_CONTRACT_NO_LIST.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId())) {
                repayTransBo.setCreditContractInfos(creditContractInfoList);
            }
        }

    }

    @Override
    public DeductChannelSceneType scene() {
        return DeductChannelSceneType.FUND_PAYMENT_SIGN_CHANNEL_LIST;
    }
}
