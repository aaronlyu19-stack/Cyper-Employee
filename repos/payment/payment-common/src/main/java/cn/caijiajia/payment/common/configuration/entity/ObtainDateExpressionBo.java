package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.FetchEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ObtainDateExpressionBo {

    private String inputKey;
    private String  outputKey;
    private FetchEnum fetchEnum;
    private Boolean exist;

    public boolean isEl(){
        return inputKey.startsWith("@")||inputKey.startsWith("#");
    }

}
