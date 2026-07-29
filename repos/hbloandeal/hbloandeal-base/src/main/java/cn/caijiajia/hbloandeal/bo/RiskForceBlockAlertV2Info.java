package cn.caijiajia.hbloandeal.bo;

import lombok.*;



@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RiskForceBlockAlertV2Info {

    private String blockTitle;

    private String blockMessage;

    private String blockButton;

    private String buttonRedirect;
}
