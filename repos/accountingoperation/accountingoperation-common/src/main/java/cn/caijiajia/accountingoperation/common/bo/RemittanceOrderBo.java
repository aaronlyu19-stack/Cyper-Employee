package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Name: RepayReverseConfig<br>
 * Date: 2018/5/18<br>
 * Time: 下午4:27<br>
 *
 * @author yaocheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemittanceOrderBo extends RemittanceOrderInfoAbs {
    /**
     * 表记录的行唯一标识
     */
    private String serial;

    /**
     * 异常提示信息
     */
    private List<String> errorMessages;

    /**
     * 批量退汇Excel中的金额联合身份证号一起使用（订单本金）
     */
    private Integer excelAmount;

    /**
     * 订单创建时间
     */
    private Date createtAt;

    /**
     * 退汇处理方式
     */
    private String dealWithType;

    /**
     * 已冲销的金额
     */
    private Integer reversedAmount = 0;

    /**
     * 资方结算金额
     */
    private Integer dockingRealAmount;

    /**
     * 资方是否支持退汇flag
     */
    private Boolean supportRemittanceFlag = true;
}
