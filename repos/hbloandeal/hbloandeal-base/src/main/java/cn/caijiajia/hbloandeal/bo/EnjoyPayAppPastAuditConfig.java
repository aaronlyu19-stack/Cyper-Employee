package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.ColorInfo;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAppPastAuditConfig {

    private String primaryInfo;

    private String secondaryInfo;

    private String thirdInfo;

    private String buttonDesc;

    private String animationType;

    private ColorInfo backgroundColor;

    private String jumpUrl;

}
