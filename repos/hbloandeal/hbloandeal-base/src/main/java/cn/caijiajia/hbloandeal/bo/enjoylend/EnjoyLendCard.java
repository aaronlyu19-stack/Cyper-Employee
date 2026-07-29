package cn.caijiajia.hbloandeal.bo.enjoylend;

import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Auther: houjun
 * @Date: 2018/12/24 22:32
 * @Description:
 */
@Data
public class EnjoyLendCard {

    private String title;
    private String mainInfo;
    private String tips;
    private ButtonInfo buttonInfo;
    private Tag tag;
    private String bizType;
    public boolean mainCard;
    private ProgressBar progressBar;

    //内存字段
    private BizTypeLimit bizTypeLimit;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProgressBar{
        private String title;
        private BigDecimal progress;
        private String overTips;

        public  void refreshOverTips(String overTips){
            if(BigDecimal.ONE.compareTo(progress)==0){
                this.overTips= LPUtils.nvl( overTips,"哎呀～今日额度抢完啦，请您明日早些前来～还可以体验一下首页其他功能哦");
            }
        }
    }

}
