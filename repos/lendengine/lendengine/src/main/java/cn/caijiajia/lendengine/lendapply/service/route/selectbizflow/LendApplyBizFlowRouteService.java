package cn.caijiajia.lendengine.lendapply.service.route.selectbizflow;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.product.constants.ProductGroupTypeEnum;
import cn.caijiajia.lendengine.lendapply.service.product.util.ProductCdUtils;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyBizFlowRouteService {

    @Autowired
    private ProductConfigProvider productConfigProvider;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    /**
     * 业务流程选择
     */
    public BfLendApplyFlowEntranceEnum select(BizTypeCode bizType, String bank) {
        if (bizType == BizTypeCode.FLASH_PAY || bizType == BizTypeCode.ECOM_PAY || bizType == BizTypeCode.FLASH_PAY_EMPLOYEE) {
            return BfLendApplyFlowEntranceEnum.DCP;
        }
//        if (bizType == BizTypeCode.API_ASSET) {
//            return BfLendApplyFlowEntranceEnum.ASSET_ACCESS;
//        }
        return calcBfLendApplyEntranceByOrderType(bank);
    }

    /**
     * 业务流程选择「暂时弃用」
     *
     * @return 选择结果，如果结果为 {@link Optional#empty()} 表示走老流程
     * @deprecated 业务问题导致，入参无法传入 {productCd}, 暂时使用方法 {@link #select(BizTypeCode, String)} 代替
     */
    @Deprecated
    private BfLendApplyFlowEntranceEnum select(String productCd, String bank) {
        LELog.warn(log, null, () -> "不应走入该业务流程select+productCd+bank");
        ValueExtend<ProductGroupTypeEnum> productGroupType = productConfigProvider.pfProductByProductCd(productCd).map(ProductCdUtils::productGroupType)
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_CONFIG_NOT_FOUND, productCd));
        ProductGroupTypeEnum productGroupTypeEnum = productGroupType.fetchVal()
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.PRODUCT_CONFIG_NOT_FOUND, productGroupType.getRealVal()));

        if (productGroupTypeEnum == ProductGroupTypeEnum.Z) {
            return BfLendApplyFlowEntranceEnum.DCP;
        }
        if (productGroupTypeEnum == ProductGroupTypeEnum.D) {
            return calcBfLendApplyEntranceByOrderType(bank);
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_TYPE_FLOW_NOT_SUPPORT, productGroupTypeEnum.getCaption());
    }

    /**
     * 已知是订单值的前提下，根据资方映射业务流程选择入口
     */
    private BfLendApplyFlowEntranceEnum calcBfLendApplyEntranceByOrderType(String bank) {
        Args.notBlank(bank, "bank");
        UserAccTypeCode userAccTypeCode = facadeFundConfigClient.userAccTypeCode(bank);
        return calcBfLendApplyEntrance(userAccTypeCode);
    }

    /**
     * 根据资产类型映射业务流程选择入口
     */
    private BfLendApplyFlowEntranceEnum calcBfLendApplyEntrance(UserAccTypeCode userAccTypeCode) {
        if (userAccTypeCode == UserAccTypeCode.HEAVY_ASSET) {
            return BfLendApplyFlowEntranceEnum.HEAVY_ASSET;
        }

        if (userAccTypeCode == UserAccTypeCode.LIGHT_ASSET) {
            return BfLendApplyFlowEntranceEnum.LIGHT_ASSET;
        }

        throw ExceptionUtils.newClientException(ErrorRspCode.ASSET_TYPE_PARSE_ERROR, userAccTypeCode);
    }
}
