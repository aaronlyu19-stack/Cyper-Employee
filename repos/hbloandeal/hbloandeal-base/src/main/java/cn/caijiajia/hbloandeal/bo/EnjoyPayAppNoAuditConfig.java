package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.ColorInfo;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAppNoAuditConfig {

    private String primaryInfo;

    private String secondaryInfo;

    private String buttonDesc;

    private String animationType;

    private ColorInfo backgroundColor;

    private String jumpUrl;

}
