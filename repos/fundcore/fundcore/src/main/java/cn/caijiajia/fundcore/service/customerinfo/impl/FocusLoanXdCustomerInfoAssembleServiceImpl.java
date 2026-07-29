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
 * 小贷客户信息变更实现
 *
 * @author huchen
 * @date 2025/01/02
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanXdCustomerInfoAssembleServiceImpl implements CustomerInfoAssembleService {
    @Override
    public String assembleParam(CustomerInfoUpdateBo customerInfo) {
        log.info("FocusLoanXdCustomerInfoAssembleServiceImpl assembleParam start param:{}",
                JSON.toJSONString(customerInfo));
        String gatewayReqString = JSON.toJSONString(customerInfo);
        log.info("FocusLoanXdCustomerInfoAssembleServiceImpl assembleParam 调用网关参数gatewayReq:{}", gatewayReqString);
        return gatewayReqString;
    }

    @Override
    public boolean needNotify(CustomerInfoUpdateBo customerInfo) {
        // 注销不会传用户信息，这边根据枚举做判断即可
        if ("CLOSE".equals(customerInfo.getEventType())) {
            return true;
        }

        return StringUtils.isNotBlank(customerInfo.getMobile())
                || StringUtils.isNotBlank(customerInfo.getApplyDetailAddress())
                || StringUtils.isNotBlank(customerInfo.getResidenceDetailAddress())
                || StringUtils.isNotBlank(customerInfo.getAddress())
                || StringUtils.isNotBlank(customerInfo.getOccupationDesc())
                || StringUtils.isNotBlank(customerInfo.getMarriage())
                || StringUtils.isNotBlank(customerInfo.getAcademic())
                || StringUtils.isNotBlank(customerInfo.getDegree());
    }
}
