package cn.caijiajia.loancore.loancorebatch.context;

import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.util.Map;

/**
 * 跑批全局缓存
 * @author zfl
 * @date 2024/10/30 16:24
 */
@Slf4j
public class BatchGlobalContext {

    /**
     * 全局缓存
     */
    private static final Map<String,Object> GLOBAL_MAP = Maps.newHashMap();

    private static final String BIZ_DATE = "bizDate";

    private static final String BILL_NO = "billNo";

    /**
     * 获取业务日期
     * @return 业务日期
     */
    public static LocalDate getBizDate(){
        return (LocalDate)GLOBAL_MAP.get(BIZ_DATE);
    }

    /**
     * 设置业务日期
     * @param bizDate 业务日期
     */
    public static void setBizDate(LocalDate bizDate){
        GLOBAL_MAP.put(BIZ_DATE,bizDate);
    }

    /**
     * 获取业务日期
     * @return 业务日期
     */
    public static String getBillNo(){
        return (String)GLOBAL_MAP.get(BILL_NO);
    }

    /**
     * 设置业务日期
     * @param billNo 设置订单号
     */
    public static void setBillNo(String billNo){
        GLOBAL_MAP.put(BILL_NO,billNo);
    }

    /**
     * 清理业务日期
     */
    public static void clearBizDate(){
        GLOBAL_MAP.remove(BIZ_DATE);
    }

    /**
     * 定时清理业务日期
     */
    @Scheduled(cron = "0 0 23 * * ?")
    public void clearBizDateTimer(){
        log.info("定时清理业务日期");
        GLOBAL_MAP.remove(BIZ_DATE);
    }
}
