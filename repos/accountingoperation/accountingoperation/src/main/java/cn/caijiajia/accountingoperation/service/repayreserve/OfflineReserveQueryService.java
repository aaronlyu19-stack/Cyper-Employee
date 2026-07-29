package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveRepayQueryBo;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 线下预约还款查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Service
public class OfflineReserveQueryService {

    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    /**
     * 查询loancore预约信息
     * @param offlineReserveRepayQueryBo
     * @return
     */
    public List<OfflineReserveRepayQueryResp.ReserveRepayDetail> queryReserveRepay(OfflineReserveRepayQueryBo offlineReserveRepayQueryBo) {
        OfflineReserveRepayQueryReq repayPageQueryReq = covert(offlineReserveRepayQueryBo);
        OfflineReserveRepayQueryResp repayPageQueryResp = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(repayPageQueryReq);
        return Optional.ofNullable(repayPageQueryResp)
                .map(OfflineReserveRepayQueryResp::getDetails)
                .orElse(null);

    }

    /**
     * 查询线下还款预约流程信息
     * @param queryBo
     * @return
     */
    public List<OfflineRepayReserveProcess> queryNeedHandleData(OfflineReserveProcessQueryBo queryBo) {
        return offlineRepayReserveProcessMapper.queryNeedHandleData(queryBo);
    }

    /**
     * 查询线下还款预约流程信息-用于发送邮件
     * @param queryBo
     * @return
     */
    public List<OfflineRepayReserveProcess> queryNeedHandleDataSendEmail(OfflineReserveProcessQueryBo queryBo) {
        return offlineRepayReserveProcessMapper.queryNeedHandleDataSendEmail(queryBo);
    }

    private OfflineReserveRepayPageQueryReq covert(OfflineReserveRepayQueryBo offlineReserveRepayQueryBo) {
        OfflineReserveRepayPageQueryReq repayPageQueryReq = new OfflineReserveRepayPageQueryReq();
        repayPageQueryReq.setPageSize(offlineReserveRepayQueryBo.getPageSize());
        repayPageQueryReq.setPageNo(offlineReserveRepayQueryBo.getPageNo());
        repayPageQueryReq.setReserveStartDate(offlineReserveRepayQueryBo.getReserveStartDate());
        repayPageQueryReq.setReserveEndDate(offlineReserveRepayQueryBo.getReserveEndDate());
        repayPageQueryReq.setReserveStatus(offlineReserveRepayQueryBo.getReserveStatus());
        return repayPageQueryReq;
    }


    public List<OfflineRepayReserveProcess> queryOfflineRepayReserveProcess(OfflineRepayReserveProcessExample queryBo) {
        return offlineRepayReserveProcessMapper.selectByExample(queryBo);
    }

    /**
     * 查询线下还款预约单信息
     * @return
     */
    public OfflineRepayReserveProcess selectByPrimaryKey(Long id) {
        return offlineRepayReserveProcessMapper.selectByPrimaryKey(id);
    }

    public List<OfflineRepayReserveProcess> selectByReserveNo(String reserveNo) {
        OfflineRepayReserveProcessExample example = new OfflineRepayReserveProcessExample();
        example.createCriteria().andReserveNoEqualTo(reserveNo);
        return offlineRepayReserveProcessMapper.selectByExample(example);
    }
}
