package cn.caijiajia.fundcore.bo.obtaindata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * spel取数参数BO
 *
 * @author 黄士民
 * @date 2025/11/21 11:01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObtainParamBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 银行卡
     */
    private String cardNo;

    /**
     *  银行
     */
    private String bank;

    /**
     * 资产ID
     */
    private String assetId;

    /**
     * 借出金额
     */
    private Integer lendAmount;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 授信额度分组
     */
    private String shareGroup;

    /**
     * 还款期次
     */
    private List<Integer> stageNoList;

    /**
     * 还款期次
     */
    private List<Integer> stageNos;

    /**
     * 业务流水号
     */
    private String bizSerial;
}
