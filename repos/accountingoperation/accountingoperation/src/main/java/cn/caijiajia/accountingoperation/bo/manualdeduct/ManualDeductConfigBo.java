package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.card.common.constant.Function;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.google.common.collect.Lists;

/**
 * @description: 人工扣款配置Bo
 * @author: xiajiyun
 * @createDate: 2021-08-10 2:53 下午
 */
@Getter
@Setter
public class ManualDeductConfigBo {

    /**
     * 查询扣款处理状态的时间，单位：小时
     */
    private Integer hour;

    private int batchPartitionSize = 200;

    private int batchManualMaxSizePerTime = 500;

    private int batchSubmitSize = 200;

    private int cardMaxDeductNum = 10;

    private List<String> grayUids = new ArrayList<>();

    private List<String> unSupportChannel = Lists.newArrayList(Constants.TCJR);

    /**
     * 走paymentengine获取渠道默认卡的channel配置
     */
    private List<String> paymentEngineDefaultCard = Lists.newArrayList(Function.ELMAPI.name());

    private boolean grayDefaultCard = false;

    private int maxOperatorIdSize = 1000;

    private int maxExtraOperatorIdSize = 1000;

    private int maxErrorLength = 100;

    public Date hourTime(){
        // N小时之前
        return new Date(System.currentTimeMillis() - hour * 60 * 60 * 1000);
    }

//    public static void main(String[] args) {
//        ManualDeductConfigBo manualDeductConfigBo = new ManualDeductConfigBo();
//        manualDeductConfigBo.setHour(24);
//
//        Date date = manualDeductConfigBo.hourTime();
//        System.out.println(DateUtil.getCurrentTimeStr(date, DateUtil.PATTERN_ALL));
//    }

}
