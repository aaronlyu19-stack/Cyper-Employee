package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/3/4
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLightRepayDetailResp {

    String amount;

    String amountCaption;

    List<Map<String,String>> detail;
}
