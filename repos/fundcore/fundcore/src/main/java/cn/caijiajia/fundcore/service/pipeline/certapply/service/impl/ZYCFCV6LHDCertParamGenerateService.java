package cn.caijiajia.fundcore.service.pipeline.certapply.service.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayDayTypeEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.ICerParamGenerateService;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * zycfcv6 联合贷生成凭证
 *
 * @author huchen
 * @date 2025/10/13
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZYCFCV6)
public class ZYCFCV6LHDCertParamGenerateService implements ICerParamGenerateService {
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 构建凭证REQ请求参数
     *
     * @param req req
     * @param lendTransBo lendTransBo bo
     * @return {@link BankVoucherCreatedReq }
     */
    @Override
    public BankVoucherCreatedReq buildReqParams(BankVoucherCreatedReq req, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String orderNo = lendForm.getStageOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        LendProcessParam lendProcessParam = JSON.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        req.getParam().setBankLendContractNo(lendProcessParam.getLoanBizNo());
        return req;
    }
}
