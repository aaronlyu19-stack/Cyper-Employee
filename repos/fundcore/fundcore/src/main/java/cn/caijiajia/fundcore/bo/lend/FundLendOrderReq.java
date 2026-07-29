package cn.caijiajia.fundcore.bo.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 创建资方放款订单的请求报文
 *
 * @author wangyue
 */
@Getter
@Setter
@Accessors(chain = true)
public class FundLendOrderReq {

    /**
     * 资金方的openId
     */
    private String bankAccountNo;

    /**
     * 渠道码，有资金方提供
     */
    private String agentId;

    /**
     * 上游系统发来的放款请求表单
     */
    private LendForm lendForm;

    /**
     * 借钱订单试算结果
     */
    private LendTrialResult lendTrialResult;

    /**
     * 用户绑定银行卡编号
     */
    private Integer cardIndex;

    /**
     * 请求url，注意不能是后端服务器ip，否则触发风控拦截  必填
     */
    private String ipAddress;

    /**
     * 发起请求的客户端环境  必填
     */
    private String equipmentName;

    /**
     * 请求页面地址
     */
    private String httpRef;

    /**
     * 机器码，android或IDFV   必填
     */
    private String macCode;

    /**
     * 当前客户端版本
     */
    private String appVersion;

    /**
     * 风控数据
     */
    private String securityParam;

    /**
     * 魔方取数
     */
    private JSONObject data;

}
