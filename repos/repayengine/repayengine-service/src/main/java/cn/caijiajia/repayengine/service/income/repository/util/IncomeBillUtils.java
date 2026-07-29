package cn.caijiajia.repayengine.service.income.repository.util;

import cn.caijiajia.repayengine.repository.dto.TIncomeBillWithBLOBs;
import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import com.alibaba.fastjson.JSON;
import org.modelmapper.ModelMapper;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
public class IncomeBillUtils {

    private IncomeBillUtils() {
    }

    public static TIncomeBillWithBLOBs convert(IncomeBill incomeBill, ModelMapper modelMapper) {
        TIncomeBillWithBLOBs tIncomeBill = modelMapper.map(incomeBill, TIncomeBillWithBLOBs.class);
        tIncomeBill.setIncomeComponent(JSON.toJSONString(incomeBill.getIncomeComponent()));
        tIncomeBill.setBgwIncomeComponent(JSON.toJSONString(incomeBill.getBgwIncomeComponent()));
        tIncomeBill.setExtend(JSON.toJSONString(incomeBill.getExtend()));
        return tIncomeBill;
    }
}
