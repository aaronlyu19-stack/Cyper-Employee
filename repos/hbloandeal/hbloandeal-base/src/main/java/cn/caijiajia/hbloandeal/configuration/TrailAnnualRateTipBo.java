package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/12/24
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailAnnualRateTipBo {

    private String displayStyle;

    private Map<String,Map<String,Map<String,String>>> tipInfo;
}

