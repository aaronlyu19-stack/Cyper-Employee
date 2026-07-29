package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactResp {

    private boolean showPopup = false;

    private String requestPermissionNeverAskAgainTip;

    private String requestPermissionTip;
}
