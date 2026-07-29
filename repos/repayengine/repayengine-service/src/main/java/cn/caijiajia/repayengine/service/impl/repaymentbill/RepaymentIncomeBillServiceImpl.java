package cn.caijiajia.repayengine.service.impl.repaymentbill;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.repository.dto.TRepaymentIncomeBill;
import cn.caijiajia.repayengine.repository.dto.TRepaymentIncomeBillExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentIncomeBillMapper;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/10 10:34
 */
@Slf4j
@Service
public class RepaymentIncomeBillServiceImpl implements IRepaymentIncomeBillService {

    @Autowired
    private TRepaymentIncomeBillMapper repaymentIncomeBillMapper;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 批量保存入账单
     * @param repaymentIncomeBillList
     */
    @Override
    public void batchSaveIncomeBill(List<RepaymentIncomeBill> repaymentIncomeBillList) {
        Args.notEmpty(repaymentIncomeBillList, "repaymentIncomeBillList");
        List<TRepaymentIncomeBill> tRepaymentIncomeBillList = ConvertUtils.convert(repaymentIncomeBillList, source -> buildTRepaymentIncomeBill(source));
        tRepaymentIncomeBillList.forEach( repaymentIncomeBill -> {
            repaymentIncomeBillMapper.insertSelective(repaymentIncomeBill);
        });
    }



    /**
     * 根据入账单流水号获取指定入账单
     * @param incomeBillNo
     * @return
     */
    @Override
    public RepaymentIncomeBill getByIncomeBillNo(String incomeBillNo) {
        TRepaymentIncomeBillExample example = new TRepaymentIncomeBillExample();
        example.createCriteria().andIncomeBillNoEqualTo(incomeBillNo);
        List<TRepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(repaymentIncomeBillList)){
            return null;
        }
        return buildFromDb(repaymentIncomeBillList.get(0));
    }


    /**
     * 根据还款单流水号获取入账单列表
     * @param repaymentBillNo
     * @return
     */
    @Override
    public List<RepaymentIncomeBill> getByRepaymentBillNo(String repaymentBillNo, IncomeBillStatusEnum incomeBillStatusEnum) {
        TRepaymentIncomeBillExample example = new TRepaymentIncomeBillExample();
        TRepaymentIncomeBillExample.Criteria criteria = example.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        if(incomeBillStatusEnum != null){
            criteria.andIncomeStatusEqualTo(incomeBillStatusEnum.name());
        }
        List<TRepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(repaymentIncomeBillList)){
            return null;
        }
        return repaymentIncomeBillList.stream().map(this::buildFromDb).collect(Collectors.toList());
    }

    @Override
    public void updateByIncomeBillNo(String incomeBillNo, RepaymentIncomeBill repaymentIncomeBill) {
        Args.notBlack(incomeBillNo, "incomeBillNo");
        Args.notNull(repaymentIncomeBill, "repaymentIncomeBill");
        TRepaymentIncomeBill target = new TRepaymentIncomeBill();
        modelMapper.map(repaymentIncomeBill, target);
        target.setIncomeBillNo(null);
        if(repaymentIncomeBill.getExtInfo() != null){
            target.setExtInfo(JSON.toJSONString(repaymentIncomeBill.getExtInfo()));
        }
        TRepaymentIncomeBillExample example = new TRepaymentIncomeBillExample();
        example.createCriteria().andIncomeBillNoEqualTo(incomeBillNo);
        int count = repaymentIncomeBillMapper.updateByExampleSelective(target,example);
        checkUpdateResult(incomeBillNo, count);
    }


    private RepaymentIncomeBill buildFromDb(TRepaymentIncomeBill tRepaymentIncomeBill) {
        RepaymentIncomeBill repaymentIncomeBill = new RepaymentIncomeBill();
        modelMapper.map(tRepaymentIncomeBill, repaymentIncomeBill);
        repaymentIncomeBill.setIncomeOrderList(JSON.parseArray(tRepaymentIncomeBill.getIncomeOrder(), IncomeBillOrderInfo.class));
        repaymentIncomeBill.setExtInfo(JSON.parseObject(tRepaymentIncomeBill.getExtInfo(), IncomeBillExtInfo.class));
        return repaymentIncomeBill;
    }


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

    private void checkUpdateResult(String incomeBillNo, int count) {
        if (count < 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR, "incomeBillNo：" + incomeBillNo);
        }
    }
}
