package cn.caijiajia.payment.domain.bo.manage.mgr;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * payment和业务相关配置，需要同步前端
 *
 * @author GengZhuozhuo
 * @date 2020-04-15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayBizConfigBo {

    private List<BizConfigInfo> shareCodeTypes;

    @Data
    public static class BizConfigInfo {

        private String code;

        private String desc;

    }
}
