package cn.caijiajia.channelcore.difference.vivo.entity.webvo.productinfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoQueryProductInfoResponse {
    private Map<String,String> repaymentTypeMap;
    private List<Integer> installTotalCnt;
    private Map<String,String> dayInterestRateMap;
    private Map<String,String> monthInterestRateMap;
    private Map<String,String> yearInterestRateMap;
    private List<String> feeMessage;
    private Map<String, String>  loanPurposeMap;
}
