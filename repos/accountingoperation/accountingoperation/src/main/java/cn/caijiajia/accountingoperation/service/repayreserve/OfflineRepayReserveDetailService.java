package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveDetail;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveDetailExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveDetailMapper;
import org.apache.curator.shaded.com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-13 11:17
 */
@Service
public class OfflineRepayReserveDetailService {

    @Autowired
    private OfflineRepayReserveDetailMapper offlineRepayReserveDetailMapper;

    /**
     * 根据条件查询预约明细列表
     * @param example
     * @return
     */
    public List<OfflineRepayReserveDetail> selectByExample(OfflineRepayReserveDetailExample example) {
        return offlineRepayReserveDetailMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 订单号获取预约明细
     * @param billNo
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetailsByOrderNo(String billNo) {
        OfflineRepayReserveDetailExample example = new OfflineRepayReserveDetailExample();
        example.createCriteria().andBillNoEqualTo(billNo);
        return offlineRepayReserveDetailMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 分期号获取预约明细
     * @param planNos
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetailsByPlanNo(List<String> planNos) {
        OfflineRepayReserveDetailExample example = new OfflineRepayReserveDetailExample();
        example.createCriteria().andTermIdIn(planNos);
        return offlineRepayReserveDetailMapper.selectByExampleWithBLOBs(example);
    }


    /**
     * 查询当前预约明细
     * @param reserveNo
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetailsByReserveNo(String reserveNo) {
        return queryReserveDetailsByReserveNos(Arrays.asList(reserveNo));
    }

    /**
     * 查询当前预约明细
     * @param reserveNos
     * @return
     */
    public List<OfflineRepayReserveDetail> queryReserveDetailsByReserveNos(List<String> reserveNos) {
        OfflineRepayReserveDetailExample example = new OfflineRepayReserveDetailExample();
        example.createCriteria().andReserveNoIn(reserveNos);
        return offlineRepayReserveDetailMapper.selectByExampleWithBLOBs(example);
    }

    public int insert(OfflineRepayReserveDetail record) {
        Date now = new Date();
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        return offlineRepayReserveDetailMapper.insertSelective(record);
    }


    public int updateByPrimaryKeySelective(OfflineRepayReserveDetail record) {
        return offlineRepayReserveDetailMapper.updateByPrimaryKeySelective(record);
    }

}
