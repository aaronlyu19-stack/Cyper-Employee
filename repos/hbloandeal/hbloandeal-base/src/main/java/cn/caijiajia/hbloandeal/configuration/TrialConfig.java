package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

import java.util.Map;

/**
 * @ClassName TrialConfig
 * @Author wangzhenbin
 * @Date 2019/3/18 5:52 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TrialConfig {

    private Map<String, String> feeTitles;

    private Map<String, String> feeResps;
}
