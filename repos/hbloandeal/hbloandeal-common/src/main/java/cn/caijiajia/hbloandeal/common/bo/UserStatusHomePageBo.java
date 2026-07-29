package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.UserStatusHomePageEnum;
import lombok.*;

import java.util.Map;
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStatusHomePageBo {

    private UserStatusHomePageEnum userStatusHomePageEnum;

    private PastTrialInfo pastTrialInfo;

    private NoTrialInfo noTrialInfo;

    private Map<String,String> extraMessage;

}
