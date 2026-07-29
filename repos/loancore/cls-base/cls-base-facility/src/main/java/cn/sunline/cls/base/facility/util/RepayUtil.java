package cn.sunline.cls.base.facility.util;

import cn.sunline.cls.own.service.api.tfm.proto.v2.LockTermDetails;
import cn.sunline.common.StringUtils;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.List;

/**
 * <pre>
 * 还款相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/12/29
 */
public class RepayUtil {

    /**
     * 解析锁单分期明细
     *
     * @param lockTermDetails
     * @return
     */
    public static List<String> parseLockTermDetails(String lockTermDetails) {
        List<String> lockTerms = Lists.newArrayList();
        if (StringUtils.isNotBlank(lockTermDetails)) {
            LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
            String loanTermDetails = details.getLoanTermDetails();
            if (StringUtils.isNotBlank(loanTermDetails)) {
                List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>() {
                }.getType());
                lockTerms.addAll(lockDetails);
            }
        }
        return lockTerms;
    }

    /**
     * 生成锁单分期明细
     *
     * @param termIds
     * @return
     */
    public static String geneLockTermDetails(List<String> termIds) {
        LockTermDetails lockTermDetails = new LockTermDetails();
        lockTermDetails.setLoanTermDetails(new Gson().toJson(termIds));
        return new Gson().toJson(lockTermDetails);
    }
}
