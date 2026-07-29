package cn.caijiajia.channelcore.entity.webvo.defaults.contract;

import cn.caijiajia.channelcore.constants.contract.ContractEquityModel;
import cn.caijiajia.channelcore.constants.contract.ContractJointModel;
import cn.caijiajia.channelcore.facade.Request;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * Created by xun.wang on 2021/4/12.
 */
@Data
public class ContractListReq implements Request {
	/** 渠道用户ID **/
    private String userId;
    /** 数禾用户ID **/
    private String uid;
    /** 合同接口url **/
    private String returnUrl;
    /** 订单号 **/
    private String orderNo;
    /** 合同所属的页面(1：补充信息页 2：审批结果页 3：绑卡页面 4：账单页面) **/
    @NotBlank(message = "contractPage不能为空")
    private String contractPage;
    /** 合同在页面内的顺序展示 **/
    private String contractPos;
    /** 用户选择的金额（单位：分） **/
    private String amount;
    /** 用户选择的期限 **/
    private String term;
    /** 期限单位 **/
    private String termUnit;
    /** 利率 **/
    private String rate;
    /** 贷款银行 **/
    private String bank;
    /** r_c **/
    private String fromApp;
    /** 渠道 **/
    private String channel;
    /** 协议ID(可用逗号分隔) **/
    private String id;

    private String contractType;

    private String groupKey;

    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 借款试算流水号
     */
    private String lendToken;

    /**
     * 权益模式
     */
    private String equityModel;

    /**
     * 联合贷模式
     */
    private String jointModel;
}
