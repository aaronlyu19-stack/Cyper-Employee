package cn.caijiajia.hbloandeal.bo.enjoylend;

import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang.time.DateUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/12/25 18:14
 * @Description:
 */
@Data
public class ProgressBarConfig {

    private boolean overProgress;
    private String overTips;

    public static Map<Range,Range> map=new HashMap<>();


    static{
        map.put(new Range(0,1),new Range(1,5));
        map.put(new Range(1,8),new Range(5,15));
        map.put(new Range(8,10),new Range(15,30));
        map.put(new Range(10,11),new Range(30,45));
        map.put(new Range(11,12),new Range(45,60));
        map.put(new Range(12,14),new Range(60,65));
        map.put(new Range(14,15),new Range(65,70));
        map.put(new Range(15,16),new Range(70,75));
        map.put(new Range(16,17),new Range(75,80));
        map.put(new Range(17,18),new Range(80,85));
        map.put(new Range(18,19),new Range(85,90));
        map.put(new Range(19,21),new Range(90,95));
        map.put(new Range(21,24),new Range(95,99));
    }

    public static BigDecimal randomProgress(ProgressBarConfig config){
        if(config==null || config.overProgress){
            return BigDecimal.ONE;
        }
        Range hourRange=getCurrTimeRange();
        BigDecimal progress;
        if(hourRange!=null){
            Range progressRange=map.get(hourRange);
            progress= calcProgress(hourRange,progressRange);
        }else{
            progress= calcProgress(new Range(0,24),new Range(1,99));
        }

        return progress.setScale(3,RoundingMode.HALF_DOWN);
    }

    private static BigDecimal calcProgress(Range hourRange, Range progressRange) {
        int seconds=(hourRange.end-hourRange.start)*3600;
        int progressArea=progressRange.end-progressRange.start;
        int CurrSec=(int)(TradeUtils.now().getTime()- DateUtils.addHours(TradeUtils.today(),hourRange.start).getTime())/1000;
        BigDecimal progress= new BigDecimal(progressRange.start).add(new BigDecimal(CurrSec*progressArea).divide(new BigDecimal(seconds),1,BigDecimal.ROUND_HALF_DOWN));

        return progress.divide(new BigDecimal(100));
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Range{
        Integer start;
        Integer end;

    }

    private static Range getCurrTimeRange(){
       Date now= TradeUtils.now();
       for(Range hourRange:map.keySet()){
            Date start= DateUtils.addHours(TradeUtils.today(),hourRange.start);
            Date end= DateUtils.addHours(TradeUtils.today(),hourRange.end);
            if(start.equals(now)){
                return hourRange;
            }
            if(now.after(start)&&now.before(end)){
                return hourRange;
            }
       }

       return null;
    }
}
