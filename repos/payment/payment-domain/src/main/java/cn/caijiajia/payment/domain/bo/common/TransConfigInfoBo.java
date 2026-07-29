package cn.caijiajia.payment.domain.bo.common;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class TransConfigInfoBo {

    /**
     * biz_code_config 配置信息
     */
    private List<BizCodeConfigInfoBo> bizCodeConfigInfoBoList;

}
