package cn.caijiajia.fundcore.bo.obtaindata;

import cn.caijiajia.fundcore.enums.FetchEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;


@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ObtainDateExpressionBo {
    private String inputKey;
    private String  outputKey;
    private FetchEnum  fetchEnum=FetchEnum.OBTAIN;
    private Boolean exist;
    private Set<String> checkList;
    private Set<String> preCheck;

    public boolean isEl(){
        return inputKey.startsWith("@")||inputKey.startsWith("#");
    }

}
