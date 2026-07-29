package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.NEED_QUERY_SYNC_CONTRACT_NO_RESULT;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_QUERY_SYNC_CONTRACT_NO_RESULT;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.TRY_BIND_CARD;

/**
 * 同步协议号
 * Created by huangshimin on 2022-05-24.
 *
 * @author huangshimin
 */
@Slf4j
@Service
public class FundStandardOutSyncRepayContractNoProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private BankTokenService bankTokenService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Autowired
    protected StandardGrayChecker graySwitcher;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayReq repayReq = repayTransBo.getRepayReq();
            String bank = repayReq.getBank();
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
            // 暂时使用绑卡枚举生成流水号
            String syncContractNoApplyNo = sequenceUtil.getSeqNo(bank, TRY_BIND_CARD);
            repayTransBo.setSyncContractNoApplyNo(syncContractNoApplyNo);
            ContractNoSyncResponse response = null;

            if (graySwitcher.support(StandardBusinessTypeEnum.SYNC_CONTRACT_NO_LIST.name(),
                    repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId())
                    && CollectionUtils.isNotEmpty(repayTransBo.getCreditContractInfos())) {
                //循环绑卡 有一次成功就算成功 并记录所有成功的渠道
                List<CreditContractInfo> creditContractInfos = new ArrayList<>();
                for (CreditContractInfo creditContractInfo : repayTransBo.getCreditContractInfos()) {
                    ContractNoSyncReq req = ContractNoSyncReq.builder()
                            .bank(bank)
                            .creditContractInfo(creditContractInfo)
                            .dataJson(repayTransBo.getDataJson())
                            .loanNo(order.getLoanReceiptNo())
                            .stageOrder(order)
                            .syncContractNoApplyNo(syncContractNoApplyNo)
                            .build();
                    req.setToken(bankTokenService.getBankToken(repayTransBo.getBank()));
                    ContractNoSyncResponse itemResponse = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC,
                            JSONObject.toJSONString(req),
                            ContractNoSyncResponse.class);
                    if (Objects.nonNull(itemResponse)) {
                        if (StatusEnum.SUCCESS.equals(itemResponse.getStatus())) {
                            response = itemResponse;
                            creditContractInfos.add(creditContractInfo);
                        } else if (Objects.isNull(response)) {
                            //失败 或 重试
                            response = itemResponse;
                        }
                    }

                }
                //同步成功的渠道列表
                repayTransBo.setCreditContractInfos(creditContractInfos);
            } else {
                ContractNoSyncReq req = ContractNoSyncReq.builder()
                        .bank(bank)
                        .creditContractInfo(repayTransBo.getCreditContractInfo())
                        .dataJson(repayTransBo.getDataJson())
                        .loanNo(order.getLoanReceiptNo())
                        .stageOrder(order)
                        .syncContractNoApplyNo(syncContractNoApplyNo)
                        .build();

                req.setToken(bankTokenService.getBankToken(repayTransBo.getBank()));
                response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC,
                        JSONObject.toJSONString(req),
                        ContractNoSyncResponse.class);
            }

            if (response == null || StatusEnum.PROCESS.equals(response.getStatus())) {
                return createPausedProcessResult("同步协议号未成功，等待重试");
            }

            if (response.getStatus() != StatusEnum.SUCCESS) {
                repayTransBo.setRepayResult(RepayResult.builder()
                        .status(StatusEnum.FAIL)
                        .retCode(String.valueOf(ErrorResponse.CONTRACT_NO_SYNC_FAIL_CODE))
                        .retMsg(ErrorResponse.CONTRACT_NO_SYNC_FAIL_MSG)
                        .build());
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            }

            repayTransBo.setContractNoSyncResponse(response);
            // 还款同步协议号，通常情况不需要结果查询；个性资方需要结果查询时，可通过该方法设置业务流fact
            setQueryFacts(processContext, response, bank);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("同步协议号异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("同步协议号异常");
        }
    }

    private void setQueryFacts(ProcessContext<RepayTransBo> processContext, ContractNoSyncResponse response, String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(NEED_QUERY_SYNC_CONTRACT_NO_RESULT))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList) || !configBankList.contains(bank)) {
            // 当前资方未配置还款计划推送结果查询
            return;
        }

        if (Objects.equals(response.getNeedQuery(), Boolean.TRUE)) {
            processContext.addFact(FACT_NEED_QUERY_SYNC_CONTRACT_NO_RESULT, YesNoEnum.YES.name());
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
