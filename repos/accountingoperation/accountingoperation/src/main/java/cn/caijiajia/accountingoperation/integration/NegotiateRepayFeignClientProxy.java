package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.bo.NegotiateRepayInfoBo;
import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import cn.caijiajia.accountingoperation.common.exception.BizException;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.NegotiateRepaymentTrialReq;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.feecalculator.common.v2.req.negotiate.NegotiateTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.negotiate.NegotiateTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.NegotiateRepaymentFeignClient;
import cn.sunline.cls.own.service.api.tfm.proto.*;
import cn.sunline.feignclient.NegotiateRepaymentClient;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Objects;


/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/27 16:35
 */
@Slf4j
@Service
public class NegotiateRepayFeignClientProxy {

    @Autowired
    private NegotiateRepaymentFeignClient negotiateRepaymentFeeClient;

    @Autowired
    private NegotiateRepaymentClient negotiateRepaymentLoanClient;

    @Autowired
    private ContractFeignClient contractFeignClient;

    public NegotiateTrialResp negotiateRepayTrial(NegotiateRepaymentTrialReq repaymentTrialReq) {
        String negotiateDay = DateUtil.conver2Str(repaymentTrialReq.getFirstRepaymentDate());
        String bizSerial = StringUtils.join(repaymentTrialReq.getOrderNo(), repaymentTrialReq.getNegotiateAmount(), repaymentTrialReq.getNegotiateStage(), negotiateDay);
        NegotiateTrialReq negotiateTrialReq = NegotiateTrialReq.builder()
                .uid(repaymentTrialReq.getUid())
                .bizSerial(bizSerial)
                .negotiateApplyAmount(repaymentTrialReq.getNegotiateAmount())
                .negotiateStage(repaymentTrialReq.getNegotiateStage())
                .firstRepaymentDate(repaymentTrialReq.getFirstRepaymentDate()).build();
        NegotiateTrialResp negotiateTrialResp = negotiateRepaymentFeeClient.negotiateTrialTrial(negotiateTrialReq);
        log.info("协商还款试算返回结果{}", JSON.toJSONString(negotiateTrialResp));
        Checker.checkAndThrowException(Objects.isNull(negotiateTrialResp) || Objects.isNull(negotiateTrialResp.getNegotiateAmount())
                || Collections.isEmpty(negotiateTrialResp.getNegotiateStagePlanList()), "协商还款试算失败");
        return negotiateTrialResp;

    }

    public NegotiateRepaymentResp loancoreNegotiateCancel(NegotiateRepaymentCancelReq negotiateRepaymentCancelReq) {
        return negotiateRepaymentLoanClient.cancel(negotiateRepaymentCancelReq);
    }


    public NegotiateRepaymentQueryResp negotiateRepayQuery(NegotiateRepaymentQueryReq negotiateRepaymentQueryReq) {
        try {
            NegotiateRepaymentQueryResp negotiateRepaymentQueryResp = negotiateRepaymentLoanClient.queryRecord(negotiateRepaymentQueryReq);
            Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentQueryResp) || StringUtils.isBlank(negotiateRepaymentQueryResp.getCode()), "协商还款查询失败");
            return negotiateRepaymentQueryResp;
        } catch (Exception e) {
            throw new BizException(NegotiateRepaymentResultEnum.SYSTEM_ERROR);
        }
    }

    public NegotiateRepaymentResp negotiateRepayConfirm(NegotiateRepaymentConfirmReq negotiateRepaymentConfirmReq) {
        NegotiateRepaymentResp negotiateRepaymentResp = negotiateRepaymentLoanClient.confirm(negotiateRepaymentConfirmReq);
        Checker.checkAndThrowException(Objects.isNull(negotiateRepaymentResp) || StringUtils.isBlank(negotiateRepaymentResp.getCode()), "协商还款确认失败");
        return negotiateRepaymentResp;

    }

    /**
     * 检查协议是否生成
     */
    public void checkNegotiateContract(NegotiateRepayInfoBo negotiateRepayInfoBo) {
        ContractInfoQueryReqV2 contractInfoQueryReqV2 = new ContractInfoQueryReqV2();
        contractInfoQueryReqV2.setUid(negotiateRepayInfoBo.getUid());
        contractInfoQueryReqV2.setBizSerial(negotiateRepayInfoBo.getBizSerial());
        contractInfoQueryReqV2.setScenePeriods(java.util.Collections.singletonList(ScenePeriodsEnum.NEGOTIATE_REPAY.name()));
        ContractCreatedRespV2 contractCreatedRespV2 = contractFeignClient.querySnapshotsInfo(contractInfoQueryReqV2);
        if (!Boolean.FALSE.equals(contractCreatedRespV2.getBlock())) {
            // 非阻塞直接返回
            log.info("协商还款确认阶段协议校验未通过，bizSerial{}", negotiateRepayInfoBo.getBizSerial());
            Checker.throwClientException(NegotiateRepaymentResultEnum.CONTRACT_VALIDATE_ERROR.getMsg());
        }
    }

}
