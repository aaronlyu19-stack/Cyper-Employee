package cn.caijiajia.fundcore.service.fundcore.credit.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.credit.CustomerLevelBo;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CustomerExtendInfo;
import cn.caijiajia.fundcore.enums.CustomerLevelEnum;
import cn.caijiajia.fundcore.service.customerinfo.CustomerExtendInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.ICustomerLevelService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainCustomerLevelService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 度小满客户等级实现
 *
 * @author liuchenglong
 * @date 2021/09/16 上午10:18
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SupportBank(value = BankEnum.DUXIAOMAN)
public class DuXiaoManCustomerLevelServiceImpl implements ICustomerLevelService {

    private final ObtainCustomerLevelService obtainCustomerLevelService;
    private final CustomerExtendInfoService customerExtendInfoService;

    @Autowired
    private Configs configs;

    private static final String ERROR_FORMAT = "输入项获取异常，降级为:%s";
    private static final String PREMIUM_CATEGORY_FORMAT = "优质客群输入项为:%s，映射为:%s";
    private static final String NO_PREMIUM_CATEGORY_FORMAT = "非优质客群，映射为：%s";

    //优质导流用户客群类别
    private static List customerPremiumCategoryList = Lists.newArrayList("0", "1","2");


    /**
     * 获取用户等级
     * <p>
     * 调用输入项 r_auditcore_r_homePageAssetType 来判断。
     * <p>
     * 如果结果为M, 则为还呗授信户
     * <p>
     * 若结果为L, 则为还呗拒量户。
     * <p>
     * 若输入项报错或获取超时，则降级（输出L）同时记录该异常情况
     * <p>
     * 第一次撞库时风险给到的客群的输入项，资金组需要把该客户第一次撞库的客群的区分落表；之后该客户客群就不做变化，以第一次为准；推给合作方。
     *
     * @param customerLevelBo 查询信息请求参数
     * @return 客户等级
     */
    @Override
    public CustomerLevelDto getCustomerLevel(CustomerLevelBo customerLevelBo) {
        String uid = customerLevelBo.getUid();
        String bank = customerLevelBo.getBank();
        CustomerLevelDto result = CustomerLevelDto.build().setUid(uid).setBank(bank);
        CustomerExtendInfo customerExtendInfo = customerExtendInfoService.getLastRecord(uid, bank);
        if (Objects.nonNull(customerExtendInfo) && StringUtils.isNotBlank(customerExtendInfo.getCustomerLevel())) {
            return result.setCustomerLevel(customerExtendInfo.getCustomerLevel());
        }
        try {
            //优质导流客群
            String customerPremium = transCustomerLevel(uid,bank);
            if(StringUtils.isNotBlank(customerPremium) && customerPremiumCategoryList.contains(customerPremium)){
                log.info("uid:{}，优质客群输入项为{}，映射为:{}",uid ,customerPremium ,CustomerLevelEnum.M.name());
                return result.setCustomerLevel(CustomerLevelEnum.M.name())
                        .setCustomerLevelDesc(String.format(PREMIUM_CATEGORY_FORMAT,customerPremium, CustomerLevelEnum.M.name()));
            }else{
                log.info("uid:{},非优质客群，映射为:{}", uid, CustomerLevelEnum.L.name());
                return result.setCustomerLevel(CustomerLevelEnum.L.name())
                        .setCustomerLevelDesc(String.format(NO_PREMIUM_CATEGORY_FORMAT, CustomerLevelEnum.L.name()));
            }

        } catch (Exception ex) {
            log.warn("查询客户等级异常，请求参数:{}", JSON.toJSONString(customerLevelBo), ex);
            return result.setCustomerLevel(CustomerLevelEnum.L.name())
                    .setCustomerLevelDesc(String.format(ERROR_FORMAT, CustomerLevelEnum.L.name()));
        }
    }

    @Override
    public void saveCustomerLevel(CustomerLevelDto customerLevelSaveBo) {
        log.info("DuXiaoManCustomerLevelServiceImpl saveCustomerLevel start, 入参:{}", JSON.toJSONString(customerLevelSaveBo));
        if (StringUtils.isBlank(customerLevelSaveBo.getUid())
                || StringUtils.isBlank(customerLevelSaveBo.getBank())) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
        if (StringUtils.isBlank(customerLevelSaveBo.getCustomerLevel())
                && StringUtils.isBlank(customerLevelSaveBo.getCustomerLevelDesc())) {
            return;
        }
        CustomerExtendInfo extendInfo =
                customerExtendInfoService.getLastRecord(customerLevelSaveBo.getUid(), customerLevelSaveBo.getBank());
        log.info("DuXiaoManCustomerLevelServiceImpl saveCustomerLevel, extendInfo:{}", JSON.toJSONString(extendInfo));
        // 若客户等级存在，不重新保存
        if (Objects.nonNull(extendInfo) && StringUtils.isNotBlank(extendInfo.getCustomerLevel())) {
            return;
        }
        if (extendInfo != null) {
            customerLevelSaveBo.setCustomerExtendInfoId(extendInfo.getId());
        }
        customerExtendInfoService.saveCustomerLevelByUidBank(customerLevelSaveBo);
    }

    /**
     * 优质导流用户客群类别
     *
     * @param uid 用户id
     * @return 优质导流用户客群类别
     */
    private String transCustomerLevel(String uid,String bank){
        if(!getPremiumCutomersFundSwitch(bank)){
            return null;
        }
        String cusDivertedCategory = obtainCustomerLevelService.getCustomerDivertedCategory(uid);
        return cusDivertedCategory;
    }

    /**
     * 获取优质客群配置开关
     *
     * @param bank
     * @return
     */
    private boolean getPremiumCutomersFundSwitch(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("premiumCutomersFundSwitch"))
                .orElse(new ArrayList<>());
        return configBankList.contains(bank);
    }
}
