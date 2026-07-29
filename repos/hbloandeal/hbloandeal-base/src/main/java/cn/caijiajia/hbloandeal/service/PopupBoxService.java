package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.card.req.PopupBoxForbiddenReq;
import cn.caijiajia.hbloandeal.domain.PopupBoxForbiddenLog;
import cn.caijiajia.hbloandeal.domain.PopupBoxForbiddenLogExample;
import cn.caijiajia.hbloandeal.mapper.PopupBoxForbiddenLogMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 弹窗相关处理类 操作popup_box_forbidden_log表
 *
 * @author 黄昊
 * @date 2024/9/3 3:20 PM
 */
@Service
public class PopupBoxService {

    @Resource
    private PopupBoxForbiddenLogMapper popupBoxForbiddenLogMapper;


    /**
     * 弹窗禁用log插入
     *
     * @param popupBoxForbiddenReq 禁用弹窗req
     */
    public void popupBoxForbidden(PopupBoxForbiddenReq popupBoxForbiddenReq) {
        PopupBoxForbiddenLog popupBoxForbiddenLog = new PopupBoxForbiddenLog();
        popupBoxForbiddenLog.setUid(popupBoxForbiddenReq.getUid());
        popupBoxForbiddenLog.setPopupType(popupBoxForbiddenReq.getPopupType());
        popupBoxForbiddenLog.setForbidden(popupBoxForbiddenReq.getForbidden());
        popupBoxForbiddenLogMapper.insertSelective(popupBoxForbiddenLog);
    }

    /**
     * 获取距今最近一次的禁用记录
     *
     * @return 距今最近一次的禁用记录
     */
    public PopupBoxForbiddenLog popupBoxForbiddenLogLatest(String uid, String popupType) {
        PopupBoxForbiddenLogExample example = new PopupBoxForbiddenLogExample();
        example.createCriteria().andUidEqualTo(uid)
                .andPopupTypeEqualTo(popupType);
        example.setOrderByClause("created_at desc");
        List<PopupBoxForbiddenLog> logs = popupBoxForbiddenLogMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(logs)) {
            return logs.get(0);
        }
        return null;
    }
}
