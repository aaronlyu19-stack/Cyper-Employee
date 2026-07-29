package cn.caijiajia.fundcore.service.customerinfo.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoAssembleService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * 默认客户信息组装服务实现
 * 该类实现了客户信息组装服务，负责组装客户信息并判断是否需要通知。
 *
 * @author huchen
 */
@Service
@Slf4j
public class DefaultCustomerInfoAssembleServiceImpl implements CustomerInfoAssembleService {
    /**
     * 组装客户信息参数
     * <p>
     * 将客户信息对象转换为JSON字符串，并记录日志。
     * </p>
     *
     * @param customerInfo 客户信息更新对象
     * @return 组装后的参数字符串
     */
    @Override
    public String assembleParam(CustomerInfoUpdateBo customerInfo) {
        log.info("DefaultCustomerInfoAssembleServiceImpl assembleParam start param:{}",
                JSON.toJSONString(customerInfo));
        String gatewayReqString = JSON.toJSONString(customerInfo);
        log.info("DefaultCustomerInfoAssembleServiceImpl assembleParam 调用网关参数gatewayReq:{}", gatewayReqString);
        return gatewayReqString;
    }

    /**
     * 判断是否需要通知
     * <p>
     * 检查客户信息中的九要素是否至少有一项存在。
     * 如果存在，则需要通知；否则不需要通知。
     * </p>
     *
     * @param customerInfo 客户信息更新对象
     * @return 是否需要通知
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
                || StringUtils.isNotBlank(customerInfo.getAcademic())
                || StringUtils.isNotBlank(customerInfo.getCompanyName())
                || StringUtils.isNotBlank(customerInfo.getIssueGroup());
    }
}
