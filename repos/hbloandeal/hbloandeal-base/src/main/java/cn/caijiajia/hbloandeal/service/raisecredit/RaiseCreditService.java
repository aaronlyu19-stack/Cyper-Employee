package cn.caijiajia.hbloandeal.service.raisecredit;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanBank;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.RaisecreditFeignClient;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.memoization.raisecredit.UserCreditLimitMemoizationService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.raisecredit.common.bo.LiftLimitBo;
import cn.caijiajia.raisecredit.common.bo.LightComponetInfo;
import cn.caijiajia.raisecredit.common.resp.LightAuditDetailResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Created by chencheng on 2018/1/23.
 */
@Service
@Slf4j
public class RaiseCreditService {

    private final static String CAN = "CAN";
    private final static String CANNOT = "CANNOT";
    private final static String canAddLimit = "_canAddLimit";
    private final static String AUDIT_ACCEPTED = "AUDIT_ACCEPTED";

    private static final TimeUnit TIME_UNIT = TimeUnit.DAYS;

    private static final int TIME_OUT = 10;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private RaisecreditFeignClient raisecreditFeignClient;

    @Autowired
    private UserCreditLimitMemoizationService userCreditLimitMemoizationService;

    @Autowired
    private Configs configs;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    /**
     * 查询用户是否可以提额
     * @param uid
     * @return
     */
    public boolean canAddLimit(String uid){
        return false;
    }

    public void setCanAddLimit(String uid,boolean addLimit){
        String value = addLimit?CAN:CANNOT;
        cacheService.set(uid+canAddLimit,value,TIME_OUT,TIME_UNIT);
    }


    private Boolean show(String status) {
        return AUDIT_ACCEPTED.equals(status);
    }

    /**
     * 获取用户大额贷「提钱花」申请及审核状态信息
     *
     * @param uid  uid
     * @param bank 大额贷产品列表
     */
    public LargeLoanChannelInfo getUserCreditLimitForLargeLoan(String uid, LargeLoanBank bank) {
        // 后续关闭灰度
        if (configs.getRaiseCreditUserCreditLimitSwitch() == 0) {
            LightAuditDetailResp resp = userCreditLimitMemoizationService.get(uid);
            if (resp == null) {
                return null;
            }
            if (!CollectionUtils.isEmpty(resp.getTtCashList())) {
                for (LightComponetInfo item : resp.getTtCashList()) {
                    if (StringUtils.equals(bank.getAssetId(), item.getChannel())) {
                        return LargeLoanChannelInfo.builder()
                                .accountType(BusinessTypeEnum.TT_CASH)
                                .bank(bank.getBank())
                                .assetId(bank.getAssetId())
                                .creditStatus(item.getCreditStatus()).build();
                    }
                }
            }
            if (!CollectionUtils.isEmpty(resp.getTrafficTransferList())) {
                for (LightComponetInfo item : resp.getTrafficTransferList()) {
                    if (StringUtils.equals(bank.getAssetId(), item.getChannel())) {
                        return LargeLoanChannelInfo.builder()
                                .accountType(BusinessTypeEnum.TRAFFIC_TRANSFER)
                                .bank(bank.getBank())
                                .assetId(bank.getAssetId())
                                .creditStatus(item.getCreditStatus()).build();
                    }
                }
            }
        }else {
            return getLimitRespsByCreditAccount(uid,bank);
        }
        return null;
    }

    /**
     * 接口调用改造 由raisecredit/getUserCreditLimit替换为riskaccountengine/listLimits
     * @param uid
     * @param bank
     * @return
     */
    private LargeLoanChannelInfo getLimitRespsByCreditAccount(String uid, LargeLoanBank bank){
        List<String> businessTypes = Lists.newArrayList(cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.TT_CASH$ZYCFC_WF.name());
        List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimits(uid, businessTypes, null);
        if (!CollectionUtils.isEmpty(getLimitResps)) {
            CreditInfoMsg creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder()
                    .uid(uid)
                    .channel(bank.getBank())
                    .assetId(bank.getAssetId())
                    .build());
            return LargeLoanChannelInfo.builder()
                    .accountType(BusinessTypeEnum.TT_CASH)
                    .bank(bank.getBank())
                    .assetId(bank.getAssetId())
                    .creditStatus(creditInfoMsg.getCreditStatus())
                    .build();
        }
        businessTypes.clear();
        businessTypes.add(cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.TRAFFIC_TRANSFER$ZYCFC_WF.name());
        List<GetLimitResp> getLimitResps1 = creditAccountFeignClient.listLimits(uid, businessTypes, null);
        if (!CollectionUtils.isEmpty(getLimitResps1)) {
            CreditInfoMsg creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder()
                    .uid(uid)
                    .channel(bank.getBank())
                    .assetId(bank.getAssetId())
                    .build());
            return LargeLoanChannelInfo.builder()
                    .accountType(BusinessTypeEnum.TRAFFIC_TRANSFER)
                    .bank(bank.getBank())
                    .assetId(bank.getAssetId())
                    .creditStatus(creditInfoMsg.getCreditStatus())
                    .build();
        }
        return null;
    }
}
