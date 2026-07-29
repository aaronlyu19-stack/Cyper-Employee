package cn.caijiajia.payment.domain.bo.merchpay;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CmbcMergePayJobInput {

    /**
     * 收款账号
     */
    @NotBlank(message = "收款账号非空")
    private String accountNo;

    /**
     * 出款备注
     */
    @NotBlank(message = "出款备注非空")
    private String remark;

    /**
     * 合并出款规则，以下条件满足一个就会触发合并  ---- begin
     */
    /**
     * 合并规则：配置0-n分钟的，0表示不对交易进行合并，n表示对n分钟之内的交易需要进行合并一笔出款
     */
    @Min(value = 0, message = "交易数量不能小于1")
    private Integer timeIntervalLimitMinute = 0;

    /**
     * 合并规则：单笔出款笔数限制
     */
    @Min(value = 1, message = "交易数量不能小于1")
    private Integer numLimit = 500;

    /**
     * 合并规则：单笔出款金额限制
     */
    private Long amountLimit;

    /**
     * 合并出款规则，以下条件满足一个就会触发合并  ---- end
     */

    public static CmbcMergePayJobInput string2This(String jsonString) {
        CmbcMergePayJobInput cmbcMergePayJobInput = JSON.parseObject(jsonString, CmbcMergePayJobInput.class);
        return cmbcMergePayJobInput;
    }

}
