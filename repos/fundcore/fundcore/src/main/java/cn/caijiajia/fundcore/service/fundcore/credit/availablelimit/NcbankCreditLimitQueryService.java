package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 更新额度信息
 * @author liuchenglong
 * @date 2025/01/16 下午6:55
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.NCBANK, supportBanks = {BankEnum.NCXWDBANK})
public class NcbankCreditLimitQueryService implements ICreditLimitService{

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 授信额度查询
     *
     * @param bank 资方
     * @param uid  用户id
     * @param amount 金额
     * @param assetId 资金包
     * @return 授信额度信息
     */
    @Override
    public CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId) {
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        JSONObject obtainData = obtainDataService.obtainDate(DbKeyThreadlocalStore.getBankThreadLocal(), ObtainTypeEnum.LIMIT_QUERY, creditInfo);

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.ASSET_ID,assetId);
        dataJson.put(GwParamKeyConstant.BANK,bank);
        dataJson.put(GwParamKeyConstant.DATA, obtainData);

        CreditApplyResult creditApplyResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditApplyResult.class);
        if (null == creditApplyResult) {
            return null;
        }
        if (StatusEnum.SUCCESS.equals(creditApplyResult.getStatus())) {
            return  CreditLimitBo.builder()
                    .creditAvailableLimit(new BigDecimal(String.valueOf(creditApplyResult.getAvailLimitAmt())))
                    .creditLimit(new BigDecimal(creditApplyResult.getLimitAmt()))
                    .creditEndDate(Objects.isNull(creditApplyResult.getCreditEndDt()) ? null : DateUtils.dateToString(creditApplyResult.getCreditEndDt(), DateStyle.YYYY_MM_DD))
                    .build();
        }
        return null;
    }

    /**
     * 更新授信表额度信息和有效期
     *
     * @param bank 资方
     * @param uid 用户id
     * @param amount 金额
     * @param assetId 资金包
     */
    @Override
    public void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId) {
        try{
            CreditLimitBo creditLimitBo = getCreditLimit(bank, uid, amount, assetId);
            if(creditLimitBo ==  null){
                return;
            }
            CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                    .uid(uid).bank(bank)
                    .assetId(assetId).build());
            if (null == creditInfo) {
                return;
            }
            if (null == creditLimitBo.getCreditAvailableLimit() ||
                    creditLimitBo.getCreditAvailableLimit().compareTo(BigDecimal.ZERO) < 0 ||
                    creditLimitBo.getCreditAvailableLimit().compareTo(BigDecimal.valueOf(creditInfo.getCreditLimit())) > 0) {
                return;
            }
            CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
            updateInfo.setId(creditInfo.getId());
            updateInfo.setRsv2(creditLimitBo.getCreditEndDate());
            updateInfo.setCreditLimit(creditLimitBo.getCreditLimit().intValue());
            updateInfo.setCreditAvailableLimit(creditLimitBo.getCreditAvailableLimit().intValue());
            // 更新授信表额度和有效期
            creditInfoService.updateByPrimaryKeySelective(updateInfo);
        }catch(Exception e){
            log.warn("NcbankCreditLimitQueryService.availableLimitRecovery  bank={},查询用户额度失败,uid={}, 异常原因:{}", bank, e);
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
    @Override
    public void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }

    /**
     * 更新授信表额度信息和有效期
     *
     * @param bank 资方
     * @param uid 用户id
     * @param amount 金额
     * @param assetId 资金包
     */
    @Override
    public void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }
}