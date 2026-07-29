package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.PayoutBalanceBo;
import cn.caijiajia.fundcore.bo.common.PayoutBalanceResult;
import cn.caijiajia.fundcore.bo.credit.CreditContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.operationlog.OperationLogDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.credit.CreditHandlerType;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.OperationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoHandlerFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.CAL_CREDIT_LIMIT;
import static cn.caijiajia.fundcore.bo.config.CreditLimitConfig.HB_CREDIT_LIMIT_BY_RISK;

@Slf4j
@Service
public class SnbankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoHandlerFactory creditInfoHandlerFactory;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoMapper creditInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        log.info("苏宁放款成功额度查询：{}", JSONObject.toJSONString(lendTransBo));

        CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY,
                JSONObject.toJSONString(lendTransBo), CreditApplyResult.class);

        log.info("苏宁同步额度返回：{}", JSONObject.toJSONString(creditApplyResult));

        String certNo = lendTransBo.getLendProcess().getCreditResult().getCertNo();
        creditApplyResult.setCertNo(certNo);
        //用户唯一标示
        lendTransBo.getLendProcess().setOpenId(certNo);

        if (StatusEnum.SUCCESS == creditApplyResult.getStatus()) {
            Optional.of(lendTransBo)
                    .map(LendTransBo::getDataJson)
                    .map(data -> Optional.ofNullable(data.getInteger(HB_CREDIT_LIMIT_BY_RISK))
                            .orElse(data.getInteger(CAL_CREDIT_LIMIT)))
                    .ifPresent(calCreditLimit -> {
                        if (creditApplyResult.getLimitAmt() == null || creditApplyResult.getLimitAmt() == 0) {
                            creditApplyResult.setLimitAmt(calCreditLimit);
                        }
                    });
            // 更新授信表状态
            creditApplyResult.setUid(lendTransBo.getUid());
            creditApplyResult.setBank(lendTransBo.getBank());
            creditApplyResult.setApplyNo(lendTransBo.getLendProcess().getCreditApplyNo());
            if (Strings.isNullOrEmpty(creditApplyResult.getCreditNo()) && lendTransBo.getLendProcess().getCreditResult() != null) {
                creditApplyResult.setCreditNo(lendTransBo.getLendProcess().getCreditResult().getCreditNo());
            }
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            updateCreditInfoSuccess(lendTransBo, creditApplyResult);

            // 记录授信快照
            creditInfoHandlerFactory.findCorrectService(CreditHandlerType.CREDIT_INFO_SNAPSHOT).handler(CreditContext.builder()
                    .fund(lendTransBo.getBank()).uid(lendTransBo.getUid()).assetId(lendTransBo.getAssetId()).lendTransBo(lendTransBo).build());
            return;
        }
        throw new CjjServerException(ErrorResponse.LIMIT_QUERY_ERROR_CODE, ErrorResponse.LIMIT_QUERY_ERROR_MSG);
    }

    public void updateCreditInfoSuccess(LendTransBo lendTransBo, CreditApplyResult creditResultInfo) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        if (creditInfo != null) {
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            updateInfo.setCreditStatus(CreditStatusEnum.SUCCESS.toString());
            updateInfo.setCreditNo(creditResultInfo.getCreditNo());
            if (creditResultInfo.getApplyNo() != null) {
                updateInfo.setCreditLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
                updateInfo.setCreditAvailableLimit(creditResultInfo.getLimitAmt() != null ? creditResultInfo.getLimitAmt() : null);
                updateInfo.setResponseInfo(JSONObject.toJSONString(creditResultInfo));
                updateInfo.setRsv1(creditResultInfo.getApplyNo());
                updateInfo.setRsv2(creditResultInfo.getCreditEndDt() == null ? configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()) != null ?
                        DateUtils.dateToString(DateUtils.addDay(new Date(), configs.getSingleCreditEffectiveDay().get(creditResultInfo.getBank()).intValue()), DateStyle.YYYY_MM_DD)
                        : null :
                        DateUtils.dateToString(creditResultInfo.getCreditEndDt(), DateStyle.YYYY_MM_DD));
                updateInfo.setCreditAt(creditResultInfo.getCreditDate() == null ? new Date() : creditResultInfo.getCreditDate());
                //苏宁certno长度超过数据库长度，暂时不保存
                if (StringUtils.isNotBlank(creditResultInfo.getCertNo())) {
                    updateInfo.setCertNo(creditResultInfo.getCertNo());
                }
                if (Objects.nonNull(creditResultInfo.getInterestRate())) {
                    updateInfo.setFundInterestRate(creditResultInfo.getInterestRate());
                }
            }
            creditInfoMapper.updateByPrimaryKeySelective(updateInfo);

            creditInfoService.saveCreditChangeLogByUid(creditInfo.getUid(), updateInfo.getCreditLimit(), updateInfo.getCreditStatus(), updateInfo.getCreditAvailableLimit());
            OperationLogDto unifyOperationLogDto = OperationLogDto.builder()
                    .bizType(OperationLogBizTypeEnum.CREDIT_APPLY)
                    .uid(creditInfo.getUid())
                    .bizSerial(creditInfo.getRsv3())
                    .beforeValue(creditInfo.getCreditStatus())
                    .value(CreditStatusEnum.SUCCESS.name())
                    .fund(creditInfo.getChannel())
                    .requestInfo(JSONObject.toJSONString(creditInfo))
                    .rsv3(creditInfo.getRsv3())
                    .build();
            operationLogService.saveLog(unifyOperationLogDto);
        }
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {

        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        log.info("苏宁放款成功在贷余额查询：{}", JSONObject.toJSONString(lendTransBo));
        PayoutBalanceResult payoutBalanceResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY,
                JSONObject.toJSONString(lendTransBo), PayoutBalanceResult.class);

        log.info("苏宁在贷余额查询返回：{}", JSONObject.toJSONString(payoutBalanceResult));

        if (Objects.nonNull(payoutBalanceResult) && StatusEnum.SUCCESS == payoutBalanceResult.getStatus()) {
            //更新trans_log
            String lendFundcode = convertLendFundCode(payoutBalanceResult);
            log.info("非苏宁银行的资金方名称:{}", lendFundcode);
            if (StringUtils.isNotBlank(lendFundcode)) {
                TransLog transLog = transLogService.selectTransLogByBizSerial(lendTransBo.getBizSerial());
                TransLog updateTransLog = new TransLog();
                if (transLog.getRespInfo() != null) {
                    JSONObject respJson = JSON.parseObject(transLog.getRespInfo());
                    respJson.put("lendFundCode", lendFundcode);
                    updateTransLog.setRespInfo(JSON.toJSONString(respJson));
                } else {
                    JSONObject respJson = new JSONObject();
                    respJson.put("lendFundCode", lendFundcode);
                    updateTransLog.setRespInfo(JSON.toJSONString(respJson));
                }
                updateTransLog.setTransSerial(transLog.getTransSerial());
                transLogService.updateByPrimaryKeySelective(updateTransLog);
            }
        }
    }

    private String convertLendFundCode(PayoutBalanceResult payoutBalanceResult) {
        List<PayoutBalanceBo> detailList = payoutBalanceResult.getDetailList();
        //[当detailList中有多条记录时,返回非苏宁银行的资金方名称]
        if (CollectionUtils.isNotEmpty(detailList) && detailList.size() > 0) {
            String lendFundCoreDetail = detailList
                    .stream()
                    .filter(t -> !t.getFunderName().contains(BankEnum.SNBANK.getBankName()))
                    .map(lendFundCore -> lendFundCore.getFunderName())
                    .collect(Collectors.joining(","));
            return lendFundCoreDetail;
        }
        return null;
    }


    @Override
    public String getBank() {
        return BankEnum.SNBANK.name();
    }
}
