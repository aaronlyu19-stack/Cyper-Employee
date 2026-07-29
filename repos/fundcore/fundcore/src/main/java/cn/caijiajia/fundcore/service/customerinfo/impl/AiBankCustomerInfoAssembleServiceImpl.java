package cn.caijiajia.fundcore.service.customerinfo.impl;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoAssembleService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REQ_PARAM_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REQ_PARAM_ERROR_MSG;

/**
 * 百信客户信息更新组装
 *
 * @author liuchenglong
 * @date 2021/07/30/11:39 上午
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SupportBank(value = BankEnum.AIBANK)
public class AiBankCustomerInfoAssembleServiceImpl implements CustomerInfoAssembleService {

    private final StageOrderService stageOrderService;

    private final CreditInfoService creditInfoService;

    private static final String SUCCESS = "SUCCESS";

    @Override
    public boolean needNotify(CustomerInfoUpdateBo customerInfo) {
        // 判读九要素是否存在，有一个存在，则需要通知，反之则不通知
        boolean existUpdateInfo = StringUtils.isNotBlank(customerInfo.getName())
                || StringUtils.isNotBlank(customerInfo.getIdentificationType())
                || StringUtils.isNotBlank(customerInfo.getIdentificationNo())
                || StringUtils.isNotBlank(customerInfo.getMobile())
                || StringUtils.isNotBlank(customerInfo.getAddress())
                || StringUtils.isNotBlank(customerInfo.getSex())
                || StringUtils.isNotBlank(customerInfo.getCardValidDate())
                || StringUtils.isNotBlank(customerInfo.getCardValidDateEnd())
                || StringUtils.isNotBlank(customerInfo.getNationality())
                || StringUtils.isNotBlank(customerInfo.getOccupationDesc());
        if (!existUpdateInfo) {
            return false;
        }
        if (StringUtils.isNotBlank(getCreditApplyNoFromStageOrder(customerInfo.getUid()))) {
            // 从最新放款成功的订单获取授信申请号，成功则直接返回需要更新，不成功再取授信表的数据
            return true;
        }
        // 获取用户授信申请信息
        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(customerInfo.getUid());
        return Objects.nonNull(creditInfo) && Objects.equals(SUCCESS, creditInfo.getCreditStatus());
    }

    @Override
    public String assembleParam(CustomerInfoUpdateBo customerInfo) {
        log.info("AiBankCustomerInfoAssembleServiceImpl assembleParam start param:{}", JSON.toJSONString(customerInfo));
        customerInfo.setCreditApplyNo(getCreditApplyNo(customerInfo.getUid()));
        String gatewayReqString = JSON.toJSONString(customerInfo);
        log.info("AiBankCustomerInfoAssembleServiceImpl assembleParam 调用网关参数gatewayReq:{}", gatewayReqString);
        return gatewayReqString;
    }

    private String getCreditApplyNo(String uid) {
        String creditApplyNo = getCreditApplyNoFromStageOrder(uid);
       if (StringUtils.isNotBlank(creditApplyNo)) {
           return creditApplyNo;
       }
        // 获取用户授信申请号
        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(uid);
        if (Objects.isNull(creditInfo)) {
            log.info("AiBankCustomerInfoAssembleServiceImpl getCreditApplyNo 查询用户授信信息纪录为空，uid:{}", uid);
            throw new CjjClientException(REQ_PARAM_ERROR_CODE, REQ_PARAM_ERROR_MSG);
        }
        if (StringUtils.isBlank(creditInfo.getRsv1())) {
            log.info("AiBankCustomerInfoAssembleServiceImpl getCreditApplyNo 获取用户授信申请号为空，uid:{}", uid);
            throw new CjjClientException(REQ_PARAM_ERROR_CODE, REQ_PARAM_ERROR_MSG);
        }
        return creditInfo.getRsv1();
    }

    /**
     * 从订单表获取最新一条放款成功的订单，并返回对应的授信申请号
     * @author bazhandao
     * @date 2023-01-24
     * @param uid
     * @return
     */
    private String getCreditApplyNoFromStageOrder(String uid) {
        // 查询最新一条放款成功的记录，如果存在并且respInfo不为空，偿试从respInfo获取最新的授信申请号，如果不存在则继续查询授信表获取授信申请号
        try {
            StageOrder stageOrder = stageOrderService.getSuccessStageOrderByUidLimitByIdDesc(uid);
            if (stageOrder != null && StringUtils.isNotBlank(stageOrder.getRespInfo())) {
                JSONObject respInfo = JSONObject.parseObject(stageOrder.getRespInfo());
                if (StringUtils.isNotBlank(respInfo.getString("creditApplyNo"))) {
                    log.info("百信银行客户信息更新,从stageOrder获取授信申请号：stageOrderNo={},creditApplyNo={}", stageOrder.getStageOrderNo(), respInfo.getString("creditApplyNo"));
                    return respInfo.getString("creditApplyNo");
                }
            }
        } catch (Exception e) {
            log.error("百信银行客户信息更信,从最新订单中获取授信申请号出错,uid={}", uid, e);
        }
        return null;
    }

}
