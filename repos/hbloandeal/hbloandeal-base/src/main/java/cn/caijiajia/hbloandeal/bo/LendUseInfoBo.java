package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.Map;

/**
 * @author gyk
 * @date 2022/12/20
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendUseInfoBo {

    private Map<String,Boolean> isSupportDoubleMap;

    private Map<String,String> lendUseDefaultDesc;
}
