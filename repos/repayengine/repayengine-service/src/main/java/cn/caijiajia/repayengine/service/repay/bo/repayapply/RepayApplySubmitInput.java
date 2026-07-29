package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 根据资方设置默认卡
 *
 * @author liMingLiang
 * @date 2018/11/9
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayApplySubmitInput {

    /**
     * 用户 uid
     */
    private String uid;

    private String grayVersion;

    private String grayTag;

    /**
     * 提交流⽔号，需保证唯一
     */
    private String bizSerial;

    /**
     * 还款金额「单位分」
     */
    private Integer repayAmount;

    /**
     * 还款方式
     */
    private RepayType repayType;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * repayTag
     */
    private String repayTag;

    /**
     * 还款分期列表
     */
    private List<StagePlanItem> stagePlanItemList;

    /**
     * 支付信息列表
     */
    private List<PayItem> payItemList;

    /**
     * 扩展信息
     */
    private Map<String, String> extInfoMap;

    /**
     * 请求来源
     */
    private String requestSource;

    public Map<String, String> fetchExtInfoMap() {
        if (extInfoMap == null) {
            extInfoMap = Maps.newHashMap();
        }
        return extInfoMap;
    }

}
