package cn.caijiajia.lendengine.bo;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import lombok.Data;

/**
 * @author liMingLiang
 */
@Data
public class TnqBillInfo {

    /**
     * 客户编号
     */
    private String uid;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 客户借款号
     */
    private String cusOrderNo;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 子产品代码
     */
    private String productSubCd;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 借款卡ID
     */
    private String lendCardId;

    /**
     * 订单状态「与防腐层转换方式略微不同，主要在于对借款失败状态的处理」
     * 参考 {@link StageOrderStatus}
     */
    private String lendStatus;

    /**
     * 过程标类型
     */
    private String processTagType;
}
