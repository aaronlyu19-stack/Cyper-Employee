package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * 阳光消金个性化参数
 */
@Slf4j
@Service
@SupportBank(BankEnum.YGXJCFC)
public class YgxjcfcContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null || !Objects.equals(lendTransBo.getBizSupport(), LEND)) {
            return bankContractCreatedReq;
        }

        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendTransBo.getStageOrderNo());
        LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);

        Map<String, String> lendExtParam = Optional.ofNullable(lendProcessParam.getLendResult()).map(QuotaHandleResult::getLendExtParam).orElse(null);
        if(Objects.nonNull(lendExtParam) && !lendExtParam.isEmpty()){
            //V2字段bankLendContractNo
            lendTransBo.getLendProcess().getLendResult().setContractNo(lendExtParam.get("contractNo"));
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setRepaymentDay(lendExtParam.get("firstRepayDueDate").substring(6));

            BankContractCreatedReq.FeeRateInfo feeRateInfo = bankContractCreatedReq.getLendInfo().getFeeRateInfo();
            feeRateInfo.setPublishDate(DateUtils.stringToDate(lendExtParam.get("lprReleaseDate"), DateStyle.YYYYMMDD));
            feeRateInfo.setLPRValue(new BigDecimal(lendExtParam.get("lprPricing")).multiply(new BigDecimal("100"))
                    .setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
            feeRateInfo.setInterestrate(String.valueOf(new BigDecimal(lendExtParam.get("lprFloatPoint")).multiply(new BigDecimal(10000))));

        }
        return bankContractCreatedReq;
    }
}