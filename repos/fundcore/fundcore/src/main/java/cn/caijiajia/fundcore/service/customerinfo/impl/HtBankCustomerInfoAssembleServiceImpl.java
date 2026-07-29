package cn.caijiajia.fundcore.service.customerinfo.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoAssembleService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 华通银行客户信息同步
 *
 * @author huchen
 * @date 2024/10/22
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SupportBank(value = BankEnum.HTBANK)
public class HtBankCustomerInfoAssembleServiceImpl implements CustomerInfoAssembleService {
    /**
     * 组装param
     *
     * @param customerInfo 客户信息
     * @return {@link String }
     */
    @Override
    public String assembleParam(CustomerInfoUpdateBo customerInfo) {
        log.info("HtBankCustomerInfoAssembleServiceImpl assembleParam start param:{}",
                JSON.toJSONString(customerInfo));
        String gatewayReqString = JSON.toJSONString(customerInfo);
        log.info("HtBankCustomerInfoAssembleServiceImpl assembleParam 调用网关参数gatewayReq:{}", gatewayReqString);
        return gatewayReqString;
    }

    /**
     * 需要通知
     *
     * @param customerInfo 客户信息
     * @return boolean
     */
    @Override
    public boolean needNotify(CustomerInfoUpdateBo customerInfo) {
        // 判读九要素是否存在，有一个存在，则需要通知，反之则不通知
        return StringUtils.isNotBlank(customerInfo.getName())
                || StringUtils.isNotBlank(customerInfo.getIdentificationType())
                || StringUtils.isNotBlank(customerInfo.getIdentificationNo())
                || StringUtils.isNotBlank(customerInfo.getMobile())
                || StringUtils.isNotBlank(customerInfo.getIdentAddress())
                || StringUtils.isNotBlank(customerInfo.getAddress())
                || StringUtils.isNotBlank(customerInfo.getSex())
                || StringUtils.isNotBlank(customerInfo.getCardValidDate())
                || StringUtils.isNotBlank(customerInfo.getCardValidDateEnd())
                || StringUtils.isNotBlank(customerInfo.getNationality())
                || StringUtils.isNotBlank(customerInfo.getOccupationDesc())
                || StringUtils.isNotBlank(customerInfo.getMarriage())
                || customerInfo.getAcademic() != null
                || StringUtils.isNotBlank(customerInfo.getCompanyName())
                || StringUtils.isNotBlank(customerInfo.getIssueGroup());
    }
}
