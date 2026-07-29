package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class LendAmountConfig {
    //借款金额必须整百
    private List<String> roundBaiList;

    private String roundBaiErrorMsg;

    //借款金额必须整数
    private List<String> roundYuanList;

    private String roundYuanErrorMsg;
}
