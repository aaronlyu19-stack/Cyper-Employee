package cn.caijiajia.accountingoperation.bo.manualdeduct;

import cn.caijiajia.accountingoperation.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-12-14.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManualDeductSubmitV2Config {

    /**
     * 0-关，1-开
     */
    Integer openSwitch = 0;

    /**
     * 灰度uid集合
     */
    List<String> grayUids = new ArrayList<>();

    boolean printLogFlag = true;

    /**
     * 摩卡人工扣款接口下线开关，close-接口下线
     */
    private String manualSwitch = Constants.CLOSE;

}
