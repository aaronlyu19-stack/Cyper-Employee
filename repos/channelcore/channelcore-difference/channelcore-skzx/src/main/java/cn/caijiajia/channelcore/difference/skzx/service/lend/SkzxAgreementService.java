package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.handle.contract.ContractUrlHandlerService;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.Agreement;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/14 17:13
 */
@Service
public class SkzxAgreementService {

    @Autowired
    private ContractUrlHandlerService contractUrlHandlerService;

    public Agreement buildAgreement(ContractUrlRequest contractUrlRequest) {
        ContractUrlResponse contractUrlResponse = contractUrlHandlerService.handle(contractUrlRequest);
        return Agreement.builder()
                .agreementName(contractUrlResponse.getTitle())
                .h5url(contractUrlResponse.getContractUrl())
                .build();
    }

    public List<Agreement> buildAgreementList(LendOrder lendOrder, String loanStatus) {
        if (!ResultStatusEnum.SUCCESS.getCode().equals(loanStatus)) {
            return Lists.newArrayList();
        }
        return Lists.newArrayList(buildAgreement(ContractUrlRequest.builder()
                .contractPage(4)
                .term(lendOrder.getStage())
                .amount(lendOrder.getAmount().intValue())
                .uid(lendOrder.getUid())
                .termUnit(2)
                .userId(lendOrder.getCuid())
                .orderNo(lendOrder.getOrderNo())
                .uid(lendOrder.getUid())
                .build()));
    }
}
