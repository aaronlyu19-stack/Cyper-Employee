package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.TERMINAL_STATUS;

@Slf4j
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.CREDIT_NOTIFY, BizSupportEnum.CREDIT_NOTIFY_BY_LEND})
public class CreditNotifyHandler extends DefaultFundgwCallbackHandler<CreditApplyResult> {
    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, CreditApplyResult result) {
        String applyNo = result.getApplyNo();
        if (StringUtils.isNotBlank(applyNo)) {
            boolean onceCredit = configs.getOnceCreditApply().contains(event.getBank().name())
                    || configs.getSupSecondCreditApply().contains(event.getBank().name());
            CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(applyNo);
            if (BankEnum.XZTRUST.name().equals(event.getBank().name())) {
                setLimitAmt(creditInfo, result);
                return Optional.ofNullable(creditInfo)
                        .map(credit -> TERMINAL_STATUS.contains(credit.getCreditStatus()) ? null : credit.getRsv3())
                        .orElse(null);
            } else {
                return getBizSerial(creditInfo, applyNo, onceCredit);
            }
        }
        return null;
    }

    @Override
    public JSONObject buildBody(CreditApplyResult result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getApplyNo());
        return jsonObject;
    }

    private String getBizSerial(CreditInfo creditInfo, String applyNo, boolean onceCredit) {
        log.info("CreditNotifyHandler.getBizSerial() creditInfo:{}, applyNo:{}, onceCredit:{}",
                JSON.toJSONString(creditInfo), applyNo, onceCredit);

        if (onceCredit) {
            // 如果是一次授信，找不到授信记录，直接抛出异常
            if (Objects.isNull(creditInfo)) {
                throw CommonExceptionFactory.creditNotFountException;
            }
            return TERMINAL_STATUS.contains(creditInfo.getCreditStatus()) ? null : creditInfo.getRsv3();
        }

        // 如果是福琪，授信流水号和放款流水号是一致的，则查询stageOrder中transSerial, 其他资方笔笔授信流水号没有存储
        StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(applyNo);
        if (DbKeyThreadlocalStore.getBankThreadLocal().startsWith("FUQI") && stageOrder == null) {
            throw CommonExceptionFactory.orderNotFoundException;
        }
        if (configs.getBankProperties().get("SUPPORTBANKS").get(DbKeyThreadlocalStore.getBankThreadLocal()) != null
                && (Boolean) configs.getBankProperties().get("SUPPORTBANKS").get(DbKeyThreadlocalStore.getBankThreadLocal()) && stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderBizSerial(applyNo);
        }
        log.info("授信回调:stageOrder = {}", JSONObject.toJSONString(stageOrder));
        return Optional.ofNullable(stageOrder)
                .map(order -> TERMINAL_STATUS.contains(order.getHbStatus()) ? null : order.getBizSerial())
                .orElse(creditInfo == null ? null : creditInfo.getRsv3());
    }

    private void setLimitAmt(CreditInfo creditInfo, CreditApplyResult result) {
        Integer limitAmt = 5000000;
        Integer maxLimitAmt = 20000000;
        if (creditInfo != null) {
            List<BfProcessInfo> bfProcessInfos = bfFlowService.queryBfProcessBySerialAndProcessBeanName(creditInfo.getRsv3(), "creditApplyProcess");
            if (!CollectionUtils.isEmpty(bfProcessInfos)) {
                BfProcessInfo bfProcessInfo = bfProcessInfos.get(0);
                LendTransBo lendTransBo = Optional.ofNullable(bfProcessInfo).map(BfProcessInfo::getParam).map(string -> {
                    String value = String.valueOf(JSONObject.parseObject(string).get("value"));
                    return Optional.ofNullable(value).map(valueTmp -> JSONObject.parseObject(valueTmp, LendTransBo.class)).orElse(null);
                }).orElse(null);
                if (lendTransBo != null && lendTransBo.getDataJson() != null) {
                    if (lendTransBo.getDataJson().containsKey("HBCreditLimit")) {
                        Integer amt = new BigDecimal(lendTransBo.getDataJson().getInteger("HBCreditLimit")).multiply(new BigDecimal(1.8)).intValue();
                        limitAmt = Math.min(amt, maxLimitAmt);
                        log.info("授信回调applyNo{}:limitAmt= {}", result.getApplyNo(), limitAmt);
                    }
                }
            }
        }
        result.setLimitAmt(limitAmt);
        log.info("授信回调返回结果:result= {}", result);
    }
}
