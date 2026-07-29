package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.sunline.feignclient.ProductClient;
import cn.sunline.feignclient.model.tnq.TNQProductReqFeign;
import cn.sunline.feignclient.model.tnq.TNQProductRespFeign;
import cn.sunline.feignclient.model.tnq.TNQProductRespSubProductFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 交易满减券金额期数限制
 *
 * @author sjh
 * @date 2021/7/20 11:28 AM
 */
@Service
@Slf4j
public class TradeFullMinusStageAmountImpl implements CouponUseLimitCheck {
    @Resource
    private ProductClient productClient;

    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        Integer integer;
        if (couponFilterReq.getTransStage() == 1) {
            return true;
        }

        try {
            integer = queryProductFactory(couponFilterReq.getTransStage());
        } catch (Exception e) {
            log.warn("查询产品工厂报错,Exception:{}", e);
            return false;
        }

        if (integer == null) {
            return false;
        }

        return couponFilterReq.getTransAmount() - couponInfoBo.getValue() > integer;
    }


    /**
     * 查询产品工厂配置
     *
     * @param stage
     * @return
     */
    private Integer queryProductFactory(Integer stage) {

        TNQProductReqFeign productReq = new TNQProductReqFeign();
        productReq.setRange("S");
        productReq.setProductCd("ECOM_PAY");
        productReq.setLoanTerm(stage);
        TNQProductRespFeign productResp = queryProductInfo(productReq);

        if (productResp != null && productResp.getProductSubList() != null) {
            List<TNQProductRespSubProductFeign> productSubList = productResp.getProductSubList();
            TNQProductRespSubProductFeign tnqProductRespSubProductFeign = productSubList.get(0);
            return tnqProductRespSubProductFeign.getMinAmt();
        }

        return null;
    }

    /**
     * 产品工厂
     *
     * @param req
     * @return
     */
    private TNQProductRespFeign queryProductInfo(TNQProductReqFeign req) {
        try {
            return productClient.tnqProduct(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tnqProduct HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/tnqProduct Exception by req %s", req.toString()), ex);
        }
        return null;
    }
}
