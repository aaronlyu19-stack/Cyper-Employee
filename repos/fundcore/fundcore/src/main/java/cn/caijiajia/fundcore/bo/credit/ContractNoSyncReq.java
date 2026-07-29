package cn.caijiajia.fundcore.bo.credit;

import cn.caijiajia.fundcore.domain.StageOrder;
import com.alibaba.fastjson.JSONObject;
import lombok.*;

/**
 * 签约号同步字段
 *
 * @Author wangjingyuan
 * @Date 2020/11/26 4:20 下午
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractNoSyncReq {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 签约信息
     */
    private CreditContractInfo creditContractInfo;

    /**
     * 取数参数
     */
    private JSONObject dataJson;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 订单信息
     */
    private StageOrder stageOrder;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 借据号（秦农等资方传给银行侧的订单标识）
     */
    private String loanReceiptNo;

    /**
     * 资方 token
     */
    private String token;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 协议号同步时生成的申请号
     */
    private String syncContractNoApplyNo;

}
