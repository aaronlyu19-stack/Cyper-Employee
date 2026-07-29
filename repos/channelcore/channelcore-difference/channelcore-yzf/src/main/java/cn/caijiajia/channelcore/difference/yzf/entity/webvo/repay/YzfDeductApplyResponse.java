package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class YzfDeductApplyResponse {

    private String errorCode;
    private String errorMsg;
    private String result;
    private String success;

}
