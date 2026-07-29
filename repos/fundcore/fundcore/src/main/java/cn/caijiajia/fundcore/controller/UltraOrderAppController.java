package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.req.UltraOrderRebuildReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderRebuildResp;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.ultra.impl.UltraOrderFixService;
import cn.caijiajia.fundcore.util.AnnotationValidateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 超放订单修复Controller
 *
 * @Author wangjingyuan
 * @Date 2020-03-06 15:08
 * @Version 1.0
 **/
@Slf4j
@RestController
public class UltraOrderAppController {

    @Autowired
    private UltraOrderFixService ultraOrderFixService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 订单状态修复
     *
     * @param req
     * @return
     */
    @PostMapping("/ultraOrder/resetStatus")
    public UltraOrderResetStatusResp ultraOrderResetStatus(@RequestBody UltraOrderResetStatusReq req) {
        // 验证请求报文参数的准确性

        // 查询订单状态
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(req.getStageOrderNo());
        if (order == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "未查询到该订单");
        }
        FundsPartner fundsPartner = fundConfigService.getFundsPartner(order.getFund(), order.getAssetId());

        UltraOrderResetStatusResp resp;
        try {
            AnnotationValidateUtils.validate(req);
            resp = ultraOrderFixService.resetStatus(req, fundsPartner, order);
        } catch (CjjClientException e) {
            resp = UltraOrderResetStatusResp.builder()
                    .status(StatusEnum.FAIL.name())
                    .retCode(e.getCode() + "")
                    .retMsg(e.getMessage())
                    .bizSerial(req == null ? "" : req.getBizSerial()).build();
        }

        if (Objects.equals("lightAsset", fundsPartner.getAssetsAttribute()) && resp != null && Objects.equals(StatusEnum.FAIL.name(), resp.getStatus())) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "轻资产状态修复异常");

        }

        return resp;
    }


    /**
     * 订单重建
     *
     * @param req
     * @return
     */
    @PostMapping("/ultraOrder/rebuild")
    public UltraOrderRebuildResp ultraOrderRebuild(@RequestBody UltraOrderRebuildReq req) {
        // 验证请求报文参数的准确性
        try {
            AnnotationValidateUtils.validate(req);
        } catch (CjjClientException e) {
            return UltraOrderRebuildResp.builder()
                    .status(StatusEnum.FAIL.name())
                    .retCode(e.getCode() + "")
                    .retMsg(e.getMessage())
                    .build();
        }
        return ultraOrderFixService.rebuildOrder(req);
    }

}
