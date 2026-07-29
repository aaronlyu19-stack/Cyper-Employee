package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

import java.util.Map;

/**
 * Created by chencheng on 2017/12/21.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class BocConfigs {

    private Map<String, String> configMaps;

}
