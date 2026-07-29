package cn.caijiajia.channelcoreapi.domain.contract;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 查询协议地址业务对象
 *
 * @author 黄士民
 * @date 2025/2/28 16:52
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractPageUrlBO extends BaseBO {

    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 协议页面
     */
    @NotNull(message = "协议页面不能为空")
    private ContractPageScene contractPage;

    /**
     * 渠道订单号，贷后页面必传
     */
    private String channelLoanId;

    /**
     * 协议页面标题
     */
    private String title;

    /**
     * 协议页面地址
     */
    private String contractPageUrl;

    /**
     * 业务类型
     */
    private ApiBusinessTypeEnum businessType;

    /**
     * 内部订单号
     */
    private String orderNo;

}
