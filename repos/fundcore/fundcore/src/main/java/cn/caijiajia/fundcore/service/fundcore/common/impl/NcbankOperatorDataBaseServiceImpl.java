package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.ICreditLimitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.*;

/**
 * @author liuchenglong
 * @date 2023/05/30/09:54
 */
@Slf4j
@Service
public class NcbankOperatorDataBaseServiceImpl extends OperatorDataBaseAdapter {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private List<ICreditLimitService> creditAvailableLimitServices;

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        boolean willRefreshAfterCredit = configs.getBankAssetidList().containsKey(CREDIT_LIMIT_REFRESH_AFTER_CREDIT)
                && configs.getBankAssetidList().get(CREDIT_LIMIT_REFRESH_AFTER_CREDIT).contains(lendTransBo.getBank());
        if (willRefreshAfterCredit) {
            // 授信后是否更新额度
            log.info("宁波通商doAfterCreditSuccess{}", JSONObject.toJSONString(lendTransBo));

            CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                    TransCodeEnum.CREDIT_LIMIT_QUERY,
                    JSONObject.toJSONString(lendTransBo),
                    CreditApplyResult.class);

            log.info("宁波通商doAfterCreditSuccess，同步额度返回：{}", JSONObject.toJSONString(creditApplyResult));

            if (!Objects.equals(StatusEnum.SUCCESS, creditApplyResult.getStatus())) {
                return;
            }
            Date creditEndDt = creditApplyResult.getCreditEndDt();
            if (Objects.isNull(creditEndDt)) {
                return;
            }
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (Objects.isNull(creditInfo)) {
                log.info("宁波通商doAfterCreditSuccess，未查询到授信纪录：{}", JSONObject.toJSONString(creditApplyResult));
                return;
            }
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            updateInfo.setRsv2(DateUtils.dateToString(creditEndDt, DateStyle.YYYY_MM_DD));
            // 更新授信表状态
            creditInfoService.updateByPrimaryKeySelective(updateInfo);

            Optional.ofNullable(lendTransBo.getLendProcess())
                    .map(LendProcessParam::getCreditResult)
                    .ifPresent(v -> v.setCreditEndDt(creditEndDt));
        }
    }

    /**
     * 放款成功-更新授信表额度信息和有效期
     * @param context context
     */
    @Override
    public void doAfterLendFinish(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        boolean willRefreshAfterCredit = configs.getBankAssetidList().containsKey(CREDIT_LIMIT_REFRESH_AFTER_LEND)
                && configs.getBankAssetidList().get(CREDIT_LIMIT_REFRESH_AFTER_LEND).contains(lendTransBo.getBank());
        if (willRefreshAfterCredit) {
            // 放款后是否更新额度
            availableLimitRefresh(lendTransBo.getBank(),lendTransBo.getUid(), BigDecimal.ZERO,lendTransBo.getAssetId());
        }
    }

    /**
     * 更新授信表额度信息和有效期
     *
     * @param bank 资方
     * @param uid 用户id
     * @param amount 金额
     * @param assetId 资金包
     */
    private void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), null);
        if(analysisService == null){
            return;
        }
        analysisService.availableLimitRefresh(bank, uid, amount, assetId);
    }

    @Override
    public String getBank() {
        return BankEnum.NCBANK.name();
    }
}
