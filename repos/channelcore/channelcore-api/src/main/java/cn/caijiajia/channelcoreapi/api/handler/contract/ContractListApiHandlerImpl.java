package cn.caijiajia.channelcoreapi.api.handler.contract;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.contract.ContractListQueryResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.ContractMapping;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.contract.ContractQueryService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 协议列表查询
 *
 * @author 黄士民
 * @date 2025/2/28 15:40
 */
@Service
public class ContractListApiHandlerImpl implements IApiHandler<ContractListQueryReq, ContractListQueryResp> {

    @Autowired
    private ContractQueryService contractQueryService;
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public String method() {
        return Method.CONTRACT_LIST.getMethod();
    }

    @Override
    public ContractListQueryResp handle(ContractListQueryReq contractListQueryReq) {
        ValidateUtil.checkArgument(Objects.nonNull(contractListQueryReq.getContractScene()), ResponseEnum.PARAM_ERROR, "contractScene不能为空");
        if(StringUtils.isNotEmpty(contractListQueryReq.getLendSerial()) && StringUtils.isBlank(contractListQueryReq.getChannelLoanId())){
            LendRecord lendRecord = lendRecordService.getLendRecord(contractListQueryReq.getLendSerial());
            contractListQueryReq.setChannelLoanId(Optional.ofNullable(lendRecord).map(LendRecord::getChannelLoanId).orElse(""));
        }
        // 转换业务对象
        ContractListQueryBO contractListQueryBO = ContractMapping.INSTANCE.convertContractListBO(contractListQueryReq);
        final List<ContractInfoBO> contractInfoBOList = contractQueryService.queryContractList(contractListQueryBO);
        final ContractListQueryResp contractListQueryResp = new ContractListQueryResp().setContractList(contractInfoBOList).setBankNames(contractListQueryBO.getBankNames());
        return RespUtil.createSuccessResp(contractListQueryResp);
    }

    @Override
    public Class<ContractListQueryReq> requestClass() {
        return ContractListQueryReq.class;
    }
}
