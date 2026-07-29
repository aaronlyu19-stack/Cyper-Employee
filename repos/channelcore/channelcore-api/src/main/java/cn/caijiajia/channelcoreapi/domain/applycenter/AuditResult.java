package cn.caijiajia.channelcoreapi.domain.applycenter;

import cn.caijiajia.channelcoreapi.constants.applycenter.AssetType;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 进件审核业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
public class AuditResult {

    /**
     * 银行
     */
    private String bankCode;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 定价
     */
    private String price;
    /**
     * 额度
     */
    private String limit;
    /**
     * 资产类型
     */
    private AssetType assetType;
    /**
     * 审核状态
     */
    private CreditAuditStatus status;

}