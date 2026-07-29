package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbloandeal.bo.configs.LoanResultPageBo;
import cn.caijiajia.hbloandeal.common.bo.ItemBo;
import cn.caijiajia.hbloandeal.common.constant.ConfirmLendResultConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CardDelegator;
import cn.caijiajia.hbloandeal.domain.LendConfirmRecord;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.insure.req.TyingLendReq;
import cn.caijiajia.hbloandeal.lend.req.ConfirmLendReq;
import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;

/**
 * 借款确认
 *
 * @author wangtingting
 */
@Service
@Slf4j
public class ConfirmLendService {

    private static final String BANK_ASSET_SEPRATOR = "-";

    @Autowired
    private Configs configs;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    private ThreadLocal<DecimalFormat> df = ThreadLocal.withInitial(() -> new DecimalFormat(",##0.00"));


    public List<ItemBo> buildItemBo(Integer lendAmount, Integer stage, InsureLendReq insureReq, TyingLendReq tyingLendReq, String lendCardId, String assetBank, String assetId) {
        List<ItemBo> itemBoList = com.google.common.collect.Lists.newArrayList();
        Map<String, ItemBo> lendInfo = configs.getConfirmLendResult();

        //借款金额信息
        ItemBo amountConf = lendInfo.get(ConfirmLendResultConstants.LEND_MESSAGE_AMOUNT_KEY);
        itemBoList.add(ItemBo.builder()
                .itemKey(amountConf.getItemKey())
                .itemValue(String.format(amountConf.getItemValue(), df.get().format((lendAmount) / 100.0)))
                .build());

        //分期信息
        ItemBo stageConf = lendInfo.get(ConfirmLendResultConstants.LEND_MESSAGE_STAGE_KEY);
        itemBoList.add(ItemBo.builder()
                .itemKey(stageConf.getItemKey())
                .itemValue(String.format(stageConf.getItemValue(), stage))
                .build());

        //保险信息
        InsureLendReq insureLendReq = buildInsureLendReq(insureReq, tyingLendReq);
        ItemBo insureConf = lendInfo.get(ConfirmLendResultConstants.LEND_MESSAGE_INSURE_KEY);
        if (insureLendReq != null && !org.apache.commons.collections.CollectionUtils.isEmpty(insureLendReq.getInsureContentList())) {
            for (InsureLendReq.InsureInfo insure : insureLendReq.getInsureContentList()) {
                itemBoList.add(ItemBo.builder()
                        .itemKey(insure.getInsureName())
                        .itemValue(String.format(insureConf.getItemValue(), df.get().format((Integer.valueOf(insure.getAmount())) / 100.0)))
                        .build());
            }
        }

        //</img>标签
        String bankIconHtml = (String) configs.getBankIconConfig().get("imageHtml");
        //卡信息
        CardBo cardBo = cardDelegator.getCardsByCardId(lendCardId);
        if (cardBo != null) {
            ItemBo cardConf = lendInfo.get(ConfirmLendResultConstants.LEND_MESSAGE_CARD_KEY);
            Map<String, Map<String, String>> bankPicUrl = configs.getBankPictureUrls();
            String bankName = cardBo.getBankName();
            String bankIcon = bankPicUrl.containsKey(bankName) ? bankPicUrl.get(bankName).get(cardBo.getCardType()) : cardBo.getBankPicUrl();
            itemBoList.add(ItemBo.builder()
                    .imageIcon(bankIcon)
                    .itemKey(cardConf.getItemKey())
                    .itemValue(StringUtils.isNotBlank(bankIcon) ? String.format(cardConf.getItemValue(), bankIcon, bankName, LoandealUtils.getCardTailNumber(cardBo.getCardNo(), 4))
                            : String.format(cardConf.getItemValue().substring(cardConf.getItemValue().indexOf(bankIconHtml) + bankIconHtml.length()), bankName, LoandealUtils.getCardTailNumber(cardBo.getCardNo(), 4)))
                    .build());
        }

        //放款机构信息
        Map<String, LoanResultPageBo> loanResultPageBoMap = configs.getLoanResultPageConfig();
        ItemBo bankConf = lendInfo.get(ConfirmLendResultConstants.LEND_MESSAGE_BANK_KEY);
        StringBuilder bankName = new StringBuilder();
        //放款特殊展示
        if (StringUtils.isNotEmpty(assetId) && MapUtils.isNotEmpty(loanResultPageBoMap) && loanResultPageBoMap.containsKey(assetBank)
                && assetId.equals(loanResultPageBoMap.get(assetBank).getLoanAssetId())) {
            bankName.append(getLendInstitution(assetBank, assetId));
        } else {
            bankName.append(BankEnum.ZYB.name().equals(assetBank) ? configs.getConfigurationCopyWriting() : getBankName(assetBank, assetId));
        }
        //从资金配置中心获取bankIcon
        String bankIcon = getBankIconByBankCodeAndAssetId(assetBank, assetId);
        List<String> supportImageSuffixList = (List<String>) configs.getBankIconConfig().get("supportImageSuffix");
        if (StringUtils.isNotBlank(bankIcon) && supportImageSuffixList.stream().anyMatch(suffix -> bankIcon.endsWith(suffix))) {
            itemBoList.add(ItemBo.builder()
                    .itemKey(bankConf.getItemKey())
                    .itemValue(bankConf.getItemValue().contains(bankIconHtml)
                            ? String.format(bankConf.getItemValue(), bankIcon, bankName)
                            : String.format(bankConf.getItemValue(), bankName))
                    .build());
            return itemBoList;
        }

        itemBoList.add(ItemBo.builder()
                .itemKey(bankConf.getItemKey())
                .itemValue(bankConf.getItemValue().contains(bankIconHtml)
                        ? String.format(bankConf.getItemValue().substring(bankConf.getItemValue().indexOf(bankIconHtml) + bankIconHtml.length()), bankName)
                        : String.format(bankConf.getItemValue(), bankName))
                .build());
        return itemBoList;
    }

    /**
     * 获取资方名称
     *
     * @param bank
     * @return
     */
    public String getBankName(String bank, String assetId) {
        if (configs.getBankNameSwitch() == 1) {
            return assetBankConfigService.getDisplayNameToGuest(bank, assetId);
        }
        return assetBankConfigService.getBankName(bank);
    }

    /**
     * 获取放款机构名称
     *
     * @param bank
     * @return
     */
    public String getLendInstitution(String bank, String assetId) {
        if (configs.getLendInstitutionNameGrayConfig() == 1) {
            return assetBankConfigService.getLendInstitution(bank, assetId);
        }
        Map<String, LoanResultPageBo> loanResultPageBoMap = configs.getLoanResultPageConfig();
        return loanResultPageBoMap.get(bank).getInstitutionName();
    }





    public InsureLendReq buildInsureLendReq(InsureLendReq insureLendReq, TyingLendReq tyingLendReq) {

        if (tyingLendReq != null && tyingLendReq.getTyingToken() != null) {
            InsureLendReq.InsureInfo insureInfo = new InsureLendReq.InsureInfo();
            insureInfo.setAmount(tyingLendReq.getAmount());
            insureInfo.setInsureName(tyingLendReq.getTyingName());
            if (insureLendReq == null) {
                insureLendReq = InsureLendReq.builder()
                        .insureCodeList(Lists.newArrayList(tyingLendReq.getTyingCode()))
                        .insureContentList(Lists.newArrayList(insureInfo))
                        .insureToken(tyingLendReq.getTyingToken())
                        .orderNo(tyingLendReq.getOrderNo())
                        .transLogId(tyingLendReq.getTransLogId()).build();
            } else {
                insureLendReq.getInsureCodeList().add(tyingLendReq.getTyingCode());
                insureLendReq.getInsureContentList().add(insureInfo);
            }
        }
        return insureLendReq;
    }



    public void insertConfirmLendRecord(ConfirmLendReq confirmLendReq) {
        LendConfirmRecord lendConfirmRecord = new LendConfirmRecord();
        lendConfirmRecord.setUid(confirmLendReq.getUid());
        lendConfirmRecord.setRepaymentWayType(confirmLendReq.getRepaymentWayType());
        lendConfirmRecord.setStage(confirmLendReq.getStage());
        lendConfirmRecord.setLendAmount(confirmLendReq.getLendAmount());
        lendConfirmRecord.setLendCardId(confirmLendReq.getLendCardId());
        lendConfirmRecord.setLendPurpose(confirmLendReq.getLendPurposeLabel());

        lendConfirmRecord.setLoanLifeToken(confirmLendReq.getLoanLifeToken());
        lendConfirmRecord.setBusinessType(confirmLendReq.getBusinessType());
        lendConfirmRecord.setAssetBank(confirmLendReq.getBanks());
        lendConfirmRecord.setAssetProductId(confirmLendReq.getAssetIds());
        lendConfirmRecord.setRepayCardId(confirmLendReq.getRepayCardId());
        lendConfirmRecord.setLendType(confirmLendReq.getLendType());
        if (StringUtils.isNotBlank(confirmLendReq.getLendLocationLabel())) {
            lendConfirmRecord.setLocation(confirmLendReq.getLendLocationLabel());
        }
        if (confirmLendReq.hasCouponId()) {
            lendConfirmRecord.setCouponId(confirmLendReq.getCouponId());
        }
        Map<String, Object> extendMap = Maps.newHashMap();
        if (StringUtils.isNotEmpty(confirmLendReq.getBankInfoToken())) {
            extendMap.put("bankInfoToken", confirmLendReq.getBankInfoToken());
        }
        if (StringUtils.isNotEmpty(confirmLendReq.getPreferredOrderId())) {
            extendMap.put("preferredOrderId", confirmLendReq.getPreferredOrderId());
        }
        if (confirmLendReq.getLendTagEnum() != null) {
            extendMap.put("lendTagEnum", confirmLendReq.getLendTagEnum().name());
        }
        if (StringUtils.isNotEmpty(confirmLendReq.getLendAccountType())) {
            extendMap.put("lendAccountType", confirmLendReq.getLendAccountType());
        }
        if (MapUtils.isNotEmpty(confirmLendReq.getUserProfessionMap())) {
            String userProfession = confirmLendReq.getUserProfessionMap().values().iterator().next();
            extendMap.put("userProfession", userProfession);
        }
        if (confirmLendReq.isAllLoanFlag()) {
            extendMap.put("allLoanFlag", true);
        }
        if (MapUtils.isNotEmpty(extendMap)) {
            lendConfirmRecord.setExtend(JSON.toJSONString(extendMap));
        }
        lendConfirmRecordMapper.insertSelective(lendConfirmRecord);
    }

    public String getBankIconByBankCodeAndAssetId(String bankCode, String assetId) {
        final String keyPrefix = bankCode + BANK_ASSET_SEPRATOR + assetId;
        Map<String, LendRule> fundsPartners = configs.getFundsPartnerConfig();
        for (Map.Entry<String, LendRule> entry : fundsPartners.entrySet()) {
            String key = entry.getKey();
            if (key.equals(keyPrefix) && entry.getValue() != null) {
                log.info("by资方获取bankIcon,key:{},keyPrefix:{},getBankIconByBankAndAssetId:{}", key, keyPrefix, entry.getValue().getUseNewBindCardInterface());
                return StringUtils.defaultIfBlank(entry.getValue().getBankIcon(), "");
            }
        }
        return null;
    }
}
