package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.repayengineapi.bo.RepaymentIncomeBill;
import cn.caijiajia.repayengineapi.repository.dto.TRepaymentIncomeBill;
import cn.caijiajia.repayengineapi.repository.mapper.TRepaymentIncomeBillMapper;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 入账单
 * @description: 入账单
 * @author: wuqingwu
 * @create: 2024/09/25 16:21
 */
@Service
public class RepaymentIncomeBillService {

    @Autowired
    private TRepaymentIncomeBillMapper repaymentIncomeBillMapper;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 批量保存入账单
     * @param repaymentIncomeBillList 入账单
     */
    public void batchSaveIncomeBill(List<RepaymentIncomeBill> repaymentIncomeBillList) {
        Args.notEmpty(repaymentIncomeBillList, "repaymentIncomeBillList");
        List<TRepaymentIncomeBill> tRepaymentIncomeBillList = ConvertUtil.convert(repaymentIncomeBillList, source -> buildTRepaymentIncomeBill(source));
        tRepaymentIncomeBillList.forEach( repaymentIncomeBill -> {
            repaymentIncomeBillMapper.insertSelective(repaymentIncomeBill);
        });
    }


    /**
     * 转换入账单
     * @param source  原始入账单
     * @return 入账单
     */
    private TRepaymentIncomeBill buildTRepaymentIncomeBill(RepaymentIncomeBill source) {
        TRepaymentIncomeBill target = new TRepaymentIncomeBill();
        modelMapper.map(source, target);
        String incomeSerial = UUID.randomUUID().toString();
        target.setIncomeBillNo(TradeUtils.nvl(source.getIncomeBillNo(), incomeSerial));
        if(CollectionUtils.isNotEmpty(source.getIncomeOrderList())){
            target.setIncomeOrder(JSON.toJSONString(source.getIncomeOrderList()));
        }
        if(source.getExtInfo() != null){
            target.setExtInfo(JSON.toJSONString(source.getExtInfo()));
        }
        return target;
    }
}
