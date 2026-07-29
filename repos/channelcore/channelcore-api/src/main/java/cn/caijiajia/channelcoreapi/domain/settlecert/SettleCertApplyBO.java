package cn.caijiajia.channelcoreapi.domain.settlecert;

import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertStatusEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 结算证明申请业务对象
 *
 * @author liuchenglong
 * @date 2025-09-01 15:33
 */
@Getter
@Setter
@Accessors(chain = true)
public class SettleCertApplyBO extends BaseBO {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 渠道进件流水号
     */
    private String channelCreditSerial;

    /**
     * 渠道用户id
     */
    private String cuid;

    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 申请流水号
     */
    @NotBlank(message = "申请流水号不能为空")
    private String applySerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 借款流水号
     */
    private String channelLendSerial;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资金方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 结清证明状态（ISSUING:开具中|ISSUED:已开具）
     */
    private SettleCertStatusEnum settleCertStatus;

    /**
     * 结清证明文件存储桶名
     */
    private String fileBucketName;

    /**
     * 结清证明文件存储路径
     */
    private String filePath;

    /**
     * 结清证明扩展信息
     */
    private SettleCertExtendInfoBO extendInfo;

}
