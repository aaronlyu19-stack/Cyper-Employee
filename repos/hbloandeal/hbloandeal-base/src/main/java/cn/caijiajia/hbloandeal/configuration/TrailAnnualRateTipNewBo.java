package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

import java.util.Map;

/**
 * @author gyk
 * @date 2023/02/03
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailAnnualRateTipNewBo {

    private String displayStyle;

    private Map<String,String> tipInfo;
}

