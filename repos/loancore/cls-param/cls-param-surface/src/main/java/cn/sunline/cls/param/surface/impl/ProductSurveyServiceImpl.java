package cn.sunline.cls.param.surface.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.*;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IProductSurveySurface;
import cn.sunline.cls.param.surface.api.protocol.item.ProductVO;

@Service
public class ProductSurveyServiceImpl implements IProductSurveySurface {

    @Autowired
    private ParameterFacility parameterFacility;

    @Override
    public List<ProductVO> getProducts() {
        // 获取所有的产品组
        List<ProductGroup> groups = parameterFacility.retrieveParameterObjectList(ProductGroup.class);
        List<ProductVO> groupList = new ArrayList<>();
        for (ProductGroup group : groups) {
            List<ProductVO> productList = new ArrayList<>();
            ProductVO groupTv = new ProductVO();
            groupTv.setName(group.productGroupName);
            groupTv.setId(group.productGroupCd);
            groupTv.setApprovalStatus(group.getApprovalStatus());
            groupTv.setLevel(1);
            if (group.productMap != null) {
                for (String productKey : group.productMap.keySet()) {
                    Product product = parameterFacility.retrieveParameterObject(productKey, Product.class);
                    if (product != null) {
                        ProductVO productTv = new ProductVO();
                        List<ProductVO> productSubList = new ArrayList<>();
                        productTv.setId(product.productCd);
                        productTv.setName(product.productName);
                        productTv.setParentID(groupTv.getId());
                        productTv.setLevel(2);
                        productTv.setApprovalStatus(product.getApprovalStatus());
                        productTv.setStatus(product.productStatus);
                        Map<String, ProductSub> productSubMap = parameterFacility.startWithRetrieveParameter(product.productCd + "|", ProductSub.class);
                        if (productSubMap != null) {
                            for (ProductSub productSub : productSubMap.values()) {
                                ProductVO productSubTv = new ProductVO();
                                productSubTv.setParentID(productTv.getId());
                                productSubTv.setName(productSub.productSubName);
                                productSubTv.setId(productSub.productSubCd);
                                productSubTv.setApprovalStatus(productSub.getApprovalStatus());
                                productSubTv.setLevel(3);
                                productSubTv.setStatus(productSub.status);
                                productSubList.add(productSubTv);
                            }
                            groupList.addAll(productSubList);
                        }
                        productList.add(productTv);
                    }
                }
                groupList.addAll(productList);
            }
            groupList.add(groupTv);

        }
        return groupList;
    }





    @Override
    public ProductGroup loadGroupInfo(String id) {
        return parameterFacility.retrieveParameterObject(id, ProductGroup.class);
    }

    @Override
    public Product loadProductInfo(String id) {
        Product product = parameterFacility.retrieveParameterObject(id, Product.class);

//        if (StringUtils.isNotBlank(product.fundsPlanCd)) {
//            FundPlan fp = parameterFacility.retrieveParameterObject(product.fundsPlanCd, FundPlan.class);
//            if (fp != null) {
//                product.fundsPlanCd = fp.fundPlanCd + "|" + fp.fundPlanName;
//            } else {
//                //防止数据错误有资金计划code而查不到该资金计划
//                product.fundsPlanCd = "";
//            }
//        }
        if (StringUtils.isNotBlank(product.guaranteePartnerCd)) {
        	GuaranteePartner gtp = parameterFacility.retrieveParameterObject(product.guaranteePartnerCd, GuaranteePartner.class);
          if (gtp != null) {
              product.guaranteePartnerCd = gtp.guarPartnerCd + "|" + gtp.guarPartnerName;
          } else {
              product.guaranteePartnerCd = "";
          }
        }
        if (StringUtils.isNotBlank(product.merchantPlanCd)) {
        	MerchantPlan mp = parameterFacility.retrieveParameterObject(product.merchantPlanCd, MerchantPlan.class);
          if (mp != null) {
              product.merchantPlanCd = mp.merchantPlanCd + "|" + mp.merchantPlanName;
          } else {
              product.merchantPlanCd = "";
          }
        }
        if (StringUtils.isNotBlank(product.agentPartnerCd)) {
        	AgentPartner ap = parameterFacility.retrieveParameterObject(product.agentPartnerCd, AgentPartner.class);
          if (ap != null) {
              product.agentPartnerCd = ap.agentPartnerCd + "|" + ap.agentPartnerName;
          } else {
              product.agentPartnerCd = "";
          }
        }
        return product;
    }

    /**
     * 子产品信息
     *
     * @param productSubCd
     * @return
     */
    @Override
    public ProductSub loadProductSubInfo(String productSubCd) {
        ProductSub productSub = parameterFacility.retrieveParameterObject(productSubCd, ProductSub.class);
        OmnibusFee omnibusFee = parameterFacility.retrieveParameterObject(productSubCd, OmnibusFee.class);

        if(omnibusFee != null) {
            List<OmnibusFeeDetails> list = omnibusFee.getOmnibusFeeDetailsList();
            if(list.size()!=0) {
                Date dateFX = new Date(0);
                Date dateZH = new Date(0);
                Date dateGFD = new Date(0);
                Date dateADV = new Date(0);
                for (OmnibusFeeDetails omnibusFeeDetails : list) {
                    if(OmnibusFeeType.FX.equals(omnibusFeeDetails.getOmnibusFeeType())) {
                        if(dateFX.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
                            dateFX = omnibusFeeDetails.getStartDate();
                            productSub.setfXcostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
                            productSub.setPenaltyRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate());
                            productSub.setfXpenaltyRateStartDate(omnibusFeeDetails.getStartDate() == null ? null : omnibusFeeDetails.getStartDate());
                        }
                    }
                    if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ZH)) {
                        if(dateZH.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
                            dateZH = omnibusFeeDetails.getStartDate();
                            productSub.setzHupperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
                            productSub.setInterestRate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate());
                            productSub.setzHrateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
                            productSub.setzHinterestRateStartDate(omnibusFeeDetails.getStartDate() == null ? null : omnibusFeeDetails.getStartDate());
                        }
                    }
                    if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.GFD)) {
                        if(omnibusFeeDetails.getStartDate() != null ? dateGFD.getTime()<omnibusFeeDetails.getStartDate().getTime() : false) {
                            dateGFD = omnibusFeeDetails.getStartDate();
                            productSub.setGuaranteeFeeDef_upperLimitOfRate(omnibusFeeDetails.getUpperLimitOfRate() == null ? null : omnibusFeeDetails.getUpperLimitOfRate().toString());
                            productSub.setGuaranteeFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate());
                            productSub.setRateCalculationStandard(omnibusFeeDetails.getRateCalculationStandard() == null ? null : omnibusFeeDetails.getRateCalculationStandard().toString());
                            productSub.setGuaranteeFeeDef_startDate(omnibusFeeDetails.getStartDate() == null ? null : omnibusFeeDetails.getStartDate());
                        }
                    }
                    if(omnibusFeeDetails.getOmnibusFeeType().equals(OmnibusFeeType.ADV)) {
                        if(dateADV.getTime()<omnibusFeeDetails.getStartDate().getTime()) {
                            dateADV = omnibusFeeDetails.getStartDate();
                            productSub.setRateCalculationType(omnibusFeeDetails.getSettlementCalculationMethod() == null ? null : omnibusFeeDetails.getSettlementCalculationMethod().toString());
                            productSub.setAdvSettleFeeDef_costBaffleType(omnibusFeeDetails.getCostBaffleType() == null ? null : omnibusFeeDetails.getCostBaffleType().toString());
                            productSub.setAdvSettleFeeDef_CostBaffleLimit(omnibusFeeDetails.getCostBaffleLimit() == null ? null : omnibusFeeDetails.getCostBaffleLimit().toString());
                            productSub.setAdvSettleFeeDef_rate(omnibusFeeDetails.getServiceFeeRate() == null ? null : omnibusFeeDetails.getServiceFeeRate());
                            productSub.setAdvSettleFeeDef_refund(omnibusFeeDetails.getOverchargeRefund() == null ? null : omnibusFeeDetails.getOverchargeRefund().toString());
                            productSub.setLowestRefund(omnibusFeeDetails.getMinRefundAmount() == null ? null : omnibusFeeDetails.getMinRefundAmount().toString());
                            productSub.setAdvSettleFeeDef_startDate(omnibusFeeDetails.getStartDate() == null ? null : omnibusFeeDetails.getStartDate());
                        }
                    }
                }

            }
        }
        return productSub;
    }
}
