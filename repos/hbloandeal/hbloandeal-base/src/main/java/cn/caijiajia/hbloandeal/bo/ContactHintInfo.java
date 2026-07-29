package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactHintInfo {

    private String requestPermissionNeverAskAgainTip;

    private String requestPermissionTip;

    private String requestNotPermissionTip;
}
