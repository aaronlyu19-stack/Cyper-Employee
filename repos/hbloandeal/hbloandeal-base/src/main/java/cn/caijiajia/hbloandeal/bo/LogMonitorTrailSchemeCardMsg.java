package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：试算卡列表埋点信息
 * @date 8/29/23 5:59 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogMonitorTrailSchemeCardMsg {

    private String uid;

    private String scene;

    private String disableCode;

    private String cardUseType;

    private String tips;

    private String cardId;

    private String loanLifeToken;

    private String createdAt;
}
