package cn.caijiajia.repayengine.util;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Slf4j
public class REUtils {

    /**
     * 根据资方计算出补扣用的bizCode
     */
    public static String calcBkBizCode(String compensator) {
        if(StringUtils.isBlank(compensator)){
            return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        return compensator + CommonConst.BIZ_CODE_END_BAR_BK;
    }

    public static BankEnum getBankOrSelf(String assetBank) {
        return Enums.getIfPresent(BankEnum.class, assetBank).or(BankEnum.SELF);
    }

    public static BankEnum getBank(String assetBank) {
        return Enums.getIfPresent(BankEnum.class, assetBank).orNull();
    }

    /**
     * 将Map转为JavaBean
     */
    public static void transMap2Bean(Map<String, Object> map, Object obj) {
        if (map == null || obj == null) {
            return;
        }
        try {
            BeanUtils.populate(obj, map);
        } catch (Exception e) {
            System.out.println("transMap2Bean2 Error " + e);
        }
    }


    public static String getErrorMsg(String message) {
        try {
            Map map = JSON.parseObject(message);
            StringBuilder msgBuilder = new StringBuilder();
            return msgBuilder.append(map.get("message"))
                    .append("-").append(map.get("requestId"))
                    .append("-").append(map.get("httpOutUrl"))
                    .append("-").append(map.get("code")).toString();
        } catch (Exception e) {
            log.warn("JSON 解析异常，str:" + message, e);
        }
        return message;

    }

    public static boolean isDuplicateKeyException(Throwable e) {
        for (int n = 0; e != null && n < 10; e = e.getCause(), n++) {
            if (e instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }

    public static  String mappingResultDesc(String repayDesc) {
        if (StringUtils.isEmpty(repayDesc)) {
            return repayDesc;
        }
        try {
            Map map = JSON.parseObject(repayDesc);
            return map.get("message") == null ? repayDesc : map.get("message").toString();
        } catch (Exception e) {
            //
        }
        return repayDesc;
    }

}
