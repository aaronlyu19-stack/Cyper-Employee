package cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialBillExtend {

    /**
     * 订单配置，还款试算获取，入账试算时使用，用于为算费系统透传数据
     */
    private JSONObject repayTrialConfigsMap;
}
