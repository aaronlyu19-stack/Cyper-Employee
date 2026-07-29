package cn.caijiajia.repayengine.service.impl.repay.bill.creater;

import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.service.repay.bill.creater.IBillCreatorTemplate;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Service
@Slf4j
public abstract class BaseBillTemplateCreator<K extends BaseRepaymentBill> implements IBillCreatorTemplate {


    protected String calcRepayWay(RepayWay repayWay, String extField) {
        if (repayWay == RepayWay.AUTO_DEDUCT) {
            return DeductTypeEnum.AUTO_DEDUCT.name();
        }
        if (repayWay == RepayWay.MANUAL_DEDUCT) {
            if (StringUtils.isNotEmpty(extField)) {
                JSONObject ext = JSONObject.parseObject(extField);
                if (ext.containsKey(RepayWay.MANUAL_DEDUCT.name())) {
                    return ext.getString(RepayWay.MANUAL_DEDUCT.name());
                }
            }
        }
        return null;
    }
}
