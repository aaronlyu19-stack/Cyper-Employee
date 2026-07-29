package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedChangeBindCardService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.bo.ChangeRepayCardResult;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author machi
 */
public class ZbbankChangeRepayCardService implements ICheckNeedChangeBindCardService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractNoSyncService contractNoSyncService;
    @Autowired
    private SparklingStrategyOutBo.FundConfiguration fundConfiguration;

    @Override
    public ChangeRepayCardResult changeRepayCard(RepayTransBo repayTransBo) {

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(repayTransBo.getRepayReq().getCardNo());
        List<CreditContractInfo> creditContractInfoList = fundConfiguration.getCardNoContractChannel().stream().filter(
                channel -> contractNo.containsKey(channel)).map(contractNo::get).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(creditContractInfoList)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, order.getLendCardNo() + "不存在可同步的签约协议");
        }

        ContractNoSyncReq req = ContractNoSyncReq.builder()
                .bank(repayTransBo.getBank())
                .creditContractInfo(creditContractInfoList.get(0))
                .dataJson(repayTransBo.getDataJson())
                .build();

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.CONTRACT_NO_SYNC,
                JSONObject.toJSONString(req),
                ChangeRepayCardResult.class);
    }
}
