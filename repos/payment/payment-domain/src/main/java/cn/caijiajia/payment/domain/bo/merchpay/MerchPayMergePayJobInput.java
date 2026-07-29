package cn.caijiajia.payment.domain.bo.merchpay;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayMergePayJobInput {

    /**
     * 场景码
     */
    @NotBlank(message = "场景码：bizCode")
    private String bizCode;

    public static MerchPayMergePayJobInput string2This(String jsonString) {
        MerchPayMergePayJobInput cmbcMergePayJobInput = JSON.parseObject(jsonString, MerchPayMergePayJobInput.class);
        return cmbcMergePayJobInput;
    }

}
