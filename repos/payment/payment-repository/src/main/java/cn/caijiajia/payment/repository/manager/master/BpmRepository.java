package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.trade.common.bpm.domain.BpmTransWithBLOBs;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface BpmRepository {

    /**
     * 获取该条件下的正在审批中的 bpm工单信息
     * @param processKey
     * @param bizSerial
     * @param bizDimension
     * @return
     */
    List<BpmTransWithBLOBs> selectBpmProcessingItem(String processKey, String bizSerial, String bizDimension);

    /**
     * 根据 order_no 查询记录
     *
     * @param orderNo
     * @return
     */
    BpmTransWithBLOBs getOrderNo(String orderNo);


    BpmTransDo getBizDimensionBizSerial(String bizDimension, String bizSerial);

    PageInfo<BpmTransDo> listByProcessKeyBizSerialDesc(String bpmProcessKey, String bizSerial, Integer pageNum, Integer pageSize);

}
