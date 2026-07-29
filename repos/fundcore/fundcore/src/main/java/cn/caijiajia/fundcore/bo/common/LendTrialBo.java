package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 试算请求
 *
 * @Author wangjingyuan
 * @Date 2019-07-21 10:08
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTrialBo {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 请求号
     */
    private String requestNo;

    /**
     * 试算日期
     */
    private Date trialDate;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 身份证号
     */
    private String idCardNo;

    /**
     * 贷款金额
     */
    private Integer loanAmount;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 利率
     */
    private BigDecimal annualRate;

    /**
     * 取数
     */
    private JSONObject data;

    /**
     * 放款资方
     */
    private String assetId;

    /**
     * 试算请求参数
     */
    private StageOrderTrialReq trialReq;

    /**
     * 资方账号  用来存放资方openId
     */
    private String bankAccountNo;
}
