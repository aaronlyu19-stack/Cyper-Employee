package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.bo.repay.AssetLightRepayDetailResp;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.VcodeFeignClient;
import cn.caijiajia.hbloandeal.service.card.CardV2ManageService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.DefaultDebitCardService;
import cn.caijiajia.hbloandeal.service.magicquery.MagicQueryInvokeService;
import cn.caijiajia.lendengine.common.req.AvailableLimitReq;
import cn.caijiajia.lendengine.common.req.FunctionReq;
import cn.caijiajia.lendengine.common.resp.AvailableLimitResp;
import cn.caijiajia.loan.common.constants.ApiChannelEnum;
import cn.caijiajia.loanproduct.common.Resp.bo.RepayAmountComponent;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Auther: houjun
 * @Date: 2018/7/18 20:55
 * @Description:
 */
@Component
@Slf4j
public class LPFunctions {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private VcodeFeignClient vcodeDelegator;

    @Autowired
    private MagicQueryInvokeService magicQueryInvokeService;

    @Autowired
    private DefaultDebitCardService defaultDebitCardService;

    @Autowired
    private CardV2ManageService cardV2ManageService;


    /**
     * 还款金额组成
     *
     * @return
     * @Param assetbank 资方
     * @Param orderNo 订单编号
     * @Param startStage 分期开始期数
     * @Param endStage 分期结束期数
     */
    public RepayAmountComponent getRepayAmountComponent(BankEnum assetbank, String orderNo, Integer startStage, Integer endStage) {
        try {
            AssetLightRepayDetailResp assetLightRepayDetailResp = AssetLightRepayDetailResp.builder().build();
            if (assetLightRepayDetailResp != null) {
                RepayAmountComponent repayAmountComponent = RepayAmountComponent.builder()
                        .amount(assetLightRepayDetailResp.getAmount())
                        .amountCaption("总费用")
                        .build();
                if (CollectionUtils.isNotEmpty(assetLightRepayDetailResp.getDetail())) {
                    for (Map<String, String> map : assetLightRepayDetailResp.getDetail()) {
                        repayAmountComponent.addItem(map.entrySet().iterator().next().getKey(), map.entrySet().iterator().next().getValue());
                    }
                }
                return repayAmountComponent;
            }
        } catch (Exception e) {
            log.warn("uid: " + ParameterThreadLocal.getUid(), e);
        }
        return null;
    }




    public String getCurrentPlanNotInTimeMsg(String assetId) {
        String ErrorMsg = configs.getBocConfigs().getCurrentPlanNotInTimeMsg();
        if (configs.getBocConfigs().getCurrentPlanMsgByAssetId() != null && configs.getBocConfigs().getCurrentPlanMsgByAssetId().get(assetId) != null) {
            return configs.getBocConfigs().getCurrentPlanMsgByAssetId().get(assetId);
        }
        return ErrorMsg;
    }

    /**
     * 调用vcode 服务校验动码
     * @param mobile
     * @param seqNo
     * @param vcode
     */
    public void verifyVcode(String mobile, String seqNo, String vcode ){
        Map<String, String> params = new HashMap<>(8);
        params.put("mobile", mobile);
        params.put("seqNo", seqNo);
        params.put("vcode", vcode);
        vcodeDelegator.verifyCode(params);
    }


    public String getLendChannelDesc(String channel) {
        if (StringUtils.isBlank(channel)) {
            return null;
        }
        if ("SHUHE".equals(channel) || HbloandealCommonConstant.CHANNEL_NAME_APP.equals(channel)) {
            return null;
        }
        if ("H5_APPLY".equals(channel)) {
            return "还呗手机网页";
        }
        if ("CALLBOX".equals(channel)) {
            return "电话邀约";
        }
        for (ApiChannelEnum apiChannelEnum : ApiChannelEnum.values()) {
            if (apiChannelEnum.name().equals(channel)) {
                return apiChannelEnum.getDesc();
            }
        }

        return null;

    }

    public String changeCtTitle(String title, boolean isLendRecord) {
        if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
            title = isLendRecord ? "[商城分期]" : "商城分期";
        }
        return title;
    }

    public String getActualAccType(String uid, String bizType, String bank, String assetId) {
        if (StringUtils.isBlank(bizType)) {
            bizType = BusinessTypeEnum.BALANCE_TRANSFER.name();
        }
//        return lendEngineFunctionRpc.getActualAccType(FunctionReq.builder()
        return lendEngineFeignClient.getActualAccType(FunctionReq.builder()
                .bizType(bizType)
                .assetBank(bank)
                .assetProductId(assetId)
                .uid(uid)
                .build());
    }

    public Integer getProductId(String bizType, String accountType, String bank, String assetId) {
        if (StringUtils.isBlank(bizType)) {
            bizType = BusinessTypeEnum.BALANCE_TRANSFER.name();
        }
//        return lendEngineFunctionRpc.getProductId(FunctionReq.builder()
        return lendEngineFeignClient.getProductId(FunctionReq.builder()
                .bizType(bizType)
                .assetBank(bank)
                .assetProductId(assetId)
                .accountType(accountType)
                .build());
    }

    public Integer getGroupId(String accountType, Integer stage) {
//        return lendEngineFunctionRpc.getGroupId(FunctionReq.builder()
        return lendEngineFeignClient.getGroupId(FunctionReq.builder()
                .accountType(accountType)
                .stage(stage)
                .build());
    }

    /**
     * 获取可用额度
     *
     * @param uid
     * @param bizType
     * @param bank
     * @param assetId
     * @param isLargeLoan
     * @param accountType
     * @return
     */
    public AvailableLimitResp getAvailableLimit(String uid, String bizType, String bank, String assetId, boolean isLargeLoan, String accountType) {

        bizType = isLargeLoan ? LendTypeEnum.LARGE_LOAN.name() : bizType;
        if (StringUtils.isBlank(bizType)) {
            bizType = BusinessTypeEnum.BALANCE_TRANSFER.name();
        }
//        AvailableLimitResp availableLimitResp = lendEngineFunctionRpc.getAvailableLimit(AvailableLimitReq.builder()
        AvailableLimitResp availableLimitResp = lendEngineFeignClient.getAvailableLimit(AvailableLimitReq.builder()
                .uid(uid)
                .bizType(bizType)
                .assetBank(bank)
                .assetProductId(assetId)
                .accountType(accountType)
                .lendSource(HbloandealCommonConstant.CHANNEL_NAME_APP)
                .build());
        return availableLimitResp;
    }


    /**
     * 查询用户是否有随借随还的借款资格
     * @Param uid
     * @Param businessType
     * @return
     */

    public boolean isCanRepaymentAny(String uid,String businessType) {
        //是否走魔方调用
        return magicQueryInvokeService.isCanRepaymentAnyByMagic(uid,businessType);
    }

    public String getBankName(String bank){
        String bankName="";
        if (StringUtils.isEmpty(bank)){
            return bankName;
        }
        BankConfigBo bankConfig = configs.getBankConfig();
        if(bankConfig!=null && CollectionUtils.isNotEmpty(bankConfig.getBankList())){
            for(BankConfigBo.BankBo bankBo:bankConfig.getBankList()){
                if(bank.equals(bankBo.getName())){
                    bankName = bankBo.getBankName();
                    break;
                }
            }
        }
        return bankName;
    }

    /**
     * 现金贷放款成功后设置借款卡为默认卡
     * @param uid
     * @param assetId
     * @param bank
     * @param cardId
     * @return true 成功 false 失败
     * */
    public void setDefaultCard(String uid,String assetId,String bank,String cardId) throws Exception {
        DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo = DefaultDebitCardInfoQueryBo.builder()
                .uid(uid)
                .assetId(assetId)
                .bank(bank)
                .build();
        //获取资方默认卡信息
        DefaultDebitCardInfo defaultDebitCardInfo = defaultDebitCardService.queryDefaultDebitCard(defaultDebitCardInfoQueryBo);
        if (null != defaultDebitCardInfo && cardId.equals(defaultDebitCardInfo.getCardId())){
            return;
        }
        CardV2SetCardReq cardSetReq = CardV2SetCardReq.builder()
                .bank(bank)
                .assetId(assetId)
                .cardId(cardId)
                .uid(uid)
                .build();
        log.info("借现金设置借款卡为默认还款卡,req is "+ JSON.toJSONString(cardSetReq));
        cardV2ManageService.setDefaultCard(cardSetReq);
    }

    /**
     * 真实账户类型-->业务类型
     * @param actualAccountTypes
     * @return
     */
    public List<String> toBizTypeList(List<String> actualAccountTypes){
        if(actualAccountTypes==null)
            return new ArrayList<>();
        Set<String> set=new HashSet<>();
        for(String actualAccountType:actualAccountTypes){
            set.add(calcBizType(actualAccountType));
        }

        return new ArrayList<>(set);
    }

    /**
     * 根据资产账户计算对应的业务类型
     *
     * @param actualAccType
     * @return BALANCE_TRANSFER || CASH
     */
    public String calcBizType(String actualAccType) {
        if (PayBusinessTypeEnum.TRAFFIC_TRANSFER.name().equals(actualAccType))
            return BusinessTypeEnum.BALANCE_TRANSFER.name();
        if (PayBusinessTypeEnum.TT_CASH.name().equals(actualAccType))
            return BusinessTypeEnum.CASH.name();
        return BizTypeCode.valueOf(actualAccType).name();
    }
}
