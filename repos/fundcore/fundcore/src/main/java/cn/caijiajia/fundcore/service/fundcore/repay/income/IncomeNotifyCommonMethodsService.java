package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 入账通知通用方法
 *
 * @author liuchenglong
 * @date 2022/04/25/15:47
 */
@Service
public class IncomeNotifyCommonMethodsService {

    /**
     * 是否为线上渠道
     *
     * @param incomeNotify 入账通知请求参数
     * @return true-线上，false-线下
     */
    public boolean isOnlineByChannel(IncomeNotify incomeNotify) {
        String deductChannel = incomeNotify.getDeductChannel();
        JSONObject jsonObject = Optional.ofNullable(incomeNotify.getExt()).map(JSON::parseObject).orElse(new JSONObject());

        boolean fundDeduct = Objects.equals(deductChannel, incomeNotify.getBank());
        boolean onLine = jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online");
        boolean multiShare = jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare");
        // 线上，线下
        return onLine && (multiShare || fundDeduct);

    }
}
