package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class StageOrderExtendInfoService {

    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;

    public static final String OPERATE_SAVE = "save";
    public static final String OPERATE_UPDATE = "update";

    public Integer getStageOrderExtendInfoCountByOrderNo(String orderNo) {
        return stageOrderExtendInfoMapper.selectStageOrderExtendInfo(orderNo);
    }

    /**
     * @param paramsMap
     * @param stageOrderExtendInfo
     * @param type                 SAVE UPDATE
     */
    public void saveOrUpdate(Map paramsMap, StageOrderExtendInfo stageOrderExtendInfo, String type) {
        if (OPERATE_SAVE.equals(type)) {
            stageOrderExtendInfoMapper.insertStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
        } else if (OPERATE_UPDATE.equals(type)) {
            stageOrderExtendInfoMapper.updateStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
        }
    }

    /**
     * 根据订单号，获取扩展数据
     * @param orderNo
     * @return
     */
    public StageOrderExtendInfo getByOrderNo(String orderNo) {
        return stageOrderExtendInfoMapper.getByOrderNo(orderNo);
    }



}
