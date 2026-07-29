package cn.caijiajia.hbloandeal.common.bo.repay;

import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarlySettleInfo {

    private String title;

    private String amountStr;

    private String content;

    private AlertInfo alertInfo;

    private String backgroundImageUrl;

    private String trackName;

}
