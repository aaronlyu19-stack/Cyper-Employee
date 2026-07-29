package cn.caijiajia.hbloandeal.bo.supplement;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 单一补件-对客信息配置
 *
 * @author gyk
 * @date 2023/04/25 10:06 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementSingleConfig {

    private String message;

    private String url;

    private String h5Url;

    private String trackName;

}
