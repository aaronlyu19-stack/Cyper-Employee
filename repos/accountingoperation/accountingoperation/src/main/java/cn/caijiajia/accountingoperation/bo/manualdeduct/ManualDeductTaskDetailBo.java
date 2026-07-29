package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import io.swagger.models.auth.In;
import lombok.*;

import java.util.List;

/**··
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/11 15:07
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ManualDeductTaskDetailBo {

    /**
     * 业务流水号
     */
    private String bizserial;

    /**
     * 扣款单号
     */
    private String deductNo;

    /**
     * 请求流水号
     */
    private String requestSerial;

    private String deductTag;
    /**
     * 交易类型
     */
    private TradeTypeEnum tradeType;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 扣款序号
     */
    private Integer sequence;

    /**
     * 扣款金额
     */
    private Integer deductAmount;

    /**
     * 状态
     */
    private ManualDeductTaskStatus status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 扣款详情
     */
    private String deductDetail;

    /**
     * 支持的卡策略
     */
    private List<String> supportCardStrategy;

    /**
     * 扣款使用的卡策略
     */
    private CardInfoOutResult.ManualDeductGroup currentDeductGroup;

    /**
     * 当前提交的扣款单号
     */
    private String currentSubmitDeductNo;


}
