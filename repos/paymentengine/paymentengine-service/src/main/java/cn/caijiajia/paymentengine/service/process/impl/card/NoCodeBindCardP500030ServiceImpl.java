package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.context.NoCodeBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 同步协议号信息(如需)
 * @description: 同步协议号信息(如需)
 * @author: wuqingwu
 * @create: 2024/08/11 17:57
 */
@Slf4j
@Process(BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500030)
public class NoCodeBindCardP500030ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Override
    public String getName() {
        return BizFlowConstants.NO_CODE_BIND_CARD_NODE_P500030;
    }

    /**
     *
     * 流程处理
     * @param noCodeBindCardContext 上下文对象
     * @return 处理结果
     */
    @Override
    public ProcessResult process(NoCodeBindCardContext noCodeBindCardContext) {
        NoCodeBindCardReq noCodeBindCardReq = noCodeBindCardContext.getNoCodeBindCardReq();
        if(CollectionUtils.isEmpty(noCodeBindCardReq.getContractInfoList())){
            return createSuccessProcessResult();
        }
        List<NoCodeBindCardReq.ContractInfo> contractInfoList = noCodeBindCardReq.getContractInfoList();
        ShareSignContractReq signContractReq = ShareSignContractReq.builder()
                .shareFund(contractInfoList.get(0).getShareFund())
                .uid(noCodeBindCardReq.getUid())
                .name(noCodeBindCardReq.getUserName())
                .mobile(noCodeBindCardReq.getBankMobile())
                .certificateNo(noCodeBindCardReq.getCertificateNo())
                .build();
        List<ShareSignContractReq.SignContractInfo> signContractInfos = Lists.newArrayList();
        contractInfoList.forEach(item ->{
            signContractInfos.add(ShareSignContractReq.SignContractInfo.builder()
                    .cardNo(noCodeBindCardReq.getCardNo())
                    .bankName(item.getBankName())
                    .cardType(noCodeBindCardReq.getCardType())
                    .contractNo(item.getContractNo())
                    .thirdPartyChannel(item.getThirdPartyChannel())
                    .needCheckContractNo(item.isNeedCheckContractNo())
                    .merchId(item.getMerchId())
                    .build());
        });
        signContractReq.setSignContractInfos(signContractInfos);
        paymentValidationClient.batchSaveShareSignContract(signContractReq);
        return createSuccessProcessResult();
    }

}
